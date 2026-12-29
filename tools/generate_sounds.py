"""Original mono equipment effects for NucleoLab. Run offline with Python 3.11+,
numpy and SoundFile 0.13.1 (libsndfile 1.2.2). Only the encoder uses SoundFile.
All oscillators, envelopes and seeded noise are synthesized here, without samples.
"""
from io import BytesIO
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
    if name == "tokamak_ignite":
        return hit(t, .22) * (noise + sin(82, t)) + math.exp(-2 * t) * (
            .65 * sin(135 + 225 * t, t) + .28 * sin(297 + 113 * t, t) + .65 * low)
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


def generate():
    (OUT / "sounds").mkdir(parents=True, exist_ok=True)
    clips = {
        "geiger_click": (.045, .42), "reactor_scram_alarm": (1.6, .64),
        "mri_larmor_pulse": (1.05, .50), "turbine_hum": (2.0, .44),
        "tokamak_ignite": (1.25, .56), "cryo_ln2_hiss": (1.28, .35),
        "beam_pulse": (.31, .46), "calibration_chime": (.54, .40),
        "rover_drive": (2.0, .38)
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
            if name == "rover_drive":
                # A very short join prevents clicks without a long dip every loop.
                env = min(1, t / .003, (seconds - t) / .003)
            samples.append(env * signal(name, t, noise, low))
        gain = peak / max(map(abs, samples))
        buf = BytesIO()
        sf.write(buf, [s * gain for s in samples], RATE, format="OGG", subtype="VORBIS")
        path = OUT / "sounds" / (name + ".ogg")
        path.write_bytes(canonical_ogg(bytearray(buf.getvalue()), serial))
        catalog[name] = {"subtitle": "subtitles.nucleolab." + name, "sounds": ["nucleolab:" + name]}
        print(name, len(samples), "frames")
    (OUT / "sounds.json").write_text(json.dumps(catalog, indent=2) + "\n", encoding="utf8", newline="\n")


if __name__ == "__main__":
    generate()
