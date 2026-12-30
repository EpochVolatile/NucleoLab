"""Original mono equipment effects for NucleoLab. Run offline with Python 3.11+,
numpy and SoundFile 0.13.1 (libsndfile 1.2.2). Only the encoder uses SoundFile.
All oscillators, envelopes and seeded noise are synthesized here, without samples.
"""
from io import BytesIO
from argparse import ArgumentParser
import wave
import json
import math
from pathlib import Path
from random import Random

import soundfile as sf

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/nucleolab"
RATE = 44100
TAU = math.tau


def sin(hz, t):
    return math.sin(TAU * hz * t)


def hit(t, duration):
    if not 0 <= t < duration:
        return 0.0
    return min(1.0, t * 1400) * math.exp(-6 * t / duration)


def signal(name, t, noise, low):
    if name == "geiger_click":
        return (hit(t, .016) - .4 * hit(t - .003, .009)) * (noise + .55 * sin(2160, t)) + .32 * sin(810, t) * hit(t, .031)
    if name == "reactor_scram_alarm":
        latch = sum(hit(t - delay, .125) for delay in (0, .04, .175))
        phase = (t - .19) % .48
        horn = min(1, phase * 42, max(0, (.33 - phase) * 30)) if t >= .19 else 0
        return latch * (sin(92, t) + .65 * noise) + horn * (.52 * sin(510, t) + .28 * sin(527, t))
    if name == "mri_larmor_pulse":
        echo = sum(hit(t - d, .15) for d in (.11, .22, .33, .57, .68, .79))
        return .18 * sin(94, t) + echo * (.55 * sin(226, t) + .13 * noise + .15 * sin(1010, t))
    if name == "turbine_hum":
        return .23 * sin(78, t) + .19 * sin(156, t) + .10 * sin(316.5, t) + low * (.6 + .2 * sin(11, t))
    if name == "substation_hum":
        # A 50 Hz supply, core strain dominated by the second harmonic.
        return (.09 * sin(50, t) + .31 * sin(100, t) + .072 * sin(200, t)
                + .025 * sin(300, t)) * (.9 + .1 * sin(.5, t)) + .014 * low
    if name == "rover_brake":
        # Decaying inverter sweep, rubber contact, then the short mechanical latch.
        decay = math.exp(-5.2 * t)
        contact = hit(t - .12, .23) + .26 * hit(t - .355, .085)
        return decay * (.28 * sin(380 - 306 * t, t) + .19 * sin(128 - 74 * t, t)
                        + .21 * low) + contact * (.49 * low + .098 * noise + .28 * sin(78, t))
    if name == "tokamak_ignite":
        coil = (.33 * sin(52, t) + .24 * sin(105, t)) * math.exp(-1.72*t) * min(1, t*30)
        return coil + hit(t, .17) * (.55 * noise + sin(82, t)) + math.exp(-2.9 * t) * (
            .41 * sin(135 + 225 * t, t) + .20 * sin(297 + 113 * t, t) + .46 * low)
    if name == "cryo_ln2_hiss":
        return (.25 * noise + low * 1.5) * (.76 + .17 * sin(4.2, t) + .06 * sin(23, t))
    if name == "beam_pulse":
        return sum(hit(t - d, .09) for d in (0, .076, .136, .18)) * (
            sin(540 + 2200 * t, t) + .32 * noise + .3 * sin(109, t))
    if name == "rover_drive":
        # Cabin perspective. A soft inverter whir over staggered tyre contact.
        ripple = 0.84 + .10 * sin(13, t) + .06 * sin(26, t)
        brush = hit(t % (1/13), .059) + .55 * hit((t+.027) % (1/13), .041)
        shaft = .22 * sin(96, t) + .105 * sin(192, t) + .04 * sin(576, t)
        return shaft * ripple + low * (.47 + brush * .33) + .039 * noise * brush
    if name == "assembly_rivet":
        # A compressed-air stroke followed by the much quieter return pawl.
        strike = hit(t, .095) * (.52 * noise + .80 * sin(194, t) + .41 * sin(771, t))
        return strike + hit(t - .045, .12) * (.14 * noise + .28 * sin(493, t) + .48 * low)
    if name == "calibration_chime":
        return hit(t, .52) * (sin(1040, t) + .32 * sin(2117, t) + .13 * sin(3151, t))
    raise ValueError(name)


def canonical_ogg(data, serial):
    # libvorbis assigns random stream serials. Rebuild the required Ogg page CRC
    # after choosing a fixed stream number. Audio packets remain unchanged.
    pos = 0
    while pos < len(data):
        n = data[pos + 26]
        end = pos + 27 + n + sum(data[pos + 27:pos + 27 + n])
        data[pos + 14:pos + 18] = serial.to_bytes(4, "little")
        data[pos + 22:pos + 26] = bytes(4)
        crc = 0
        for b in data[pos:end]:
            crc ^= b << 24
            for _ in range(8):
                crc = ((crc << 1) ^ (0x04C11DB7 if crc & 0x80000000 else 0)) & 0xffffffff
        data[pos + 22:pos + 26] = crc.to_bytes(4, "little")
        pos = end
    return data


def generate(wav_dir=None, compare=False):
    import numpy as np
    if wav_dir:
        wav_dir.mkdir(parents=True, exist_ok=True)
    if not compare:
        (OUT / "sounds").mkdir(parents=True, exist_ok=True)
    clips = {
        "geiger_click": (.045, .42), "reactor_scram_alarm": (1.6, .64),
        "mri_larmor_pulse": (1.05, .50), "turbine_hum": (2.0, .44),
        "tokamak_ignite": (1.25, .56), "cryo_ln2_hiss": (1.28, .35),
        "beam_pulse": (.31, .46), "calibration_chime": (.54, .40),
        "rover_drive": (2.0, .38), "rover_brake": (.56, .49), "substation_hum": (2.0, .29),
        "assembly_rivet": (.18, .37)
    }
    catalog = {}
    for serial, (name, (seconds, peak)) in enumerate(clips.items(), 1):
        rng = Random(3100 + serial)
        samples, low = [], 0.0
        fade = .09 if name in ("turbine_hum", "cryo_ln2_hiss", "mri_larmor_pulse") else .0006
        for i in range(round(seconds * RATE)):
            t = i / RATE
            noise = rng.uniform(-1, 1)
            low += .105 * (noise - low)
            env = min(1, t / fade, (seconds - t) / min(.12, seconds / 4))
            if name in ("rover_drive", "turbine_hum", "substation_hum"):
                # A very short join prevents clicks without a long dip every loop.
                # The smooth transformer tone needs a little more headroom at the Vorbis join.
                join = .005 if name == "substation_hum" else .003
                env = min(1, t / join, (seconds - t) / join)
            samples.append(env * signal(name, t, noise, low))
        gain = peak / max(map(abs, samples))
        buf = BytesIO()
        # Vorbis has no fixed bit depth. Keep a true 16-bit PCM master before encoding.
        pcm = np.rint(np.asarray(samples) * (gain * 32767)).astype("<i2")
        if wav_dir:
            with wave.open(str(wav_dir / (name + ".wav")), "wb") as output:
                output.setparams((1, 2, RATE, 0, "NONE", "not compressed"))
                output.writeframes(pcm.tobytes())
        sf.write(buf, pcm, RATE, format="OGG", subtype="VORBIS")
        path = OUT / "sounds" / (name + ".ogg")
        data = canonical_ogg(bytearray(buf.getvalue()), serial)
        if compare:
            if data != path.read_bytes():
                raise ValueError(f"{path} differs from regenerated audio")
        else:
            path.write_bytes(data)
        decoded, rate = sf.read(path, always_2d=True)
        if (rate != RATE or decoded.shape != (len(samples), 1) or not np.isfinite(decoded).all()
                or not .035 < np.max(np.abs(decoded)) < 1.0):
            raise ValueError(f"bad audio in {path}")
        catalog[name] = {"subtitle": "subtitles.nucleolab." + name, "sounds": ["nucleolab:" + name]}
        print(name, len(samples), "frames")
    meta = OUT / "sounds.json"
    text = json.dumps(catalog, indent=2) + "\n"
    if compare:
        if meta.read_text(encoding="utf8") != text:
            raise ValueError("Sound manifest differs from generator")
    else:
        meta.write_text(text, encoding="utf8", newline="\n")


if __name__ == "__main__":
    args = ArgumentParser(description=__doc__)
    args.add_argument("--wav-dir", type=Path, help="export uncompressed mono 16-bit masters")
    args.add_argument("--compare", action="store_true", help="regenerate in memory and compare to bundled assets")
    opt = args.parse_args()
    generate(opt.wav_dir, opt.compare)
