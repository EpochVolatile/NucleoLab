"""Draw NucleoLab's pixel art with the standard library. Run from any directory."""
from pathlib import Path
import struct
import zlib

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/nucleolab/textures"
CLEAR = (0, 0, 0, 0)


def rgba(code):
    raw = bytes.fromhex(code)
    return tuple(raw) + ((255,) if len(raw) == 3 else ())


def chunk(name, data):
    return struct.pack(">I", len(data)) + name + data + struct.pack(">I", zlib.crc32(name + data))


def write(name, pixels):
    height, width = len(pixels), len(pixels[0])
    assert all(len(row) == width for row in pixels)
    ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    raw = b"".join(b"\x00" + b"".join(bytes(p) for p in row) for row in pixels)
    target = ROOT / (name + ".png")
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr)
                       + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


def sprite(name, rows, colors):
    palette = {key: rgba(value) for key, value in colors.items()}
    palette["."] = CLEAR
    assert len(rows) == 16 and all(len(row) == 16 for row in rows), name
    write(name, [[palette[c] for c in row] for row in rows])


def canvas(color=CLEAR, w=16, h=16):
    return [[color] * w for _ in range(h)]


def box(p, x1, y1, x2, y2, color):
    if isinstance(color, str):
        color = rgba(color)
    for y in range(y1, y2 + 1):
        for x in range(x1, x2 + 1):
            p[y][x] = color


def stamp(p, x, y, rows, color):
    for dy, row in enumerate(rows):
        for dx, char in enumerate(row):
            if char not in ". ":
                p[y + dy][x + dx] = rgba(color)


def noise(x, y, seed=0):
    v = (x * 331 + y * 193 + seed * 17) ** 2
    return (v // 37 + v // 7 + x * y) % 101


def shade(base, delta):
    return tuple(max(0, min(255, c + delta)) for c in base[:3]) + (base[3],)


def speckle(base, strength, seed=0):
    return [[shade(rgba(base), (noise(x, y, seed) - 50) * strength // 50)
             for x in range(16)] for y in range(16)]


def frame(p, x1, y1, x2, y2, light, dark):
    box(p, x1, y1, x2, y1, light)
    box(p, x1, y1, x1, y2, light)
    box(p, x2, y1, x2, y2, dark)
    box(p, x1, y2, x2, y2, dark)


def casing(base="526879"):
    p = speckle(base, 5)
    frame(p, 0, 0, 15, 15, "98abba", "182633")
    frame(p, 1, 1, 14, 14, "6d8192", "304254")
    for x in (2, 13):
        for y in (2, 13):
            p[y][x] = rgba("172434")
            p[y-1][x] = rgba("d9e5ed")
    return p


def shielding():
    # Cleaved facets and dark undersides distinguish the three minerals even in low light.
    for name, seed, colors in [
        ("galena", 1, ("3b384f", "746e99", "aaaaca", "dfdfed")),
        ("uraninite", 2, ("24222b", "403e42", "736142", "e2a850")),
        ("borax", 3, ("40697a", "79adbc", "b6e2e4", "f0ffff")),
    ]:
        p = speckle("76777c", 21, seed)
        for x, y in [(2, 1), (9, 2), (5, 6), (11, 10), (1, 12)]:
            x += noise(x, y, seed) % 3 - 1
            for dy, row in enumerate((".32.", "3210", "2100", ".00.")):
                for dx, c in enumerate(row):
                    if c != ".":
                        p[y+dy][x+dx] = rgba(colors[int(c)])
        write("block/" + name + "_ore", p)
    p = speckle("58576e", 6)
    frame(p, 0, 0, 15, 15, "85849a", "302f41")
    frame(p, 2, 2, 13, 13, "474658", "71708a")
    stamp(p, 4, 5, ["###..#..", "#..#.#..", "###..###", "#....#.#", "#....###"], "b6b5c9")
    write("block/lead_block", p)
    p = canvas(rgba("75b3d330"))
    frame(p, 0, 0, 15, 15, "8caec8", "374961")
    frame(p, 1, 1, 14, 14, "577791c0", "9cbfd4b0")
    for x, y in [(3, 6), (9, 12), (6, 8)]:
        for i in range(4):
            p[y-i][x+i] = rgba("e1fbff9a")
    write("block/lead_glass", p)
    p = speckle("919293", 19)
    for x, y in ((2, 13), (8, 5), (4, 4), (12, 9), (9, 12), (1, 6), (13, 1)):
        box(p, x, y, x+1, y, "616974")
        p[y+1][x] = rgba("c1c1bc")
    write("block/heavy_concrete", p)
    p = speckle("e6d9b4", 6)
    frame(p, 0, 0, 15, 15, "fff5d8", "c6b990")
    for i in (4, 10):
        box(p, 1, i, 14, i, "d4c79e")
        box(p, 1, i+1, 14, i+1, "ede4c4")
    write("block/paraffin_block", p)
    for name, color, glyph in [
        ("alpha", "ffcc54", [".......", ".##..#.", "#..##..", "#..##..", "#..##..", ".##..#.", "......."]),
        ("beta", "55c5ff", ["..###..", ".#...#.", ".#.##..", ".#...#.", ".#...#.", ".####..", ".#....."]),
        ("gamma", "d5a4ff", [".......", "#....#.", ".#..#..", "..##...", "..##...", "..#....", ".#....."]),
    ]:
        p = casing()
        box(p, 3, 3, 12, 12, "172431")
        frame(p, 3, 3, 12, 12, "20313e", "8397a7")
        stamp(p, 5, 4, glyph, color)
        for x in (5, 8, 11):
            box(p, x-1, 1, x, 1, color)
            box(p, x-1, 13, x, 13, color)
        write("block/calibration_source_" + name, p)


def instruments():
    colors = {"#": "132439", "S": "758e9c", "W": "d7e7ec", "D": "324e64",
              "A": "ffd46a", "O": "df8342", "C": "4bd6f0", "B": "207295"}
    sprite("item/geiger_counter", [
        "................",
        "....#####...###.",
        "...#SSSSS#..#W#.",
        "..#########.#S#.",
        ".#AWWWWWWAO##W#.",
        ".#A######AO##S#.",
        ".#A#CCDC#AO##W#.",
        ".#A#DDCC#AO##S#.",
        ".#A######AO##D#.",
        ".#AAAAAAAO#.#D#.",
        ".#A#S#D#SO#.#D#.",
        ".#A###D##O#..#..",
        ".#OOOOOOOO#..#..",
        "..########..#...",
        "........####....",
        "................",
    ], colors)
    sprite("item/personal_dosimeter", [
        "................",
        "......####......",
        ".....#WSSS#.....",
        "....##W##S##....",
        "...#DDDDDDDD#...",
        "...#WSSSSSSS#...",
        "...#W######S#...",
        "...#W#CCCB#S#...",
        "...#W#BCBC#S#...",
        "...#W######S#...",
        "...#WWWWWWWS#...",
        "...#W#D##A#S#...",
        "...#WSSSSSSS#...",
        "....########....",
        "................",
        "................",
    ], colors)
    armor = {
        "helmet": ["..######..", ".#WWWWWS#.", "#WWSWWSSS#", "#BCCCCCCB#", "#BCBBDDBB#",
                   "#DDDDDDDD#", "#SW####WS#", ".#S#..#S#.", "..#....#.."],
        "chestplate": ["..###....###..", ".#WW#...#WW#..", "#WWW#SS#SWWW#.", "#SWWW##WWWSSS#",
                       "#C#WWDWWWWS#C#", "###WWDWWBCS###", "..#WWDWWBBS#..", "..#WWDWWSSS#..",
                       "..#CCBCCBBC#..", "..#WWDWWSSS#..", "..##########.."],
        "leggings": ["##########", "#CCBBCCBB#", "#WSSSSSSS#", "#WWWSSSSS#", "#WWW##WSS#",
                     "#WWS##WSS#", "#SWS##SSS#", "#CCC##BCC#", "#WWS##WSS#", "####..####"],
        "boots": [".####..####.", ".#WS#..#SS#.", ".#CC#..#BC#.", ".#WS#..#WS#.",
                  "#WWS#..#SWS#", "#DDD#..#DDD#", "#####..#####"],
    }
    for name, rows in armor.items():
        p = canvas()
        for y, row in enumerate(rows):
            for x, c in enumerate(row):
                if c != ".":
                    p[y + (16-len(rows))//2][x + (16-len(row))//2] = rgba(colors[c])
        write("item/lab_" + name, p)

    # The 64×32 armor UV grid is normalized. Each texel here covers four UV
    # units across and two down. Keep the unused hat overlay transparent.
    for layer in (1, 2):
        p = canvas()
        box(p, 0, 8, 13, 15, "c7dce5")
        box(p, 0, 8, 13, 9, "e4f5f8")
        box(p, 0, 13, 13, 13, "2388aa")
        box(p, 0, 15, 13, 15, "708b9a")
        if layer == 1:
            # Hood, smoked seal, cyan visor and side clasps.
            box(p, 0, 0, 7, 4, "d5e8ee")
            box(p, 0, 5, 7, 6, "29465c")
            box(p, 2, 5, 3, 5, "50c8de")
            box(p, 2, 5, 2, 5, "9feef5")
            box(p, 2, 6, 3, 6, "1d7794")
            box(p, 0, 7, 7, 7, "6a889e")
            for x in (0, 5):
                box(p, x, 5, x, 5, "e6ab52")
            # Collar, ID badge, belt, insulated gloves and boots.
            box(p, 4, 10, 9, 10, "8badbd")
            box(p, 6, 11, 6, 11, "2586a6")
            box(p, 4, 13, 9, 13, "3b6076")
            box(p, 5, 13, 5, 13, "efb957")
            box(p, 10, 14, 13, 15, "36546b")
            box(p, 0, 14, 3, 15, "253b51")
        else:
            box(p, 0, 10, 0, 12, "91aebb")
            box(p, 2, 10, 2, 12, "91aebb")
            box(p, 4, 11, 9, 11, "517189")
        write("models/armor/lab_suit_layer_" + str(layer), p)


def analysis_tools():
    p = casing()
    box(p, 3, 3, 12, 9, "0c202d")
    frame(p, 3, 3, 12, 9, "263543", "a6becb")
    for x, h, color in [(4, 2, "ffcf6d"), (7, 4, "5ed5ff"), (10, 3, "bd97fa")]:
        box(p, x, 9-h, x+1, 8, color)
    box(p, 4, 11, 11, 13, "203747")
    box(p, 5, 12, 10, 12, "6fdfec")
    write("block/nuclide_analyzer", p)
    sprite("item/nuclide_sample", [
        "................",
        ".....######.....",
        "....#SSWWSS#....",
        "....#DDDDDD#....",
        ".....#W..S#.....",
        ".....#C..S#.....",
        ".....#W..S#.....",
        ".....#W..S#.....",
        ".....#SSSS#.....",
        ".....#WWBW#.....",
        ".....#SSSS#.....",
        ".....#C.AO#.....",
        ".....#WAOO#.....",
        ".....#SAAS#.....",
        "......####......",
        "................",
    ], {"#": "18293b", "S": "87aabc", "W": "e2f6fb", "D": "375569",
        "C": "80eaff", "A": "fec655", "O": "c77343", "B": "1b678d"})


def reactor_parts():
    p = speckle("bac7c9", 6)
    frame(p, 0, 0, 15, 15, "e6eef1", "717f8c")
    box(p, 1, 5, 14, 6, "628898")
    box(p, 1, 7, 14, 7, "356375")
    for x in (2, 13):
        for y in (2, 13):
            p[y][x] = rgba("677c88")
    write("block/reactor_pool_wall", p)
    p = casing()
    for y in (3, 7, 11):
        for x in (3, 7, 11):
            box(p, x, y, x+1, y+1, "162c3c")
            box(p, x, y+2, x+1, y+2, "91a6b6")
    write("block/reactor_core_grid", p)
    p = speckle("3f414b", 9)
    frame(p, 0, 0, 15, 15, "686974", "242732")
    for i in (4, 8, 12):
        box(p, i, 1, i, 14, "2d2f37")
        box(p, i+1, 1, i+1, 14, "50525c")
    write("block/graphite_moderator", p)
    for name, color, light in [("leu_fuel_assembly", "c59531", "ffe098"),
                               ("control_rod_assembly", "ac483c", "ff9071")]:
        p = casing()
        box(p, 3, 2, 12, 13, "203042")
        for x in [4, 7, 10]:
            box(p, x, 2, x+1, 13, "7894a8")
            box(p, x, 3, x, 12, "cce2ef")
        for y in (3, 11):
            box(p, 2, y, 13, y+1, color)
            box(p, 3, y, 12, y, light)
        if name.startswith("control"):
            stamp(p, 6, 6, ["#..#", "####", ".##."], light)
        write("block/" + name, p)
    p = casing()
    box(p, 3, 3, 12, 10, "0d263b")
    for i, y in enumerate([8, 8, 7, 5, 6, 7, 7, 7]):
        p[y][4+i] = rgba("5ce7fb")
    box(p, 4, 12, 7, 12, "b7d1de")
    box(p, 10, 12, 11, 13, "f45f51")
    write("block/pool_reactor_controller", p)


def power_parts():
    p = casing()
    box(p, 3, 3, 12, 12, "1e3446")
    for y in (4, 7, 10):
        box(p, 4, y, 11, y+1, "ae623d")
        box(p, 5, y, 10, y, "ffaf73")
    box(p, 10, 5, 11, 7, "e18c55")
    box(p, 4, 8, 5, 10, "e18c55")
    box(p, 2, 4, 3, 5, "68d5fa")
    box(p, 12, 10, 13, 11, "ff8b62")
    write("block/heat_exchanger", p)
    p = casing()
    box(p, 3, 3, 12, 12, "152b39")
    stamp(p, 3, 3, ["...##.....", "..####....", "...###..#.", "....##..##", "#...######",
                    "######...#", "##..##....", ".#..###...", "....####..", ".....##..."], "8eafbf")
    box(p, 7, 7, 8, 8, "fdd47c")
    write("block/steam_turbine", p)
    p = casing("40566c")
    box(p, 3, 4, 12, 12, "0c2133")
    frame(p, 3, 4, 12, 12, "9cbaca", "63859c")
    box(p, 6, 3, 9, 3, "f9c85f")
    for i, color in enumerate(("377d9a", "4cd6da", "86f2ce")):
        box(p, 5, 6 + 2 * i, 10, 6 + 2 * i, color)
    write("block/energy_buffer", p)
    p = canvas()
    for y in range(16):
        for x in range(16):
            v = max(0.0, 1 - ((x - 7.5) ** 2 + (y - 7.5) ** 2) / 64)
            p[y][x] = (round(90 + 165 * v), round(160 + 95 * v), 255, round(255 * v))
    write("effect/cherenkov", p)


def applications():
    p = casing("69919a")
    box(p, 3, 3, 12, 12, "366473")
    box(p, 6, 4, 9, 11, "e7fff7")
    box(p, 4, 6, 11, 9, "e7fff7")
    box(p, 7, 5, 8, 10, "72d7d5")
    box(p, 5, 7, 10, 8, "72d7d5")
    write("block/medical_isotope_generator_top", p)

    p = casing("544e66")
    box(p, 2, 4, 13, 11, "221f31")
    for x in range(3, 13):
        for y in (3, 4, 11, 12):
            p[y][x] = rgba("f0b54a" if (x+y) % 4 < 2 else "221f31")
    box(p, 6, 6, 9, 9, "82729d")
    box(p, 7, 7, 8, 8, "c2b2e3")
    write("block/gamma_irradiator_top", p)

    p = casing("263545")
    for x in range(3, 14, 2):
        box(p, x, 2, x, 13, "172735")
        box(p, x-1, 3, x-1, 12, "87a0b4")
    box(p, 5, 5, 10, 10, "263545")
    frame(p, 5, 5, 10, 10, "bed5e1", "657587")
    box(p, 7, 7, 8, 8, "ed9850")
    write("block/rtg_generator_top", p)

    p = casing("62929b")
    box(p, 3, 3, 12, 12, "163649")
    frame(p, 3, 3, 12, 12, "24566d", "b5edf0")
    box(p, 5, 2, 6, 8, "45cddd")
    box(p, 5, 2, 5, 8, "abfaff")
    box(p, 4, 2, 7, 2, "f6e6c6")
    box(p, 4, 8, 7, 8, "fff8e1")
    box(p, 6, 9, 6, 10, "56e9fb")
    box(p, 9, 6, 11, 6, "74ddd6")
    box(p, 10, 5, 10, 7, "74ddd6")
    box(p, 5, 11, 8, 11, "dcefff")
    box(p, 9, 13, 11, 13, "68ffe6")
    write("block/medical_isotope_generator", p)

    p = casing("514e6e")
    box(p, 2, 4, 13, 12, "201b30")
    frame(p, 2, 4, 13, 12, "9d99ba", "141727")
    for x in range(4, 12):
        p[2][x] = rgba("ffc64a" if x % 4 < 2 else "1b192c")
        p[3][x] = rgba("f79e37" if (x+1) % 4 < 2 else "211c31")
    box(p, 4, 5, 9, 10, "866ea7")
    box(p, 5, 6, 8, 9, "322d52")
    box(p, 5, 6, 6, 6, "d7bafa")
    box(p, 5, 7, 5, 7, "b499dc")
    box(p, 11, 6, 11, 9, "ffd986")
    box(p, 6, 13, 8, 13, "d4a6fc")
    write("block/gamma_irradiator", p)

    p = casing("253a4a")
    box(p, 2, 3, 13, 12, "111e2e")
    for x in (2, 4, 6, 9, 11, 13):
        box(p, x, 2, x, 13, "637e94")
        box(p, x, 3, x, 5, "9ab1c2")
        box(p, x, 10, x, 12, "465365")
    box(p, 6, 4, 9, 11, "994826")
    frame(p, 6, 4, 9, 11, "e18242", "c46332")
    box(p, 7, 5, 8, 10, "ffce6b")
    box(p, 7, 6, 7, 9, "fff0b7")
    for y in (3, 12):
        box(p, 5, y, 10, y, "c5d5df")
    write("block/rtg_generator", p)

    for name, base, hi in [("pu238", "cb622f", "ffdd80"), ("sr90", "247fc1", "8beaff")]:
        p = canvas()
        box(p, 4, 1, 11, 14, "111e2a")
        box(p, 3, 3, 12, 12, "111e2a")
        box(p, 5, 2, 10, 13, "98afc1")
        box(p, 6, 2, 7, 13, "edf8fd")
        box(p, 9, 2, 10, 13, "556879")
        box(p, 4, 4, 11, 11, "26384c")
        box(p, 5, 5, 10, 10, base)
        box(p, 6, 5, 6, 10, hi)
        box(p, 4, 3, 11, 3, "d8e4e9")
        box(p, 4, 12, 11, 12, "889aa8")
        stamp(p, 8, 6, ["#.", "##", ".#"] if name == "pu238" else ["##", "..", "##"], hi)
        write("item/" + name + "_cartridge", p)

    p = canvas()
    box(p, 5, 1, 10, 14, "132834")
    box(p, 4, 5, 11, 13, "132834")
    box(p, 5, 6, 10, 12, "b0e6f7")
    box(p, 6, 3, 9, 13, "6ab1be")
    box(p, 5, 2, 10, 3, "ccdada")
    box(p, 6, 8, 9, 12, "1887b6")
    box(p, 6, 7, 9, 8, "39d8e2")
    box(p, 6, 6, 6, 10, "eeffff")
    stamp(p, 11, 2, [".#.", "###", ".#."], "61e6eb")
    write("item/tc99m_tracer", p)

    p = canvas()
    for x, y in ((2, 9), (6, 11), (10, 9)):
        stamp(p, x, y, ["..##", ".###", "####", "###.", "##.."], "493825")
        stamp(p, x, y, ["..#.", ".##.", "##..", "#..."], "e29847")
        stamp(p, x, y, ["....", ".#..", "#..."], "ffeb87")
    stamp(p, 2, 2, [".......####", ".###..#####", "#####.####.", ".########..", "..####.....",
                     "....##.....", "....##....."], "296342")
    stamp(p, 2, 2, [".......###.", ".###..##...", "..###.#....", "....##.....", ".....#.....",
                     ".....#....."], "91db70")
    write("item/selected_seeds", p)


def cloud_chamber():
    p = casing("213444")
    box(p, 1, 3, 14, 7, "0c182a")
    box(p, 1, 3, 14, 3, "31637c")
    box(p, 1, 7, 14, 7, "7cbdcc")
    box(p, 3, 4, 6, 4, "49859d")
    box(p, 3, 5, 4, 5, "274460")
    box(p, 0, 9, 15, 12, "152232")
    for x in range(1, 15, 2):
        box(p, x, 9, x, 12, "456476")
        box(p, x, 10, x, 11, "75a0b6")
    box(p, 5, 9, 10, 13, "152434")
    stamp(p, 6, 9, ["#..#", ".##.", "####", ".##.", "#..#"], "8beaff")
    write("block/cloud_chamber", p)
    p = speckle("060b16", 3, 9)
    for y in range(3, 13):
        p[y][2] = p[y][13] = rgba("123043")
    for x in (3, 6, 9, 12):
        p[2][x] = p[13][x] = rgba("3d6277")
    write("block/cloud_chamber_top", p)
    p = casing("253747")
    box(p, 4, 4, 11, 11, "17293c")
    for i in (0, 15):
        box(p, 5, i, 10, i, "5cc9e5")
    write("block/cloud_chamber_base", p)
    for reverse in (False, True):
        p = casing("3a4854")
        for y in range(3, 14, 2):
            box(p, 0, y, 15, y, "833a2a")
            box(p, 0, y-1, 15, y-1, "ce7045")
            box(p, 2, y-1, 4, y-1, "ffa66a")
            box(p, 11, y-1, 13, y-1, "e3905a")
        box(p, 4, 3, 11, 12, "1b2839")
        frame(p, 4, 3, 11, 12, "304154", "684539")
        arrow = ["..##..", ".####.", "######", "..##..", "..##..", "..##.."]
        stamp(p, 5, 5, arrow[::-1] if reverse else arrow, "ff867e" if reverse else "77edff")
        write("block/electromagnet_coil" + ("_reverse" if reverse else ""), p)
    p = casing("633d32")
    for i in range(1, 6):
        frame(p, i, i, 15-i, 15-i, "ffaa6c" if i%2 else "823c26", "c0633b" if i%2 else "5c2f27")
    box(p, 6, 6, 9, 9, "acbcc4")
    write("block/electromagnet_coil_top", p)
    p = canvas()
    for y in range(16):
        for x in range(16):
            a = max(0, 1 - abs(y - 7.5) / 8)
            opacity = min(255, int(420 * a**3)) * (85 + noise(x, y) % 16) // 100
            p[y][x] = (255, 255, 255, opacity)
    write("effect/vapor", p)
    # Soft pixel-edged condensate. Transparent corners keep the billboards
    # from outlining squares against the sky, including shader shadow passes.
    p = canvas()
    for y in range(16):
        for x in range(16):
            r2 = ((2*x-15)**2 + (2*y-15)**2)
            edge = max(0, 240 - r2 + noise(x,y) % 38 - 18)
            alpha = min(226, edge * edge // 227)
            p[y][x] = (242, 248, 255, alpha)
    write("effect/condensate", p)
    p = canvas(rgba("f7ffff04"))
    frame(p, 0, 0, 15, 15, "b7ecff27", "51829918")
    for x in range(1, 6):
        p[6-x][x] = rgba("a0ebff30")
        p[15-x][x+9] = rgba("a0ebff1d")
    write("effect/window", p)


def particle_bench():
    p = casing("355266")
    box(p, 2, 3, 13, 12, "111e2f")
    for x in (1, 3, 11, 13):
        box(p, x, 4, x+1, 10, "83432b")
        for y in (4, 6, 8, 10):
            box(p, x, y, x+1, y, "f49b64")
    box(p, 5, 4, 10, 10, "27526f")
    box(p, 6, 6, 9, 6, "a4f7ff")
    box(p, 7, 7, 8, 8, "46d5ff")
    box(p, 5, 12, 10, 12, "7aa0af")
    write("block/cyclotron", p)
    p = casing("304455")
    for y in range(1, 15):
        for x in range(1, 15):
            d = (x - 7.5)**2 + (y - 7.5)**2
            if d < 49:
                p[y][x] = rgba("0c1c29")
            if d < 37 and x not in (7, 8):
                p[y][x] = rgba(("5aa4bb" if d > 24 else "275d7d") if x < 7 else
                               ("eb9652" if d > 24 else "9a552f"))
    box(p, 7, 7, 8, 8, "fff7b2")
    write("block/cyclotron_top", p)

    p = casing("4c5962")
    box(p, 2, 4, 13, 11, "17202c")
    frame(p, 2, 4, 13, 11, "273747", "9cb0b9")
    box(p, 3, 7, 12, 7, "ffd669")
    box(p, 7, 5, 8, 9, "d38229")
    box(p, 7, 5, 7, 9, "fff295")
    for x in (4, 6, 8, 10):
        box(p, x, 13, x, 13, "6dded6")
    write("block/rutherford_bench", p)
    p = casing("29333f")
    for y in range(1, 15):
        for x in range(1, 15):
            d = (x - 7.5)**2 + (y - 7.5)**2
            if d < 47:
                p[y][x] = rgba("101925")
            if 26 < d < 42:
                p[y][x] = rgba("a0ede6" if (x+y) % 3 else "377e89")
    box(p, 1, 7, 14, 7, "efac38")
    box(p, 7, 6, 8, 9, "ffdf78")
    for j in range(4):
        p[6-j][6-j] = rgba("f9de70")
    write("block/rutherford_bench_top", p)

    for name, color, pattern in [
        ("o18", "70e5f8", [".##.", "#..#", "#..#", "#..#", ".##."]),
        ("ne22", "ffae79", ["#..#", "##.#", "#.##", "#..#", "#..#"]),
        ("mo98", "d7b6ff", ["#..#", "####", "#..#", "#..#", "#..#"]),
        ("co59", "799ff4", [".###", "#...", "#...", "#...", ".###"]),
    ]:
        p = canvas()
        box(p, 2, 2, 13, 13, "0d1e2c")
        box(p, 3, 1, 12, 14, "0d1e2c")
        box(p, 1, 3, 14, 12, "0d1e2c")
        box(p, 3, 3, 12, 12, "2a4156")
        frame(p, 2, 3, 13, 12, "baceda", "526578")
        box(p, 4, 2, 11, 3, color)
        box(p, 4, 12, 11, 13, color)
        stamp(p, 6, 5, pattern, color)
        box(p, 3, 5, 3, 9, "6f8896")
        box(p, 12, 5, 12, 9, "6f8896")
        write("item/" + name + "_target", p)


def fuel_cycle():
    # Stacked drum, yellow inspection band and a recessed rotor on the top face.
    p = casing("566779")
    box(p, 3, 2, 12, 13, "132534")
    for x in (4, 7, 10):
        box(p, x, 3, x+1, 12, "627e91")
        box(p, x, 3, x, 11, "cadfe1")
        box(p, x, 4, x+1, 4, "268293")
        box(p, x, 10, x+1, 10, "497384")
    box(p, 3, 7, 12, 8, "2d4251")
    box(p, 4, 7, 7, 7, "7efbf4")
    box(p, 10, 7, 11, 7, "ffbe55")
    write("block/gas_centrifuge", p)
    p = casing("394f60")
    for y in range(1, 15):
        for x in range(1, 15):
            d = (x - 7.5)**2 + (y - 7.5)**2
            if d < 47:
                k = 0 if d > 37 or d < 5 else 1 if d > 27 else 2
                p[y][x] = rgba(("142537", "a3bdc8", "337586")[k])
    for x, y in [(6, 3), (9, 6), (6, 9), (3, 6)]:
        box(p, x, y, x+3, y+3, "142a3b")
        box(p, x+1, y+1, x+2, y+2, "73dce6")
    box(p, 7, 7, 8, 8, "efb24e")
    write("block/gas_centrifuge_top", p)

    p = speckle("465363", 6)
    for x in range(0, 16, 5):
        box(p, x, 2, x, 13, "192639")
        if x < 15:
            box(p, x+1, 2, x+1, 13, "bdced6")
            box(p, x+2, 2, x+2, 13, "758ca1")
            box(p, x+3, 2, x+3, 13, "405e75")
    for y in (0, 13):
        box(p, 0, y, 15, y+2, "237593")
        box(p, 0, y, 15, y, "7ee4ec")
        box(p, 0, y+2, 15, y+2, "162e43")
    write("block/spent_fuel_rack", p)
    p = casing("355673")
    for x in (1, 6, 11):
        for y in (1, 6, 11):
            box(p, x, y, x+3, y+3, "142535")
            frame(p, x, y, x+3, y+3, "87cbdc", "336580")
            box(p, x+1, y+1, x+2, y+1, "3a869e")
    write("block/spent_fuel_rack_top", p)

    p = casing("504b4b")
    box(p, 2, 4, 13, 12, "1d202b")
    frame(p, 2, 4, 13, 12, "27242a", "c3825e")
    box(p, 3, 5, 12, 10, "7f3827")
    box(p, 4, 6, 11, 9, "db5728")
    box(p, 5, 8, 10, 9, "ffc66d")
    for x in (4, 7, 10):
        box(p, x, 5, x, 10, "422937")
    box(p, 5, 2, 8, 2, "77d9df")
    box(p, 10, 2, 11, 2, "eeba60")
    write("block/vitrification_kiln", p)
    p = casing("454652")
    for r, color in enumerate(["2a2e3d", "bf7755", "66362b", "351e24", "903d27", "e57a39", "ffcd83"]):
        frame(p, r+1, r+1, 14-r, 14-r, color, color)
    write("block/vitrification_kiln_top", p)

    p = casing("604633")
    box(p, 3, 1, 12, 14, "915427")
    box(p, 4, 1, 5, 14, "c08a4c")
    box(p, 11, 2, 12, 14, "6b402e")
    for y in (2, 11):
        box(p, 0, y, 15, y+2, "283344")
        box(p, 0, y, 15, y, "aec4d1")
        box(p, 1, y+1, 14, y+1, "62798a")
    box(p, 5, 5, 10, 10, "2c2631")
    stamp(p, 6, 6, ["#..#", ".##.", ".##.", "#..#"], "ffd36a")
    write("block/vitrified_waste_block", p)
    p = casing("384252")
    box(p, 3, 3, 12, 12, "625448")
    frame(p, 3, 3, 12, 12, "d7b486", "1c2233")
    for x in range(5, 11, 2):
        box(p, x, 5, x, 10, "d48646")
    write("block/vitrified_waste_block_top", p)

    p = speckle("384452", 6)
    frame(p, 0, 0, 15, 15, "667584", "172431")
    frame(p, 2, 2, 13, 13, "222b39", "839097")
    stamp(p, 4, 5, ["#..#...#", "#..#...#", "#..#.###", "#..#.#.#", ".##..###"], "afbdc9")
    write("block/depleted_uranium_block", p)
    p = canvas()
    box(p, 3, 3, 12, 12, "15202f")
    box(p, 5, 2, 10, 13, "15202f")
    box(p, 4, 4, 11, 11, "374e63")
    box(p, 5, 3, 10, 12, "556879")
    box(p, 5, 3, 10, 5, "c5d5da")
    box(p, 4, 4, 11, 4, "e1f7ef")
    box(p, 5, 6, 6, 11, "91adbd")
    box(p, 4, 8, 11, 9, "f2b84a")
    box(p, 5, 8, 6, 8, "fff2af")
    write("item/enriched_uranium_pellet", p)
    p = canvas()
    for i in range(5):
        x, y = 1+i, 8-i
        box(p, x, y, x+9, y+4, "132332")
        box(p, x+1, y, x+8, y+3, "36475a")
        box(p, x+1, y, x+8, y, "8a9fad")
    box(p, 5, 3, 13, 3, "132332")
    box(p, 6, 4, 13, 4, "cad5db")
    box(p, 2, 8, 9, 8, "bfd0db")
    box(p, 3, 9, 8, 10, "4e6478")
    box(p, 3, 9, 4, 9, "8da6b9")
    write("item/depleted_uranium_ingot", p)
    p = canvas()
    box(p, 3, 1, 12, 14, "19263b")
    box(p, 5, 0, 10, 1, "19263b")
    box(p, 5, 1, 10, 1, "ffb34e")
    for x in (4, 7, 10):
        box(p, x, 3, x+1, 12, "94513e")
        box(p, x, 3, x, 12, "e59956")
    for y in (2, 7, 12):
        box(p, 2, y, 13, y+1, "293d52")
        box(p, 3, y, 12, y, "bdced4")
    box(p, 6, 7, 9, 7, "ffc751")
    write("item/spent_fuel_assembly", p)


def fusion():
    # Cyan windings, inset iron straps and a circular pole face.
    p = casing("23384b")
    box(p, 1, 2, 14, 13, "0d1d32")
    for y in (2, 5, 8, 11):
        box(p, 1, y, 14, y, "67ccdb")
        box(p, 1, y + 1, 14, y + 1, "237d9a")
    for x in (2, 11):
        box(p, x, 1, x + 2, 14, "263341")
        box(p, x, 1, x, 14, "96a9b2")
        box(p, x + 1, 1, x + 1, 14, "51687a")
        for y in (2, 12):
            box(p, x + 1, y, x + 1, y, "ecbe69")
    write("block/superconducting_coil", p)
    p = casing("1c3042")
    for r, color in [(6.65, "7897a4"), (5.65, "122039"), (4.65, "69dbe1"),
                     (3.65, "257792"), (2.65, "101e2f"), (1.65, "548399")]:
        for y in range(16):
            for x in range(16):
                if (x-7.5)**2 + (y-7.5)**2 < r*r:
                    p[y][x] = rgba(color)
    write("block/superconducting_coil_top", p)

    p = casing("394852")
    frame(p, 2, 2, 13, 13, "202e3b", "77848a")
    for x in (3, 6, 9, 12):
        box(p, x, 3, x, 12, "cf805a")
        box(p, x + 1, 3, x + 1, 12, "80473e")
        box(p, x, 4, x, 4, "f8bc7b")
    box(p, 2, 7, 13, 8, "2e3d4b")
    box(p, 6, 7, 9, 7, "ffb25c")
    write("block/tritium_blanket", p)
    p = casing("2f404d")
    for x in (2, 8):
        for y in (2, 8):
            box(p, x, y, x+5, y+5, "182632")
            box(p, x, y, x+4, y+4, "704d42")
            frame(p, x, y, x+4, y+4, "c1835d", "3f3336")
            box(p, x+1, y+1, x+3, y+1, "a46550")
    write("block/tritium_blanket_top", p)

    p = canvas(rgba("649ac20c"))
    frame(p, 0, 0, 15, 15, "91baca8a", "415d7899")
    for x in (0, 14):
        for y in (0, 14):
            box(p, x, y, x+1, y+1, "596e82")
            box(p, x, y, x, y, "adc8cc")
    stamp(p, 1, 2, ["...#", "..#.", ".#.."], "cbe9ff49")
    stamp(p, 11, 11, ["..#", ".#."], "a0d5fc33")
    write("block/vacuum_vessel_window", p)

    p = casing("304256")
    box(p, 1, 2, 14, 11, "091322")
    frame(p, 1, 2, 14, 11, "142336", "71949d")
    stamp(p, 3, 4, ["..######..", ".##....##.", "##......##", "##......##", ".##....##.", "..######.."], "cf56d9")
    stamp(p, 4, 5, ["..####..", ".#....#.", "#......#", ".#....#."], "ffb5eb")
    box(p, 7, 6, 8, 7, "58c6ef")
    box(p, 2, 13, 8, 13, "162637")
    box(p, 10, 13, 11, 13, "ffbf61")
    box(p, 13, 13, 13, 13, "65e2d6")
    write("block/tokamak_controller", p)
    for name, main, shade_color, symbol in [
            ("deuterium", "64e7fc", "236a9b", ["###.", "#..#", "#..#", "#..#", "###."]),
            ("tritium", "f58ee1", "813789", ["#####", "..#..", "..#..", "..#..", "..#.."]),
            ("helium3", "ffdc8a", "bb6f36", ["####", "...#", ".###", "...#", "####"])]:
        p = canvas()
        box(p, 5, 0, 10, 15, "122234")
        box(p, 3, 2, 12, 14, "112237")
        box(p, 4, 3, 11, 13, shade_color)
        box(p, 5, 3, 10, 12, main)
        box(p, 5, 1, 10, 2, "7996ab")
        box(p, 5, 1, 7, 1, "d0eaf5")
        box(p, 4, 4, 11, 4, "eefcff")
        box(p, 4, 12, 11, 12, "5c7989")
        box(p, 5, 13, 10, 13, "3a5869")
        stamp(p, 6 if name != "tritium" else 5, 6, symbol, "193146")
        write("item/" + name + "_cell", p)
    # Full-bright mesh tint and opacity are supplied per vertex.
    write("effect/luminous", canvas(rgba("ffffff")))


def collider():
    # The two beam colors recur on the rim, console and interaction point.
    p = casing("354660")
    for y, edge, line in [(2, "285e8b", "60eaff"), (9, "723c55", "ffad5b")]:
        box(p, 0, y, 15, y+4, "11192c")
        box(p, 0, y+1, 15, y+3, edge)
        box(p, 0, y+2, 15, y+2, line)
    for x in (2, 11):
        box(p, x, 0, x+2, 15, "1b2939")
        box(p, x, 0, x, 15, "7990a5")
        box(p, x+1, 0, x+1, 15, "475b73")
        for y in (1, 13):
            box(p, x+1, y, x+1, y+1, "c2d3db")
    write("block/beam_pipe", p)
    p = casing("293747")
    for k in (1, 3, 5):
        frame(p, k, k, 15-k, 15-k, "536581", "122033")
    for x, y in ((1, 1), (13, 1), (1, 13), (13, 13)):
        box(p, x, y, x+1, y+1, "acbcc5")
    box(p, 4, 7, 11, 8, "102031")
    box(p, 7, 4, 8, 11, "102031")
    for x, y, color in [(4,7,"51dbea"), (7,4,"e88e54"), (10,7,"51dbea"), (7,10,"e88e54")]:
        box(p, x, y, x+1, y+1, color)
    write("block/beam_pipe_top", p)

    p = casing("374765")
    box(p, 1, 2, 14, 11, "101a2c")
    frame(p, 1, 2, 14, 11, "101a2c", "8798b0")
    stamp(p, 3, 3, ["..#####..", ".#.....#.", "#.......#", "#.......#", "#.......#", ".#.....#.", "..#####.."], "64cde5")
    stamp(p, 4, 4, ["..#.#..", "...#...", ".#####.", "...#...", "..#.#.."], "ffc455")
    box(p, 7, 6, 7, 6, "fffdda")
    for x, color in [(2,"66e7fd"), (5,"3c5469"), (8,"ff8064"), (11,"ffc455")]:
        box(p, x, 13, x+1, 13, color)
    write("block/collider_controller", p)

    for top in (False, True):
        p = casing("27314b")
        for r, c in [(7.1, "132334"), (6.6, "7996c5"), (5.8, "453454"), (5.1, "dc724c"),
                     (4.3, "ffc970"), (3.6, "1c3852"), (2.7, "4dcad5"), (1.7, "0b1929")]:
            for y in range(16):
                for x in range(16):
                    if (x-7.5)**2 + (y-7.5)**2 < r*r:
                        p[y][x] = rgba(c)
        if top:
            for d in (0, 15):
                box(p, 7, d, 8, d, "ffb661")
                box(p, d, 7, d, 8, "5cdbea")
            box(p, 7, 7, 8, 8, "fff4da")
        else:
            box(p, 7, 2, 8, 13, "344767")
            box(p, 2, 7, 13, 8, "344767")
            box(p, 7, 7, 8, 8, "60eaff")
        write("block/detector_chamber" + ("_top" if top else ""), p)

    p = casing("344860")
    box(p, 1, 1, 14, 14, "0b172a")
    for y in range(4):
        for x in range(4):
            c = "55c6f1" if x == 3 else "72dcad" if y >= 2 else "ca99fc"
            box(p, 2+3*x, 2+3*y, 3+3*x, 3+3*y, c)
    box(p, 13, 2, 14, 3, "ffbd54")
    write("block/standard_model_display", p)
    p = casing("283953")
    for i, c in enumerate(["ca99fc", "72dcad", "55c6f1", "ffbd54"]):
        box(p, 3+i*3, 3, 4+i*3, 12, "10243a")
        box(p, 3+i*3, 6, 4+i*3, 9, c)
    write("block/standard_model_display_top", p)


def plant_part1():
    # Heavy riveted reactor-grade pressure steel hull
    p = speckle("3c4b5a", 6, 17)
    frame(p, 0, 0, 15, 15, "6c8294", "17222d")
    frame(p, 1, 1, 14, 14, "4e6273", "263544")
    box(p, 1, 7, 14, 8, "2c3b4a")
    for x in (2, 7, 13):
        for y in (2, 13):
            p[y][x] = rgba("141e28")
            p[y - 1][x] = rgba("9db3c4")
    write("block/vessel_hull", p)

    # Thick armored pressure-vessel observation glass
    p = canvas(rgba("69b8dc24"))
    frame(p, 0, 0, 15, 15, "6e8599", "1e2c3a")
    frame(p, 1, 1, 14, 14, "35495c", "89a5b8")
    for x in (1, 14):
        for y in (1, 14):
            p[y][x] = rgba("d4e6f0")
    for i in range(4):
        p[5 - i][2 + i] = rgba("dcf9ff70")
        p[13 - i][9 + i] = rgba("b5e8ff45")
    write("block/vessel_window", p)

    # Flanged coolant inlet/outlet nozzle port
    p = casing("3e4f5f")
    for r, col in [(6.4, "8ca4b5"), (5.4, "243341"), (4.2, "6ee7fc"), (3.0, "142330")]:
        for y in range(16):
            for x in range(16):
                if (x - 7.5) ** 2 + (y - 7.5) ** 2 < r * r:
                    p[y][x] = rgba(col)
    write("block/coolant_port", p)

    # Reactor industrial master controller bezel
    p = casing("334454")
    box(p, 2, 2, 13, 10, "0a1927")
    frame(p, 2, 2, 13, 10, "162c3d", "7ea2b8")
    for x, h, c in [(4, 5, "6ee7fc"), (6, 6, "84dbb1"), (8, 4, "ffc969"), (10, 5, "ff9a3c")]:
        box(p, x, 10 - h, x, 9, c)
    box(p, 3, 12, 8, 13, "2a4254")
    box(p, 4, 12, 7, 12, "84dbb1")
    box(p, 10, 12, 12, 13, "e24c45")
    write("block/plant_reactor_controller", p)

    # Core vertical fuel & moderator columns
    for name, band, hi, rod in [
        ("fuel_column_leu", "c99634", "ffe399", "839eb0"),
        ("fuel_column_mox", "b84038", "ff8d7a", "7d93a8"),
        ("fuel_column_thorium_salt", "d97926", "ffd570", "ffaa44"),
        ("fertile_blanket_column", "6b7d4c", "b9cc8f", "5c6d7a"),
    ]:
        p = casing("2a3948")
        box(p, 2, 1, 13, 14, "14212e")
        for x in (3, 7, 11):
            box(p, x, 1, x + 1, 14, rod)
            box(p, x, 1, x, 14, hi if name.endswith("salt") else "cfe3ef")
        for y in (3, 7, 11):
            box(p, 2, y, 13, y + 1, band)
            box(p, 3, y, 12, y, hi)
        write("block/" + name, p)

    p = casing("2c4a63")
    box(p, 3, 1, 12, 14, "1668a8")
    box(p, 5, 1, 10, 14, "38a6ff")
    box(p, 6, 1, 7, 14, "8ee8ff")
    for y in (4, 11):
        box(p, 2, y, 13, y, "91b2c7")
    write("block/moderator_water_column", p)

    p = speckle("363942", 8, 21)
    frame(p, 0, 0, 15, 15, "5f6370", "1b1d24")
    for x in (3, 7, 11):
        box(p, x, 1, x, 14, "24262e")
        box(p, x + 1, 1, x + 1, 14, "4b4f5c")
    write("block/moderator_graphite_column", p)

    # Roof-mounted CRDM drive collar & top actuator flange
    p = casing("455666")
    box(p, 4, 1, 11, 14, "1b2835")
    for x in (5, 8, 10):
        box(p, x, 1, x, 14, "93abbd")
    box(p, 2, 4, 13, 5, "c65042")
    box(p, 2, 10, 13, 11, "c65042")
    write("block/crdm_drive", p)
    p = casing("38495a")
    for r, col in [(5.8, "9cb4c5"), (4.4, "1d2c3a"), (2.8, "ff7a6b")]:
        for y in range(16):
            for x in range(16):
                if (x - 7.5) ** 2 + (y - 7.5) ** 2 < r * r:
                    p[y][x] = rgba(col)
    write("block/crdm_drive_top", p)

    # Glass-jacketed industrial coolant pipe
    p = canvas(rgba("80c7e628"))
    frame(p, 0, 0, 15, 15, "8ea6b8", "2b3c4d")
    frame(p, 1, 1, 14, 14, "485e72", "6b8599")
    for y in (0, 14):
        box(p, 3, y, 12, y + 1, "b7cad6")
    for x in (0, 14):
        box(p, x, 3, x + 1, 12, "b7cad6")
    write("block/coolant_pipe", p)

    # Centrifugal main coolant pump
    p = casing("375066")
    box(p, 3, 3, 12, 12, "102130")
    stamp(p, 4, 4, ["..####..", ".#.##.#.", "##.##.##", "########", "########", "##.##.##", ".#.##.#.", "..####.."], "56d2f5")
    box(p, 7, 7, 8, 8, "ffd66e")
    write("block/coolant_pump", p)
    p = casing("2c4052")
    for r, col in [(6.5, "88a2b5"), (5.2, "162738"), (3.6, "56d2f5"), (2.0, "ffd66e")]:
        for y in range(16):
            for x in range(16):
                if (x - 7.5) ** 2 + (y - 7.5) ** 2 < r * r:
                    p[y][x] = rgba(col)
    write("block/coolant_pump_top", p)

    # Pressurizer telemetry bezel
    p = casing("384e66")
    box(p, 4, 2, 11, 13, "0c1e2e")
    box(p, 5, 3, 10, 7, "d9f2ff")
    box(p, 5, 8, 10, 12, "38a6ff")
    box(p, 5, 7, 10, 7, "ffae52")
    write("block/pressurizer_unit", p)
    p = casing("31465c")
    box(p, 5, 5, 10, 10, "e08a42")
    box(p, 6, 6, 9, 9, "ffd078")
    write("block/pressurizer_unit_top", p)

    # Steam Generator & Intermediate Sodium Heat Exchanger towers
    for name, c1, c2 in [
        ("steam_generator_unit", "c9733c", "ffbe75"),
        ("intermediate_hx_unit", "8ea3b5", "e6f2fa"),
    ]:
        p = casing("3b4b5c")
        box(p, 2, 2, 13, 13, "132230")
        for x in (4, 7, 10):
            box(p, x, 3, x + 1, 12, c1)
            box(p, x, 3, x, 12, c2)
        box(p, 4, 3, 11, 4, c2)
        write("block/" + name, p)
        pt = casing("334354")
        for r, col in [(6.0, c1), (4.5, "182838"), (2.8, c2)]:
            for y in range(16):
                for x in range(16):
                    if (x - 7.5) ** 2 + (y - 7.5) ** 2 < r * r:
                        pt[y][x] = rgba(col)
        write("block/" + name + "_top", pt)

    # MSR Freeze Plug & Underground Salt Drain Tank
    p = casing("2c475c")
    box(p, 2, 2, 13, 13, "164a66")
    box(p, 4, 4, 11, 11, "6ee7fc")
    box(p, 6, 6, 9, 9, "e2ffff")
    for x in (1, 14):
        for y in (3, 7, 11):
            box(p, x, y, x, y + 1, "e08943")
    write("block/freeze_plug_block", p)

    p = casing("4a3c35")
    for x in range(2, 14, 2):
        box(p, x, 2, x, 13, "292221")
        box(p, x + 1, 2, x + 1, 13, "7a6152")
    box(p, 2, 6, 13, 9, "c4632b")
    box(p, 3, 7, 12, 8, "ffb752")
    write("block/salt_drain_tank", p)
    p = casing("3d332f")
    box(p, 2, 2, 13, 13, "241c1a")
    box(p, 4, 4, 11, 11, "d97926")
    box(p, 6, 6, 9, 9, "ffd070")
    write("block/salt_drain_tank_top", p)

    # WP-17: Giant multi-stage rotating turbine-generator & hyperbolic cooling tower
    p = casing("2d4756")
    for y in (3, 7, 11):
        box(p, 1, y, 14, y, "1a2e3b")
        box(p, 1, y + 1, 14, y + 1, "5c7d91")
    write("block/turbine_casing", p)

    p = canvas(rgba("7ac7e01f"))
    frame(p, 0, 0, 15, 15, "63869c", "1b2d3b")
    frame(p, 1, 1, 14, 14, "355063", "8eb0c4")
    for i in range(4):
        p[5 - i][2 + i] = rgba("e0fbff65")
        p[13 - i][9 + i] = rgba("b5e8ff40")
    write("block/turbine_window", p)

    p = casing("2c4657")
    box(p, 2, 2, 13, 10, "0a1927")
    frame(p, 2, 2, 13, 10, "183145", "7ea7bd")
    stamp(p, 4, 3, ["..####..", ".#....#.", "#..##..#", "#.#..#.#", ".#....#."], "6ee7fc")
    box(p, 7, 6, 11, 6, "ffc969")
    box(p, 3, 12, 7, 13, "84dbb1")
    box(p, 9, 12, 12, 13, "55c5ff")
    write("block/turbine_controller", p)

    p = casing("4c5c6b")
    box(p, 1, 4, 14, 11, "869dad")
    box(p, 1, 5, 14, 7, "d6e7f0")
    box(p, 1, 10, 14, 11, "3c4c5c")
    for x in (3, 8, 12):
        box(p, x, 4, x, 11, "2a3846")
    write("block/turbine_shaft", p)

    p = casing("384d5e")
    box(p, 2, 2, 13, 13, "132230")
    for i in range(4):
        box(p, 2 + i * 3, 2, 3 + i * 3, 13, "b7cad6")
        box(p, 2 + i * 3, 2, 2 + i * 3, 13, "ffe099")
    box(p, 6, 6, 9, 9, "e09a42")
    write("block/turbine_blade_rotor", p)

    p = casing("403942")
    for y in range(2, 14, 2):
        box(p, 1, y, 14, y, "d97c43")
        box(p, 1, y + 1, 14, y + 1, "874023")
    box(p, 5, 2, 10, 13, "293747")
    box(p, 6, 3, 9, 12, "ffbe6b")
    write("block/generator_coil_block", p)

    # Architectural pale reinforced concrete hyperbolic cooling tower shell
    p = speckle("cfd4d6", 11, 29)
    frame(p, 0, 0, 15, 15, "e3e7e8", "a2a9ad")
    box(p, 1, 7, 14, 7, "b5bcbf")
    box(p, 7, 1, 7, 14, "b5bcbf")
    write("block/cooling_tower_shell", p)

    p = casing("4a6070")
    box(p, 2, 3, 13, 12, "154a73")
    box(p, 3, 5, 12, 11, "38a6ff")
    for x in (4, 8, 11):
        box(p, x, 3, x, 9, "c4f3ff")
    write("block/condenser_basin", p)
    pt = casing("3e5261")
    box(p, 2, 2, 13, 13, "1a5f94")
    box(p, 4, 4, 11, 11, "52c8ff")
    box(p, 6, 6, 9, 9, "d4f9ff")
    write("block/condenser_basin_top", pt)


def plant_part2_wp19():
    # Natural Uranium CANDU bundle (warm olive-gold pressure tubes)
    p = casing("3f4d43")
    for x in (3, 7, 11):
        box(p, x, 2, x + 1, 13, "8fa868")
        box(p, x, 2, x, 13, "cfe09b")
    for y in (4, 11):
        box(p, 2, y, 13, y, "59695e")
    write("block/fuel_column_natural_u", p)

    # TRISO Ceramic Pebble Bed column (graphite matrix packed with dark ceramic micro-spheres)
    p = casing("2f3338")
    box(p, 2, 2, 13, 13, "1d2024")
    for py in (3, 7, 11):
        for px in (3, 7, 11):
            box(p, px, py, px + 2, py + 2, "596069")
            box(p, px, py, px + 1, py + 1, "b5bec7")
            p[py + 1][px + 1] = rgba("ffbe63")
    write("block/fuel_column_triso", p)

    # Heavy Water D2O calandria moderator channel (deep royal sapphire)
    p = casing("263d5c")
    box(p, 2, 2, 13, 13, "12316b")
    for x in (4, 8, 11):
        box(p, x, 2, x + 1, 13, "3378ff")
        box(p, x, 3, x, 12, "99c4ff")
    box(p, 2, 7, 13, 8, "1e4d9e")
    write("block/moderator_heavy_water_column", p)

    # Process Heat Hydrogen Reformer (ceramic high-temp manifold + cyan H2 gauge)
    p = casing("4a454d")
    box(p, 2, 2, 13, 13, "211b24")
    for x in (3, 6, 9, 12):
        box(p, x, 3, x + 1, 12, "d98038")
        box(p, x, 3, x, 11, "ffe299")
    box(p, 4, 6, 11, 9, "102a3b")
    box(p, 5, 7, 10, 8, "75f0ff")
    write("block/process_heat_reformer", p)
    pt = casing("3f3a42")
    for r, col in [(6.0, "d98038"), (4.2, "1f1c24"), (2.5, "75f0ff")]:
        for y in range(16):
            for x in range(16):
                if (x - 7.5) ** 2 + (y - 7.5) ** 2 < r * r:
                    pt[y][x] = rgba(col)
    write("block/process_heat_reformer_top", pt)

    # CANDU Online Refueling Gantry Machine
    p = casing("3c4f61")
    box(p, 2, 2, 13, 13, "182838")
    box(p, 2, 6, 13, 9, "c99c42")
    box(p, 3, 7, 12, 8, "ffe082")
    box(p, 6, 3, 9, 12, "7aa3ba")
    box(p, 7, 4, 8, 11, "d9f2ff")
    write("block/online_refuel_machine", p)
    pt = casing("314252")
    box(p, 3, 3, 12, 12, "203242")
    box(p, 5, 5, 10, 10, "e8b954")
    box(p, 7, 7, 8, 8, "ffffff")
    write("block/online_refuel_machine_top", pt)

    # Clean Industrial Hydrogen Cell item (crisp 16x16 pressurized H2 canister)
    sprite("item/hydrogen_cell", [
        "......kkkk......",
        ".....kssssk.....",
        "....kksssskk....",
        "...kssccccssk...",
        "...kscwwwwcsk...",
        "...kscwbbwcsk...",
        "...kscwbbwcsk...",
        "...kscwwwwcsk...",
        "...kscwbbwcsk...",
        "...kscwbbwcsk...",
        "...kscwwwwcsk...",
        "...kssccccssk...",
        "...kssssssssk...",
        "....kssssssk....",
        ".....kkkkkk.....",
        "................",
    ], {"k": "152533", "s": "9bb4c4", "c": "3ac9e8", "w": "e3fcff", "b": "1e6f91"})


def plant_part2_wp20():
    # Compact High-Density Naval Core Assembly (deep navy steel + electric cyan fins)
    p = casing("233245")
    box(p, 2, 2, 13, 13, "101b29")
    for x in (3, 6, 9, 12):
        box(p, x, 2, x + 1, 13, "337ab7")
        box(p, x, 2, x, 13, "9ce8ff")
    box(p, 2, 7, 13, 8, "d9a841")
    write("block/fuel_column_naval_compact", p)

    # Lead-Bismuth Freeze-Protection Trace Heater (pewter housing + glowing nichrome heating coils)
    p = casing("4a5059")
    box(p, 2, 2, 13, 13, "1f2329")
    for y in (3, 6, 9, 12):
        box(p, 3, y, 12, y, "d9532b")
        box(p, 4, y, 11, y, "ffbe59")
    box(p, 7, 2, 8, 13, "8c9aa8")
    write("block/coolant_heater_unit", p)
    pt = casing("3f454d")
    for r, col in [(6.0, "d9532b"), (4.5, "21262e"), (3.0, "ffbe59"), (1.5, "9eaab5")]:
        for y in range(16):
            for x in range(16):
                if (x - 7.5) ** 2 + (y - 7.5) ** 2 < r * r:
                    pt[y][x] = rgba(col)
    write("block/coolant_heater_unit_top", pt)


def fusion_mcf_part1():
    # Grand Fusion Facility Controller (deep aerospace titanium + cyan Lawson screen + amber status LEDs)
    p = casing("2d3b4d")
    box(p, 2, 2, 13, 10, "0d1926")
    frame(p, 2, 2, 13, 10, "4d7899", "162636")
    for x in range(3, 13):
        p[9 - ((x - 3) * (x - 3)) // 18][x] = rgba("f7c454")
    box(p, 6, 4, 9, 6, "c952f5")
    box(p, 7, 5, 8, 5, "ffffff")
    box(p, 2, 12, 5, 13, "5de8ff")
    box(p, 7, 12, 10, 13, "4fe386")
    box(p, 12, 12, 13, 13, "ff6e5e")
    write("block/fusion_facility_controller", p)

    # Cryostat Vacuum Hull (heavy bolted brushed cryogenic stainless steel with cold blue seam)
    p = casing("4c5b69")
    frame(p, 1, 1, 14, 14, "7d91a3", "283542")
    box(p, 2, 7, 13, 8, "344657")
    box(p, 7, 2, 8, 13, "344657")
    for x in (3, 12):
        for y in (3, 12):
            p[y][x] = rgba("a8c6db")
    box(p, 6, 6, 9, 9, "59a9c9")
    write("block/fusion_cryostat_wall", p)

    # LTS Superconducting Toroidal Field Coil (NbTi/Nb3Sn cold cryogenic blue-silver rib)
    p = casing("31485e")
    box(p, 2, 1, 13, 14, "16283b")
    for x in (3, 6, 9, 12):
        box(p, x, 1, x + 1, 14, "4b88b8")
        box(p, x, 1, x, 14, "9ce4ff")
    box(p, 1, 7, 14, 8, "253d54")
    write("block/fusion_toroidal_coil", p)
    pt = casing("2a3e52")
    frame(pt, 2, 2, 13, 13, "9ce4ff", "1d3c59")
    frame(pt, 5, 5, 10, 10, "58b2e3", "1a2c3d")
    box(pt, 7, 7, 8, 8, "d9f9ff")
    write("block/fusion_toroidal_coil_top", pt)

    # HTS REBCO High-Field 12 T Coil (SPARC gold-teal armored pancake windings)
    p = casing("2a454a")
    box(p, 2, 1, 13, 14, "14292e")
    for y in (2, 5, 8, 11, 14):
        box(p, 2, y, 13, y, "d9a638")
        box(p, 3, y - 1, 12, y - 1, "ffe680")
    box(p, 6, 1, 9, 14, "2bb5bd")
    box(p, 7, 1, 8, 14, "9efbff")
    write("block/hts_rebco_coil", p)
    pt = casing("243b40")
    frame(pt, 2, 2, 13, 13, "ffe680", "9e6d1c")
    frame(pt, 5, 5, 10, 10, "66f2f0", "1a5e63")
    box(pt, 7, 7, 8, 8, "fff7cc")
    write("block/hts_rebco_coil_top", pt)

    # Conventional Copper TF Coil (J-TEXT / NSTX-U / KTX water-cooled copper windings)
    p = casing("593528")
    box(p, 2, 1, 13, 14, "2e1812")
    for y in range(2, 14, 2):
        box(p, 2, y, 13, y, "cc6b3d")
        box(p, 3, y, 12, y, "ffab6b")
    box(p, 7, 1, 8, 14, "477894")
    write("block/copper_tf_coil", p)
    pt = casing("4f2d21")
    frame(pt, 2, 2, 13, 13, "ffab6b", "80391f")
    frame(pt, 5, 5, 10, 10, "cc6b3d", "592818")
    box(pt, 7, 7, 8, 8, "78c6e0")
    write("block/copper_tf_coil_top", pt)

    # Non-Planar Twisted Stellarator Coil (W7-X / LHD sculpted emerald-cyan diagonal helical cage)
    p = casing("234542")
    box(p, 1, 1, 14, 14, "102625")
    for i in range(1, 15):
        x1 = 1 + ((i * 2) % 12)
        x2 = 1 + (((i + 5) * 2) % 12)
        box(p, x1, i, min(14, x1 + 2), i, "38b59a")
        p[i][min(14, x1 + 1)] = rgba("a8ffeb")
        box(p, x2, i, min(14, x2 + 1), i, "52d4e8")
    write("block/twisted_stellarator_coil", p)
    pt = casing("1f3b38")
    for y in range(2, 14):
        for x in range(2, 14):
            if abs((x - 7.5) * 0.8 + (y - 7.5) * 0.6) < 2.2 or abs((x - 7.5) * 0.6 - (y - 7.5) * 0.8) < 2.2:
                pt[y][x] = rgba("4ad9b8")
    box(pt, 6, 6, 9, 9, "c4fff2")
    write("block/twisted_stellarator_coil_top", pt)

    # Central Solenoid Transformer Column (stacked vertical ohmic induction rings)
    p = casing("3c3f4d")
    box(p, 2, 1, 13, 14, "1c1f29")
    for y in range(2, 15, 3):
        box(p, 2, y, 13, y + 1, "6c7999")
        box(p, 3, y, 12, y, "b8c8f0")
    box(p, 6, 1, 9, 14, "d48c3b")
    box(p, 7, 1, 8, 14, "ffcf70")
    write("block/central_solenoid_block", p)
    pt = casing("343745")
    for r, col in [(6.2, "6c7999"), (4.6, "1c1f29"), (3.2, "d48c3b"), (1.8, "ffcf70")]:
        for y in range(16):
            for x in range(16):
                if (x - 7.5) ** 2 + (y - 7.5) ** 2 < r * r:
                    pt[y][x] = rgba(col)
    write("block/central_solenoid_block_top", pt)

    # Tungsten Monoblock Divertor (charcoal tungsten tiles + heated exhaust cooling channels)
    p = casing("383a40")
    box(p, 1, 1, 14, 14, "222429")
    for y in (2, 6, 10, 13):
        for x in (2, 6, 10):
            box(p, x, y, x + 2, min(14, y + 2), "525661")
            box(p, x, y, x + 2, y, "7b808f")
    box(p, 2, 13, 13, 14, "d9682b")
    box(p, 4, 13, 11, 13, "ffbf66")
    write("block/tungsten_divertor_block", p)
    pt = casing("2f3138")
    for x in (2, 6, 10):
        box(pt, x, 2, x + 2, 13, "565b66")
        box(pt, x + 1, 3, x + 1, 12, "878d9c")
    box(pt, 2, 7, 13, 8, "ff9a47")
    write("block/tungsten_divertor_block_top", pt)

    # Neutral Beam / RF Heating Injector (high-voltage accelerator port + magenta-cyan beam window)
    p = casing("3b4857")
    box(p, 2, 2, 13, 13, "162230")
    frame(p, 2, 2, 13, 13, "7aa3bf", "1f3347")
    box(p, 4, 4, 11, 11, "243c54")
    box(p, 5, 5, 10, 10, "7a42d6")
    box(p, 6, 6, 9, 9, "d48cff")
    box(p, 7, 7, 8, 8, "ffffff")
    write("block/nbi_heating_injector", p)
    pt = casing("34404f")
    box(pt, 3, 2, 12, 13, "203142")
    for y in (3, 7, 11):
        box(pt, 4, y, 11, y + 1, "b870ff")
    write("block/nbi_heating_injector_top", pt)

    # Liquid-Helium Cryo Plant Unit (4.2 K cryogenic refrigeration tower + frost coils)
    p = casing("4a6375")
    box(p, 2, 2, 13, 13, "1c3345")
    for x in (3, 7, 11):
        box(p, x, 3, x + 1, 12, "7cd9f5")
        box(p, x, 3, x, 12, "e3fcff")
    box(p, 2, 6, 13, 9, "315773")
    box(p, 4, 7, 11, 8, "b8f4ff")
    write("block/cryo_plant_unit", p)
    pt = casing("3e5669")
    for r, col in [(6.0, "7cd9f5"), (4.2, "1c3345"), (2.6, "d9fbff")]:
        for y in range(16):
            for x in range(16):
                if (x - 7.5) ** 2 + (y - 7.5) ** 2 < r * r:
                    pt[y][x] = rgba(col)
    write("block/cryo_plant_unit_top", pt)


def fusion_icf_wp28():
    # Laser ICF Master Controller (NIF/SG-III navy console + UV laser convergence icon + target indicator)
    p = casing("263042")
    box(p, 2, 2, 13, 10, "0c1320")
    frame(p, 2, 2, 13, 10, "6b52a8", "181d2e")
    for k in range(3, 13):
        p[k // 2 + 2][k] = rgba("a866ff")
        p[10 - k // 2][k] = rgba("a866ff")
    box(p, 6, 5, 9, 7, "ffcf54")
    box(p, 7, 6, 8, 6, "ffffff")
    box(p, 2, 12, 6, 13, "b375ff")
    box(p, 8, 12, 10, 13, "ffd45e")
    box(p, 12, 12, 13, 13, "4fe386")
    write("block/laser_icf_controller", p)

    # Target Chamber Sphere Armor Hull (NIF 10m borated-concrete & aluminum spherical plating)
    p = casing("59626e")
    frame(p, 1, 1, 14, 14, "8b97a6", "323a45")
    box(p, 3, 3, 12, 12, "4a525e")
    frame(p, 4, 4, 11, 11, "6f7b8a", "2a313b")
    for x in (2, 13):
        for y in (2, 13):
            p[y][x] = rgba("c2d0de")
    box(p, 7, 7, 8, 8, "7e8c9c")
    write("block/target_chamber_hull", p)

    # UV 351 nm High-Power Laser Beamline Port (precision frequency-tripled optical lens port)
    p = casing("34394d")
    box(p, 2, 2, 13, 13, "151826")
    for r, col in [(5.8, "6244a8"), (4.5, "1c1c30"), (3.5, "a86bff"), (2.2, "e3b8ff"), (1.1, "ffffff")]:
        for y in range(16):
            for x in range(16):
                if (x - 7.5) ** 2 + (y - 7.5) ** 2 < r * r:
                    p[y][x] = rgba(col)
    write("block/laser_beamline_port", p)
    pt = casing("2d3245")
    box(pt, 3, 2, 12, 13, "1b1f33")
    box(pt, 6, 2, 9, 13, "9459eb")
    box(pt, 7, 2, 8, 13, "e6ccff")
    write("block/laser_beamline_port_top", pt)

    # Gold Hohlraum Target Positioner Pedestal (precision robotic arm + shining gold hohlraum cavity)
    p = casing("3d424a")
    box(p, 2, 2, 13, 13, "181c24")
    box(p, 6, 8, 9, 14, "7d8a99")
    box(p, 7, 8, 8, 14, "c2d1e0")
    box(p, 5, 3, 10, 7, "cf9729")
    box(p, 6, 4, 9, 6, "ffe37a")
    box(p, 7, 5, 8, 5, "ffffff")
    write("block/hohlraum_target_pedestal", p)
    pt = casing("333840")
    for r, col in [(5.0, "cf9729"), (3.4, "ffe37a"), (1.8, "73ebff")]:
        for y in range(16):
            for x in range(16):
                if (x - 7.5) ** 2 + (y - 7.5) ** 2 < r * r:
                    pt[y][x] = rgba(col)
    write("block/hohlraum_target_pedestal_top", pt)

    # High-Voltage Pulsed Capacitor Bank (NIF/Z-Machine 400 MJ flashlamp/Marx storage array)
    p = casing("35434d")
    box(p, 1, 1, 14, 14, "152029")
    for x in (2, 6, 10):
        box(p, x, 2, x + 2, 13, "295b7a")
        box(p, x + 1, 3, x + 1, 12, "5cd6ff")
        box(p, x, 2, x + 2, 3, "e0a938")
    box(p, 1, 7, 14, 8, "d95b2b")
    box(p, 3, 7, 12, 7, "ffcf66")
    write("block/pulsed_capacitor_bank", p)
    pt = casing("2c3842")
    for x in (2, 6, 10):
        for y in (2, 9):
            box(pt, x, y, x + 2, y + 4, "3d7ea3")
            box(pt, x + 1, y + 1, x + 1, y + 3, "ffe080")
    write("block/pulsed_capacitor_bank_top", pt)


def fusion_zpinch_craft_wp29():
    # Z-Pinch Pulsed-Power Controller (Sandia Z electric cyan radial lightning icon + MA gauge)
    p = casing("23303d")
    box(p, 2, 2, 13, 10, "09131c")
    frame(p, 2, 2, 13, 10, "4999b8", "142430")
    for k in range(3, 13):
        p[6][k] = rgba("5ceeff")
    box(p, 7, 3, 8, 9, "ffe875")
    box(p, 7, 5, 8, 7, "ffffff")
    box(p, 2, 12, 6, 13, "5ceeff")
    box(p, 8, 12, 10, 13, "ffd45e")
    box(p, 12, 12, 13, 13, "ff6e5e")
    write("block/z_pinch_controller", p)

    # Radial Marx Transmission Line (water-insulated high-voltage copper busbars + cyan spark gap)
    p = casing("304457")
    box(p, 1, 1, 14, 14, "14293d")
    box(p, 1, 6, 14, 9, "b86b35")
    box(p, 1, 7, 14, 8, "ffba66")
    for x in (3, 7, 11):
        box(p, x, 2, x + 1, 5, "59d6ff")
        box(p, x, 10, x + 1, 13, "59d6ff")
    write("block/marx_transmission_line", p)
    pt = casing("283c4f")
    box(pt, 2, 2, 13, 13, "13273b")
    box(pt, 6, 1, 9, 14, "c9773c")
    box(pt, 7, 1, 8, 14, "ffd27d")
    box(pt, 1, 6, 14, 9, "c9773c")
    box(pt, 1, 7, 14, 8, "ffd27d")
    box(pt, 6, 6, 9, 9, "73f0ff")
    write("block/marx_transmission_line_top", pt)

    # Z-Pinch Tungsten Wire-Array / MagLIF Liner Column (vertical fine tungsten wires + pinch glow)
    p = casing("383b42")
    box(p, 2, 1, 13, 14, "13161c")
    for x in (4, 6, 8, 10, 12):
        box(p, x, 1, x, 14, "a8b5c4")
    box(p, 7, 2, 8, 13, "73f2ff")
    box(p, 2, 1, 13, 2, "cf8738")
    box(p, 2, 13, 13, 14, "cf8738")
    write("block/z_pinch_wire_array", p)
    pt = casing("30333a")
    for r, col in [(5.8, "cf8738"), (4.2, "14181f"), (2.8, "b3c2d1"), (1.4, "80f5ff")]:
        for y in range(16):
            for x in range(16):
                if (x - 7.5) ** 2 + (y - 7.5) ** 2 < r * r:
                    pt[y][x] = rgba(col)
    write("block/z_pinch_wire_array_top", pt)

    # CRAFT (夸父) Fusion Engineering Platform Controller (emerald-gold 3-pillar qualification console)
    p = casing("2c3e45")
    box(p, 2, 2, 13, 10, "0d1b21")
    frame(p, 2, 2, 13, 10, "49a89a", "152c33")
    box(p, 3, 4, 5, 8, "5cc4ff")
    box(p, 7, 4, 9, 8, "ff9e47")
    box(p, 11, 4, 12, 8, "5effa8")
    box(p, 2, 12, 5, 13, "5ceeff")
    box(p, 7, 12, 10, 13, "5effa8")
    box(p, 12, 12, 13, 13, "ffd45e")
    write("block/craft_platform_controller", p)

    # CRAFT Superconducting Magnet Quench Test Bay
    p = casing("2c4154")
    box(p, 2, 2, 13, 13, "122130")
    frame(p, 3, 3, 12, 12, "6cc6ff", "1f486b")
    for y in (5, 8, 11):
        box(p, 4, y, 11, y, "a8ecff")
    box(p, 7, 2, 8, 13, "ffe070")
    write("block/magnet_quench_bay", p)
    pt = casing("25384a")
    for r, col in [(6.0, "58b2e3"), (4.3, "122130"), (2.6, "ffe070")]:
        for y in range(16):
            for x in range(16):
                if (x - 7.5) ** 2 + (y - 7.5) ** 2 < r * r:
                    pt[y][x] = rgba(col)
    write("block/magnet_quench_bay_top", pt)

    # CRAFT Divertor High-Heat-Flux Electron-Beam Test Stand (10-20 MW/m^2 tungsten thermal bay)
    p = casing("453733")
    box(p, 2, 2, 13, 13, "1f1715")
    box(p, 3, 10, 12, 13, "525661")
    box(p, 4, 10, 11, 11, "ff7c2b")
    box(p, 6, 3, 9, 9, "ffbf59")
    box(p, 7, 3, 8, 9, "fff8cc")
    write("block/divertor_heat_testbed", p)
    pt = casing("3b2f2c")
    box(pt, 3, 3, 12, 12, "4a4e59")
    box(pt, 5, 5, 10, 10, "ff8030")
    box(pt, 7, 7, 8, 8, "fff5b8")
    write("block/divertor_heat_testbed_top", pt)

    # CRAFT Tritium Breeding Blanket Qualification Rig (lithium-beryllium test module)
    p = casing("2b473e")
    box(p, 2, 2, 13, 13, "11241e")
    for x in (3, 7, 11):
        box(p, x, 3, x + 1, 12, "38b885")
        box(p, x, 3, x, 12, "99ffcf")
    box(p, 2, 7, 13, 8, "d9a838")
    write("block/blanket_breeding_rig", p)
    pt = casing("243d35")
    frame(pt, 2, 2, 13, 13, "7affc6", "1b5944")
    box(pt, 5, 5, 10, 10, "ffd45e")
    box(pt, 7, 7, 8, 8, "ffffff")
    write("block/blanket_breeding_rig_top", pt)


def detector_wp32():
    # 10 Block textures for 3x5x3 Crystal Growth Furnace & Cleanroom Benches
    p = casing("384354")
    box(p, 2, 2, 13, 13, "232b38")
    frame(p, 2, 2, 13, 13, "56657c", "161c26")
    for y in (4, 8, 11):
        box(p, 3, y, 12, y, "d96c2c")
        box(p, 4, y, 11, y, "ffab52")
    write("block/crystal_furnace_casing", p)

    p = casing("384354")
    box(p, 2, 2, 13, 7, "0f1826")
    frame(p, 2, 2, 13, 7, "68d8f0", "1a2a3f")
    box(p, 4, 4, 11, 5, "ff9e42")
    box(p, 6, 4, 9, 5, "fff0a8")
    box(p, 3, 9, 7, 13, "1f2b3a")
    box(p, 9, 9, 12, 13, "1f2b3a")
    box(p, 4, 10, 6, 12, "4ee1f5")
    box(p, 10, 10, 11, 12, "ff8040")
    write("block/crystal_furnace_controller", p)

    p = casing("3d4a5c")
    box(p, 3, 2, 12, 13, "222c3c")
    box(p, 6, 1, 9, 14, "9fb4c7")
    box(p, 7, 1, 8, 14, "e2f1ff")
    box(p, 4, 5, 11, 8, "c78f3c")
    box(p, 5, 6, 10, 7, "ffe185")
    write("block/crystal_puller_head", p)

    p = casing("3d4a5c")
    box(p, 3, 3, 12, 12, "202a38")
    box(p, 5, 5, 10, 10, "d49a42")
    box(p, 6, 6, 9, 9, "7be3ff")
    box(p, 7, 7, 8, 8, "ffffff")
    write("block/crystal_puller_head_top", p)

    p = casing("2c4756")
    box(p, 2, 3, 13, 12, "142633")
    box(p, 4, 4, 11, 11, "23759e")
    box(p, 5, 5, 10, 10, "53c8f0")
    box(p, 6, 6, 8, 8, "b8f6ff")
    box(p, 11, 3, 13, 11, "8fa7b8")
    write("block/polymerization_bench", p)

    p = casing("2c4756")
    box(p, 3, 3, 12, 12, "183242")
    box(p, 5, 5, 10, 10, "47c2eb")
    box(p, 6, 6, 9, 9, "c4f8ff")
    write("block/polymerization_bench_top", p)

    p = casing("485364")
    box(p, 2, 3, 13, 12, "212a36")
    box(p, 3, 8, 12, 11, "b7c7d6")
    box(p, 4, 9, 11, 10, "eef8ff")
    box(p, 6, 4, 9, 7, "79c8ff")
    box(p, 7, 5, 8, 6, "e4fbff")
    write("block/optical_polishing_bench", p)

    p = casing("485364")
    box(p, 3, 3, 12, 12, "2b3644")
    box(p, 4, 4, 11, 11, "cfdce6")
    box(p, 6, 6, 9, 9, "6fd6ff")
    box(p, 7, 7, 8, 8, "ffffff")
    write("block/optical_polishing_bench_top", p)

    p = casing("465e6b")
    box(p, 2, 2, 13, 9, "9bdcf0")
    box(p, 3, 3, 12, 8, "325e73")
    box(p, 4, 4, 6, 7, "d6f3ff")
    box(p, 10, 4, 11, 7, "f5c963")
    box(p, 4, 10, 6, 13, "1f2b38")
    box(p, 9, 10, 11, 13, "1f2b38")
    box(p, 5, 11, 5, 12, "e6d567")
    box(p, 10, 11, 10, 12, "e6d567")
    write("block/glovebox_assembly_bench", p)

    p = casing("465e6b")
    box(p, 2, 2, 13, 13, "294654")
    box(p, 4, 4, 11, 11, "86d9f0")
    box(p, 5, 5, 10, 10, "467e96")
    write("block/glovebox_assembly_bench_top", p)

    # 17 Item textures
    def flask(name, liquid, hi):
        p = canvas()
        box(p, 6, 1, 9, 5, "1c2b3a")
        box(p, 7, 2, 8, 5, "d2eef7")
        box(p, 4, 6, 11, 14, "1c2b3a")
        box(p, 5, 7, 10, 13, "c4e7f2")
        box(p, 5, 9, 10, 13, liquid)
        box(p, 6, 9, 7, 11, hi)
        write("item/" + name, p)

    flask("purified_styrene", "53b2e0", "b8f1ff")
    flask("optical_silicone_grease", "8ee0d8", "ebffff")
    flask("lsc_vial", "4ff0d5", "d9fff8")

    def powder(name, dark, mid, hi):
        p = canvas()
        stamp(p, 3, 5, [
            "....##....",
            "..######..",
            ".########.",
            "##########",
            "##########",
            ".########.",
            "..######..",
        ], dark)
        stamp(p, 4, 6, [
            "..####..",
            ".######.",
            "########",
            ".######.",
        ], mid)
        stamp(p, 6, 6, ["##", "#."], hi)
        write("item/" + name, p)

    powder("organic_fluor_powder", "2b7a91", "55d8f5", "d4fbff")
    powder("purified_halide_salt", "7d93a8", "d6e6f5", "ffffff")
    powder("rare_earth_oxide", "5b4c7a", "a98ef0", "e8dcff")
    powder("thallium_dopant", "3c6e3b", "7be069", "d7ffc9")
    powder("cerium_dopant", "8c5d1d", "f2b749", "fff1b8")
    powder("barium_sulfate_coating", "98a7b5", "e6f0f7", "ffffff")

    # Inert gas cylinder (Ar/N2)
    p = canvas()
    box(p, 6, 1, 9, 3, "d9a441")
    box(p, 4, 4, 11, 14, "162636")
    box(p, 5, 5, 10, 13, "2f8f7b")
    box(p, 6, 5, 7, 13, "6ce0c5")
    box(p, 5, 8, 10, 9, "e6f7f5")
    write("item/inert_gas_cylinder", p)

    # Hermetic Al/Be window seal
    p = canvas()
    box(p, 3, 3, 12, 12, "253240")
    box(p, 4, 4, 11, 11, "b8cad9")
    box(p, 5, 5, 10, 10, "e8f5ff")
    box(p, 6, 6, 9, 9, "7cc8e8")
    box(p, 6, 6, 7, 7, "ffffff")
    write("item/hermetic_window_seal", p)

    # Vacuum Photomultiplier Tube (PMT)
    p = canvas()
    box(p, 4, 1, 11, 4, "192533")
    box(p, 5, 2, 10, 3, "e6b44c")
    box(p, 4, 4, 11, 11, "23354a")
    box(p, 5, 5, 10, 10, "7dc2e8")
    box(p, 6, 5, 7, 9, "d9f5ff")
    box(p, 6, 7, 9, 7, "d98b32")
    box(p, 6, 9, 9, 9, "d98b32")
    box(p, 5, 11, 10, 13, "455466")
    for x in (6, 8, 9):
        box(p, x, 14, x, 15, "f2c65a")
    write("item/pmt_tube", p)

    # Silicon Photomultiplier Array (SiPM)
    p = canvas()
    box(p, 2, 2, 13, 13, "163826")
    box(p, 3, 3, 12, 12, "236342")
    for x in (4, 7, 10):
        for y in (4, 7, 10):
            box(p, x, y, x + 1, y + 1, "2b3554")
            p[y][x] = rgba("6ecbff")
    for x in (4, 7, 10):
        p[13][x] = rgba("f2c65a")
    write("item/sipm_sensor", p)

    # Light-tight shielded housing
    p = canvas()
    box(p, 3, 2, 12, 13, "0f141c")
    box(p, 4, 3, 11, 12, "26303d")
    box(p, 5, 4, 10, 11, "141b24")
    box(p, 4, 3, 11, 3, "56697d")
    box(p, 6, 12, 9, 14, "7d93a8")
    write("item/light_tight_housing", p)

    # Scintillator crystal ingot/billet
    p = canvas()
    box(p, 4, 2, 11, 13, "1d3554")
    box(p, 5, 3, 10, 12, "5cb5ff")
    box(p, 6, 3, 7, 11, "c4efff")
    box(p, 8, 4, 9, 10, "3b82d6")
    p[4][6] = rgba("ffffff")
    p[5][6] = rgba("ffffff")
    write("item/scintillator_ingot", p)

    # Assembled scintillation detector probe
    p = canvas()
    box(p, 4, 1, 11, 6, "1a2533")
    box(p, 5, 2, 10, 5, "63c9ff")
    box(p, 6, 2, 7, 5, "d4f6ff")
    box(p, 4, 6, 11, 12, "2b3847")
    box(p, 5, 7, 10, 11, "43566b")
    box(p, 6, 8, 9, 10, "ffbe4f")
    box(p, 6, 12, 9, 14, "93a8ba")
    box(p, 7, 14, 8, 15, "4ae3a8")
    write("item/detector_probe", p)

    # MCA spectrum & calibration data card
    p = canvas()
    box(p, 2, 3, 13, 13, "132233")
    box(p, 3, 4, 12, 12, "1f3a52")
    box(p, 4, 5, 11, 9, "0b1724")
    for x, h in ((5, 1), (6, 2), (7, 4), (8, 1), (9, 3), (10, 3)):
        box(p, x, 9 - h, x, 9, "59f2c8" if x != 7 else "ffd159")
    box(p, 4, 11, 11, 11, "86c5e8")
    write("item/spectrum_data_card", p)

    # WP-33 MCA Lead Castle & Handheld Gamma Spectrometer
    p = casing("2a313d")
    box(p, 2, 2, 13, 13, "1d232d")
    frame(p, 2, 2, 13, 13, "566375", "11151c")
    box(p, 4, 4, 11, 11, "2e3745")
    box(p, 5, 5, 10, 10, "7a4b32")
    box(p, 6, 6, 9, 9, "c47f45")
    write("block/mca_lead_castle", p)

    p = casing("2a313d")
    box(p, 3, 3, 12, 12, "1b2029")
    box(p, 5, 5, 10, 10, "4d596b")
    box(p, 6, 6, 9, 9, "b8733b")
    write("block/mca_lead_castle_top", p)

    p = casing("2a313d")
    box(p, 2, 2, 13, 8, "081421")
    frame(p, 2, 2, 13, 8, "5ae3f5", "15273b")
    for x, h in ((3, 1), (4, 2), (5, 2), (6, 5), (7, 2), (8, 1), (9, 4), (10, 4), (11, 1)):
        box(p, x, 8 - h, x, 7, "61f5c6" if x not in (6, 9, 10) else "ffd15c")
    box(p, 3, 10, 6, 13, "1a2a38")
    box(p, 8, 10, 12, 13, "1a2a38")
    box(p, 4, 11, 5, 12, "62f2c8")
    box(p, 9, 11, 11, 12, "ff8052")
    write("block/mca_spectrometer_controller", p)

    p = canvas()
    box(p, 4, 1, 11, 14, "162230")
    box(p, 5, 2, 10, 13, "38495c")
    box(p, 5, 2, 10, 4, "d9a13b")
    box(p, 6, 5, 9, 9, "0a1826")
    p[8][6] = rgba("5ef0c6")
    p[7][7] = rgba("ffd257")
    p[8][7] = rgba("ffd257")
    p[6][8] = rgba("5ef0c6")
    p[7][8] = rgba("5ef0c6")
    p[8][8] = rgba("5ef0c6")
    p[8][9] = rgba("5ef0c6")
    box(p, 6, 11, 7, 12, "5be0ff")
    box(p, 9, 11, 9, 12, "ff7a52")
    write("item/handheld_gamma_spectrometer", p)

    # WP-35 Gas-Filled Detector Benches (4 block PNGs) & 11 Items
    p = casing("3b4959")
    box(p, 2, 2, 13, 8, "121f2d")
    box(p, 3, 4, 12, 6, "5ec8e8")
    box(p, 4, 5, 11, 5, "ffcf6b")
    box(p, 3, 10, 7, 13, "2a6b60")
    box(p, 9, 10, 12, 13, "b85c30")
    write("block/gas_tube_fabricator", p)

    p = casing("3b4959")
    box(p, 3, 3, 12, 12, "192736")
    box(p, 4, 6, 11, 9, "7fb6d4")
    box(p, 5, 7, 10, 8, "ffe699")
    write("block/gas_tube_fabricator_top", p)

    p = casing("2c3c4c")
    box(p, 2, 2, 13, 8, "081520")
    frame(p, 2, 2, 13, 8, "52d6b0", "172c3d")
    for x, y in ((3, 7), (4, 6), (5, 6), (6, 5), (7, 4), (8, 3), (9, 3), (10, 3), (11, 2)):
        p[y][x] = rgba("62f5b8" if x < 11 else "ff6b6b")
    box(p, 3, 10, 6, 13, "ffd059")
    box(p, 8, 10, 12, 13, "4fa3c7")
    write("block/gas_detector_test_bench", p)

    p = casing("2c3c4c")
    box(p, 2, 2, 13, 13, "182838")
    box(p, 4, 6, 11, 9, "4a6075")
    box(p, 5, 7, 10, 8, "6ee7fc")
    write("block/gas_detector_test_bench_top", p)

    # 11 gas detector items
    p = canvas()
    box(p, 4, 2, 11, 13, "14181f")
    box(p, 5, 3, 10, 12, "333c47")
    box(p, 6, 3, 7, 12, "5a6778")
    box(p, 5, 5, 10, 6, "8ecae6")
    write("item/graphite_cathode_shell", p)

    p = canvas()
    box(p, 4, 2, 11, 13, "293440")
    box(p, 5, 3, 10, 12, "9eb2c4")
    box(p, 6, 3, 7, 12, "eef8ff")
    box(p, 9, 3, 10, 12, "627687")
    write("item/polished_metal_cylinder", p)

    p = canvas()
    box(p, 3, 2, 12, 4, "5c6875")
    box(p, 3, 11, 12, 13, "5c6875")
    for y in range(5, 11):
        box(p, 5, y, 10, y, "d9a84e" if y % 2 == 0 else "fff0a8")
    write("item/tungsten_anode_wire", p)

    p = canvas()
    box(p, 5, 1, 10, 14, "24303d")
    box(p, 6, 2, 9, 13, "f2f7fa")
    box(p, 5, 5, 10, 6, "c98240")
    box(p, 5, 9, 10, 10, "c98240")
    box(p, 7, 1, 8, 14, "ffd466")
    write("item/ceramic_feedthrough", p)

    p = canvas()
    box(p, 2, 2, 13, 13, "24303d")
    box(p, 3, 3, 12, 12, "e6b34c")
    box(p, 5, 5, 10, 10, "eef6fa")
    box(p, 7, 7, 8, 8, "56d4f0")
    write("item/guard_ring_assembly", p)

    p = canvas()
    box(p, 3, 3, 12, 12, "4a5b6b")
    box(p, 4, 4, 11, 11, "b7e8f5")
    box(p, 5, 5, 9, 9, "e8fbff")
    box(p, 5, 5, 6, 6, "ffffff")
    write("item/mica_entrance_window", p)

    for cname, body, hi, stripe in [
        ("p10_gas_cylinder", "2f8a5e", "74e8af", "ffd166"),
        ("halogen_quench_gas", "8a6a24", "f0c859", "72efdd"),
        ("organic_quench_gas", "7a3f5c", "e082b0", "f7d794"),
    ]:
        p = canvas()
        box(p, 6, 1, 9, 3, "d9a441")
        box(p, 4, 4, 11, 14, "162433")
        box(p, 5, 5, 10, 13, body)
        box(p, 6, 5, 7, 13, hi)
        box(p, 5, 8, 10, 9, stripe)
        write("item/" + cname, p)

    p = canvas()
    box(p, 3, 11, 6, 14, "d9a441")
    box(p, 10, 2, 13, 5, "d9a441")
    for i in range(4, 12):
        box(p, i, 15 - i, i + 1, 16 - i, "1d2633")
        p[15 - i][i] = rgba("5cc8e8")
    write("item/coaxial_signal_cable", p)

    p = canvas()
    box(p, 2, 5, 13, 10, "182533")
    box(p, 3, 6, 12, 9, "8ca4b8")
    box(p, 4, 6, 11, 6, "e3f5ff")
    box(p, 4, 7, 11, 8, "243a4d")
    box(p, 4, 7, 11, 7, "6ef0c4")
    box(p, 1, 7, 2, 8, "f2c249")
    box(p, 13, 7, 14, 8, "f2c249")
    write("item/gas_detector_assembly", p)

    # WP-36 77 K LN2 HPGe Cryostat (5 block PNGs + 2 item PNGs)
    p = casing("2a313d")
    box(p, 2, 2, 13, 8, "08111f")
    frame(p, 2, 2, 13, 8, "c084fc", "1d1936")
    box(p, 6, 3, 6, 7, "c084fc")
    box(p, 8, 3, 8, 7, "ff7597")
    box(p, 11, 4, 11, 7, "72efdd")
    box(p, 3, 10, 6, 13, "66d9ff")
    box(p, 8, 10, 12, 13, "c084fc")
    write("block/hpge_cryostat_controller", p)

    p = casing("9eb4c7")
    box(p, 2, 2, 13, 13, "5c7387")
    box(p, 4, 3, 11, 12, "b7d2e6")
    box(p, 5, 3, 7, 12, "edf9ff")
    box(p, 4, 7, 11, 8, "4ec5f0")
    write("block/ln2_dewar_tank", p)

    p = casing("9eb4c7")
    box(p, 3, 3, 12, 12, "4a6073")
    box(p, 5, 5, 10, 10, "7dd8f5")
    box(p, 6, 6, 9, 9, "e6fbff")
    write("block/ln2_dewar_tank_top", p)

    p = casing("384354")
    box(p, 3, 2, 12, 13, "1d2636")
    box(p, 5, 2, 10, 8, "c084fc")
    box(p, 6, 3, 7, 7, "f3dbff")
    box(p, 6, 8, 9, 13, "cf8042")
    write("block/hpge_detector_head", p)

    p = casing("384354")
    box(p, 3, 3, 12, 12, "263040")
    box(p, 5, 5, 10, 10, "c084fc")
    box(p, 6, 6, 9, 9, "f5e3ff")
    write("block/hpge_detector_head_top", p)

    p = canvas()
    box(p, 6, 1, 9, 3, "8ecae6")
    box(p, 4, 4, 11, 14, "162638")
    box(p, 5, 5, 10, 13, "49b6eb")
    box(p, 6, 5, 7, 13, "d4f6ff")
    box(p, 5, 8, 10, 9, "ffffff")
    write("item/liquid_nitrogen_canister", p)

    p = canvas()
    box(p, 4, 2, 11, 13, "2a1b42")
    box(p, 5, 3, 10, 12, "8e52d9")
    box(p, 6, 3, 7, 11, "e5c4ff")
    box(p, 6, 5, 9, 9, "c084fc")
    p[4][6] = rgba("ffffff")
    write("item/hpge_crystal_core", p)

    # WP-39 Semiconductor Detector Tech Branch (6 block PNGs + 11 item PNGs)
    p = casing("2d3848")
    box(p, 2, 2, 13, 8, "120b24")
    frame(p, 2, 2, 13, 8, "e879f9", "2a1b42")
    box(p, 5, 3, 10, 7, "c026d3")
    box(p, 6, 4, 9, 6, "fae8ff")
    box(p, 3, 10, 6, 13, "66d9ff")
    box(p, 9, 10, 12, 13, "e879f9")
    write("block/cvd_reactor_controller", p)

    p = speckle("424f60", 6, 91)
    frame(p, 0, 0, 15, 15, "7c91a6", "1b2430")
    box(p, 2, 6, 13, 9, "2b3747")
    box(p, 3, 7, 12, 8, "b470db")
    write("block/cvd_chamber_casing", p)

    p = casing("3c4f63")
    box(p, 2, 2, 13, 9, "102130")
    box(p, 3, 3, 12, 8, "38bdf8")
    box(p, 5, 4, 10, 7, "facc15")
    box(p, 3, 11, 12, 13, "dce8f0")
    write("block/semiconductor_fab_bench", p)
    p = casing("3c4f63")
    box(p, 3, 3, 12, 12, "16293d")
    box(p, 5, 5, 10, 10, "e6b34c")
    box(p, 6, 6, 9, 9, "38bdf8")
    write("block/semiconductor_fab_bench_top", p)

    p = casing("2a384a")
    box(p, 2, 2, 13, 9, "07111c")
    frame(p, 2, 2, 13, 9, "56d4f0", "132232")
    for x, y in [(3, 7), (5, 7), (7, 6), (9, 5), (11, 3)]:
        box(p, x, y, x + 1, y, "facc15")
    box(p, 3, 11, 6, 13, "52e5a0")
    box(p, 8, 11, 12, 13, "e879f9")
    write("block/semiconductor_test_bench", p)
    p = casing("2a384a")
    box(p, 4, 4, 11, 11, "dce6ee")
    box(p, 5, 5, 10, 10, "e6b34c")
    box(p, 6, 6, 9, 9, "facc15")
    write("block/semiconductor_test_bench_top", p)

    # 11 semiconductor items
    for wname, rim, core, hi in [
        ("n_type_silicon_wafer", "4a5b6e", "738aa1", "c7ddf0"),
        ("high_resistivity_silicon_wafer", "1d4c73", "38bdf8", "bae6fd"),
        ("sc_cvd_diamond_wafer", "7e22ce", "e879f9", "fdf4ff"),
        ("poly_cvd_diamond_wafer", "5b4b6e", "9482a8", "d5c8e3"),
    ]:
        p = canvas()
        for y in range(2, 14):
            for x in range(2, 14):
                d2 = (x - 7.5) ** 2 + (y - 7.5) ** 2
                if d2 <= 28:
                    p[y][x] = rgba(rim if d2 > 20 else core)
        box(p, 5, 4, 8, 6, hi)
        if wname.startswith("poly"):
            box(p, 6, 6, 9, 10, "4a3d59")
        write("item/" + wname, p)

    p = canvas()
    box(p, 3, 4, 12, 11, "8a6214")
    box(p, 4, 5, 11, 10, "facc15")
    box(p, 5, 5, 9, 7, "fef08a")
    write("item/gold_evaporation_target", p)

    p = canvas()
    box(p, 3, 3, 12, 12, "3b6480")
    box(p, 4, 4, 11, 11, "9ee8ff")
    box(p, 5, 5, 8, 7, "ffffff")
    write("item/sio2_passivation_film", p)

    p = canvas()
    box(p, 3, 2, 12, 13, "24303d")
    box(p, 4, 3, 7, 12, "f43f5e")
    box(p, 8, 3, 11, 12, "38bdf8")
    box(p, 5, 5, 6, 10, "fda4af")
    box(p, 9, 5, 10, 10, "bae6fd")
    write("item/dopant_implant_kit", p)

    p = canvas()
    box(p, 6, 1, 9, 3, "d9a441")
    box(p, 4, 4, 11, 14, "241638")
    box(p, 5, 5, 10, 13, "a855f7")
    box(p, 6, 5, 7, 13, "f0abfc")
    box(p, 5, 8, 10, 9, "67e8f9")
    write("item/methane_hydrogen_gas", p)

    p = canvas()
    box(p, 4, 4, 11, 11, "0284c7")
    box(p, 5, 5, 10, 10, "67e8f9")
    box(p, 6, 6, 9, 9, "f0fdfa")
    p[5][5] = rgba("ffffff")
    write("item/diamond_seed_substrate", p)

    p = canvas()
    box(p, 2, 4, 13, 11, "162638")
    box(p, 3, 5, 12, 10, "2d4a3e")
    box(p, 5, 6, 10, 9, "181c24")
    box(p, 6, 7, 9, 8, "facc15")
    for x in (4, 7, 10):
        box(p, x, 11, x, 13, "d9a441")
    write("item/charge_sensitive_preamp", p)

    p = canvas()
    box(p, 3, 2, 12, 11, "24303d")
    box(p, 4, 3, 11, 10, "dce6ee")
    box(p, 5, 4, 10, 9, "e6b34c")
    box(p, 6, 5, 9, 8, "facc15")
    box(p, 4, 11, 5, 14, "d9a441")
    box(p, 7, 11, 8, 14, "56d4f0")
    box(p, 10, 11, 11, 14, "d9a441")
    write("item/semiconductor_detector_assembly", p)

    # WP-42 Neutron Detectors & Modular NIM Electronics (4 block PNGs + 10 item PNGs)
    p = casing("233b38")
    box(p, 2, 2, 13, 9, "071414")
    frame(p, 2, 2, 13, 9, "34d399", "112926")
    box(p, 4, 6, 5, 8, "facc15")
    box(p, 7, 4, 8, 8, "34d399")
    box(p, 10, 5, 11, 8, "2dd4bf")
    box(p, 3, 11, 12, 13, "dce8f0")
    write("block/neutron_detector_bench", p)
    p = casing("233b38")
    box(p, 3, 3, 12, 12, "d9eef5")
    box(p, 5, 5, 10, 10, "34d399")
    box(p, 6, 6, 9, 9, "ffffff")
    write("block/neutron_detector_bench_top", p)

    p = casing("243040")
    box(p, 1, 2, 14, 13, "101824")
    for x, c in [(2, "38bdf8"), (6, "facc15"), (10, "34d399")]:
        box(p, x, 3, x + 2, 12, "334457")
        box(p, x + 1, 4, x + 1, 5, c)
        box(p, x + 1, 8, x + 1, 10, "d9e6f0")
    write("block/nim_electronics_crate", p)
    p = casing("243040")
    box(p, 2, 3, 13, 12, "182534")
    box(p, 4, 6, 6, 9, "38bdf8")
    box(p, 9, 6, 11, 9, "34d399")
    write("block/nim_electronics_crate_top", p)

    for nname, body, glow in [
        ("he3_neutron_tube", "3b8a6e", "6ee7b7"),
        ("bf3_neutron_tube", "3f6b8a", "7dd3fc"),
        ("fission_chamber_probe", "786a2e", "fde047"),
        ("clyc_psd_probe", "1f7a7a", "5eead4"),
    ]:
        p = canvas()
        box(p, 2, 5, 13, 10, "14202b")
        box(p, 3, 6, 12, 9, body)
        box(p, 4, 6, 11, 7, glow)
        box(p, 1, 7, 2, 8, "e6b34c")
        box(p, 13, 7, 14, 8, "e6b34c")
        write("item/" + nname, p)

    p = canvas()
    box(p, 3, 3, 12, 12, "8a6214")
    box(p, 4, 4, 11, 11, "fbbf24")
    box(p, 5, 5, 9, 7, "fef08a")
    write("item/gold_activation_foil", p)

    p = canvas()
    for y in range(2, 14):
        for x in range(2, 14):
            d2 = (x - 7.5) ** 2 + (y - 7.5) ** 2
            if d2 <= 30:
                p[y][x] = rgba("a8c4d4" if d2 > 22 else "eef8ff")
    box(p, 6, 6, 9, 9, "34d399")
    write("item/bonner_sphere_pe", p)

    for mname, led, stripe in [
        ("nim_hv_module", "38bdf8", "ff6b6b"),
        ("nim_shaping_amp_module", "facc15", "38bdf8"),
        ("nim_coincidence_module", "34d399", "e879f9"),
    ]:
        p = canvas()
        box(p, 4, 1, 11, 14, "162230")
        box(p, 5, 2, 10, 13, "566b80")
        box(p, 6, 3, 9, 5, led)
        box(p, 6, 7, 9, 8, stripe)
        box(p, 6, 10, 9, 12, "dce8f0")
        write("item/" + mname, p)

    p = canvas()
    box(p, 2, 11, 5, 14, "34d399")
    box(p, 10, 2, 13, 5, "38bdf8")
    for i in range(4, 12):
        box(p, i, 15 - i, i + 1, 16 - i, "162230")
        p[15 - i][i] = rgba("facc15")
    write("item/ic_signal_cable", p)

    # WP-43 Safety-Grade Nuclear I&C Cabinets, ARM Beacon & Main Control Room SCADA (8 PNGs -> 261 total)
    # 1. RPS 2-out-of-3 Safety Voting Cabinet (3 channel columns + crimson SCRAM interlock bar)
    p = casing("2a3444")
    box(p, 2, 2, 13, 13, "101926")
    for x, col in [(3, "34d399"), (7, "34d399"), (11, "facc15")]:
        box(p, x, 3, x + 1, 9, "1d2d40")
        box(p, x, 4, x + 1, 5, col)
    box(p, 3, 11, 12, 12, "ff4757")
    write("block/rps_voting_cabinet", p)
    pt = casing("242e3d")
    box(pt, 2, 5, 5, 10, "34d399")
    box(pt, 6, 5, 9, 10, "34d399")
    box(pt, 10, 5, 13, 10, "ff4757")
    write("block/rps_voting_cabinet_top", pt)

    # 2. Auto-CRDM PID & Ex-Core NIS Controller (10-decade logarithmic bar + servo stepping gauge)
    p = casing("283b4c")
    box(p, 2, 2, 13, 13, "0b1724")
    box(p, 3, 4, 6, 6, "38bdf8")
    box(p, 7, 4, 9, 6, "facc15")
    box(p, 10, 4, 12, 6, "34d399")
    for i in range(4):
        box(p, 3 + i * 2, 11 - i, 4 + i * 2, 12, "5eead4")
    write("block/auto_crdm_controller", p)
    pt = casing("233445")
    box(pt, 3, 3, 12, 12, "102233")
    box(pt, 4, 6, 11, 9, "38bdf8")
    box(pt, 7, 4, 8, 11, "facc15")
    write("block/auto_crdm_controller_top", pt)

    # 3. Area Radiation Monitor (ARM) Beacon (yellow-black radiation hazard housing + strobe mount)
    p = casing("3f3e32")
    box(p, 2, 2, 13, 13, "1a1b1e")
    box(p, 3, 3, 12, 6, "facc15")
    box(p, 6, 4, 9, 5, "1a1b1e")
    box(p, 3, 8, 12, 12, "0f1e2b")
    box(p, 4, 9, 11, 11, "34d399")
    write("block/area_radiation_monitor", p)
    pt = casing("38372c")
    box(pt, 4, 4, 11, 11, "facc15")
    box(pt, 6, 6, 9, 9, "ff4757")
    write("block/area_radiation_monitor_top", pt)

    # 4. Main Control Room SCADA Console (multi-tile mimic display + red emergency SCRAM mushroom)
    p = casing("253445")
    box(p, 1, 2, 14, 10, "08121d")
    box(p, 2, 3, 7, 6, "38bdf8")
    box(p, 8, 3, 13, 6, "34d399")
    box(p, 2, 7, 7, 9, "facc15")
    box(p, 8, 7, 13, 9, "a78bfa")
    box(p, 2, 12, 8, 13, "475569")
    box(p, 10, 11, 13, 14, "ff3b30")
    write("block/control_room_console", p)
    pt = casing("1f2d3d")
    box(pt, 2, 2, 13, 9, "0c1b2a")
    box(pt, 3, 3, 12, 5, "38bdf8")
    box(pt, 3, 6, 9, 8, "34d399")
    box(pt, 10, 11, 13, 13, "ff3b30")
    write("block/control_room_console_top", pt)

    # WP-47 Upstream Semiconductor Purification, Optoelectronics & Metrology (11 PNGs -> 272 total)
    p = casing("383e4a")
    box(p, 2, 4, 13, 11, "131b26")
    box(p, 3, 6, 12, 9, "7c8da1")
    box(p, 6, 4, 9, 11, "ff7b29")
    box(p, 7, 5, 8, 10, "ffe082")
    write("block/zone_refining_furnace", p)
    pt = casing("2f3540")
    box(pt, 2, 6, 13, 9, "94a3b8")
    box(pt, 6, 4, 9, 11, "ff7b29")
    write("block/zone_refining_furnace_top", pt)

    p = casing("2d3b4d")
    box(p, 2, 2, 13, 13, "0f1a26")
    box(p, 3, 3, 7, 12, "38bdf8")
    box(p, 9, 3, 12, 12, "a855f7")
    box(p, 4, 5, 6, 10, "e0f7ff")
    write("block/optoelectronics_fab_bench", p)
    pt = casing("263342")
    box(pt, 3, 3, 12, 12, "142334")
    box(pt, 4, 5, 11, 10, "60a5fa")
    write("block/optoelectronics_fab_bench_top", pt)

    p = casing("2a3d45")
    box(p, 2, 2, 13, 10, "09171f")
    for i in range(6):
        box(p, 3 + i, 9 - i, 3 + i, 9, "facc15")
    box(p, 9, 4, 12, 9, "34d399")
    box(p, 2, 12, 13, 13, "475569")
    write("block/metrology_characterization_bench", p)
    pt = casing("23343b")
    box(pt, 3, 3, 12, 12, "0e202b")
    for x in (4, 6, 9, 11):
        box(pt, x, 6, x, 9, "facc15")
    write("block/metrology_characterization_bench_top", pt)

    for iname, outer, inner, shine in [
        ("raw_ge_6n_ingot", "3f454d", "6b7280", "9ca3af"),
        ("hpge_12n_ingot", "312e81", "818cf8", "e0e7ff"),
        ("polysilicon_rod", "1e293b", "64748b", "cbd5e1"),
        ("dynode_chain_assembly", "78350f", "d97706", "fde68a"),
        ("spad_microcell_wafer", "1e1b4b", "6366f1", "38bdf8"),
    ]:
        p = canvas()
        box(p, 2, 4, 13, 11, outer)
        box(p, 3, 5, 12, 10, inner)
        box(p, 4, 6, 10, 7, shine)
        write("item/" + iname, p)

    # WP-48 Modern Spectrometers, Wearable TLD/OSL Dosimeters & 2D MWPC/GEM Profiler (13 PNGs -> 285 total)
    p = casing("2f334a")
    box(p, 2, 2, 13, 10, "0a1020")
    box(p, 4, 4, 5, 9, "a855f7")
    box(p, 7, 3, 8, 9, "60a5fa")
    box(p, 10, 5, 11, 9, "22d3ee")
    box(p, 2, 12, 13, 13, "475569")
    write("block/modern_spectrometer_bench", p)
    pt = casing("272b40")
    box(pt, 3, 3, 12, 12, "10182e")
    box(pt, 5, 5, 10, 10, "a855f7")
    write("block/modern_spectrometer_bench_top", pt)

    p = casing("40323c")
    box(p, 2, 2, 13, 10, "140e16")
    for i, h in enumerate([2, 3, 5, 7, 6, 4, 2]):
        box(p, 3 + i, 10 - h, 3 + i, 9, "fb7185")
    box(p, 11, 4, 12, 9, "34d399")
    box(p, 2, 12, 13, 13, "ff7b29")
    write("block/dosimetry_reader_oven", p)
    pt = casing("362a33")
    box(pt, 3, 3, 12, 12, "1f1620")
    box(pt, 5, 5, 10, 10, "fb7185")
    write("block/dosimetry_reader_oven_top", pt)

    p = casing("243848")
    box(p, 2, 2, 13, 13, "08131d")
    for k in (5, 7, 9, 11):
        box(p, k, 3, k, 12, "1d3a4f")
        box(p, 3, k, 12, k, "1d3a4f")
    box(p, 6, 6, 9, 9, "34d399")
    box(p, 7, 7, 8, 8, "e0fff4")
    write("block/beam_profiler_2d", p)
    pt = casing("1e303e")
    box(pt, 3, 3, 12, 12, "0c1c29")
    box(pt, 6, 6, 9, 9, "38bdf8")
    write("block/beam_profiler_2d_top", pt)

    for iname, body, accent in [
        ("czt_detector_probe", "7e22ce", "d8b4fe"),
        ("labr3_detector_probe", "2563eb", "93c5fd"),
        ("sdd_xrf_probe", "0891b2", "67e8f9"),
        ("tld_badge", "be123c", "fda4af"),
        ("osl_badge", "047857", "6ee7b7"),
        ("mwpc_wire_plane", "334155", "facc15"),
        ("gem_triple_foil", "b45309", "fde68a"),
    ]:
        p = canvas()
        box(p, 3, 2, 12, 13, "14202b")
        box(p, 4, 3, 11, 12, body)
        box(p, 5, 4, 10, 7, accent)
        box(p, 6, 9, 9, 11, "e2e8f0")
        write("item/" + iname, p)


def metrology_wp52():
    # 6.0.0 Ionizing Radiation Metrology: 6 primary/secondary benches (12 PNGs) + 6 items (6 PNGs) = 18 PNGs
    for name, body, trim, accent in [
        ("dosimetry_primary_standard", "2d3d4e", "94a3b8", "38bdf8"),
        ("iso_dosimetry_rail", "334155", "0284c7", "22d3ee"),
        ("absolute_activity_bench", "29304a", "6366f1", "a855f7"),
        ("clinical_calibrator_tcs_bench", "243b42", "0d9488", "34d399"),
        ("manganese_bath_tank", "3d2b3d", "db2777", "f472b6"),
        ("neutron_calibration_hall_bench", "273b2f", "059669", "facc15"),
    ]:
        p = casing(body)
        box(p, 2, 2, 13, 10, "0d1624")
        frame(p, 2, 2, 13, 10, trim, body)
        box(p, 4, 4, 11, 8, accent)
        box(p, 5, 5, 10, 7, "111827")
        box(p, 6, 6, 9, 6, accent)
        box(p, 3, 12, 12, 13, trim)
        write("block/" + name, p)
        pt = casing(body)
        box(pt, 3, 3, 12, 12, "0f1b2b")
        box(pt, 5, 5, 10, 10, accent)
        box(pt, 7, 7, 8, 8, "f8fafc")
        write("block/" + name + "_top", pt)

    for iname, body, accent in [
        ("calibration_certificate", "fef3c7", "2563eb"),
        ("iso_water_phantom", "0284c7", "7dd3fc"),
        ("shadow_cone_assembly", "475569", "10b981"),
        ("cadmium_foil_cover", "64748b", "e2e8f0"),
        ("mnso4_bath_solution", "db2777", "fbcfe8"),
        ("ambe_neutron_source", "ca8a04", "fef08a"),
    ]:
        p = canvas()
        box(p, 3, 2, 12, 13, "14202b")
        box(p, 4, 3, 11, 12, body)
        box(p, 5, 4, 10, 7, accent)
        box(p, 6, 9, 9, 11, "f8fafc")
        write("item/" + iname, p)


def accelerator_wp57():
    # 7.0.0 Realistic Accelerators, Isotopes & Nuclear Medicine: 5 benches (10) + 1 block (1) + 8 items (8) = 19 PNGs
    for name, body, trim, accent in [
        ("tandem_linac_injector", "22354a", "0284c7", "38bdf8"),
        ("ring_accelerator_console", "253b34", "16a34a", "4ade80"),
        ("isotope_target_station", "3d3124", "d97706", "fbbf24"),
        ("hot_cell_workstation", "3b3522", "eab308", "fef08a"),
        ("radiotherapy_gantry_console", "243547", "06b6d4", "a855f7"),
    ]:
        p = casing(body)
        box(p, 2, 2, 13, 10, "0c1622")
        frame(p, 2, 2, 13, 10, trim, body)
        box(p, 4, 4, 11, 8, accent)
        box(p, 5, 5, 10, 7, "111827")
        box(p, 6, 6, 9, 6, accent)
        box(p, 3, 12, 12, 13, trim)
        write("block/" + name, p)
        pt = casing(body)
        box(pt, 3, 3, 12, 12, "0f1c2b")
        box(pt, 5, 5, 10, 10, accent)
        box(pt, 7, 7, 8, 8, "f8fafc")
        write("block/" + name + "_top", pt)

    p = casing("2c323b")
    frame(p, 1, 1, 14, 14, "64748b", "1e293b")
    for k in (3, 7, 11):
        box(p, 3, k, 12, k + 1, "eab308" if k == 7 else "475569")
    write("block/beam_dump_shield", p)

    for iname, body, accent in [
        ("carbon_stripper_foil", "1e293b", "94a3b8"),
        ("niobium_srf_cavity", "0369a1", "7dd3fc"),
        ("fodo_quadrupole_magnet", "b91c1c", "fca5a5"),
        ("irradiated_target_capsule", "d97706", "fde68a"),
        ("hepa_filter_cartridge", "475569", "f8fafc"),
        ("fdg_f18_vial", "0284c7", "bae6fd"),
        ("lu177_psma_vial", "7e22ce", "d8b4fe"),
        ("at211_tat_vial", "be123c", "fda4af"),
    ]:
        p = canvas()
        box(p, 3, 2, 12, 13, "14202b")
        box(p, 4, 3, 11, 12, body)
        box(p, 5, 4, 10, 7, accent)
        box(p, 6, 9, 9, 11, "f8fafc")
        write("item/" + iname, p)


def megascience_wp63():
    # 8.0.0 Five Non-Fusion Megascience Facilities: 5 benches (10 PNGs) + 6 items (6 PNGs) = 16 PNGs
    for name, body, trim, accent in [
        ("spallation_neutron_source", "223747", "0ea5e9", "7dd3fc"),
        ("synchrotron_light_source", "2c2647", "7c3aed", "c4b5fd"),
        ("onion_collider_hall", "273645", "10b981", "6ee7b7"),
        ("deep_underground_lab", "1f2b3d", "2563eb", "facc15"),
        ("cosmic_rib_observatory", "36233b", "db2777", "f9a8d4"),
    ]:
        p = casing(body)
        box(p, 2, 2, 13, 10, "0a1320")
        frame(p, 2, 2, 13, 10, trim, body)
        box(p, 4, 4, 11, 8, accent)
        box(p, 5, 5, 10, 7, "0f172a")
        box(p, 6, 6, 9, 6, accent)
        box(p, 3, 12, 12, 13, trim)
        write("block/" + name, p)
        pt = casing(body)
        box(pt, 3, 3, 12, 12, "0d1926")
        box(pt, 5, 5, 10, 10, accent)
        box(pt, 7, 7, 8, 8, "f8fafc")
        write("block/" + name + "_top", pt)

    for iname, body, accent in [
        ("tungsten_spallation_target", "475569", "38bdf8"),
        ("undulator_magnet_array", "6d28d9", "ddd6fe"),
        ("onion_solenoid_coil", "0f766e", "5eead4"),
        ("liquid_xenon_bottle", "1d4ed8", "bfdbfe"),
        ("lhaaso_scintillator_tile", "0284c7", "e0f2fe"),
        ("calcium48_ion_capsule", "be185d", "fbcfe8"),
    ]:
        p = canvas()
        box(p, 3, 2, 12, 13, "14202b")
        box(p, 4, 3, 11, 12, body)
        box(p, 5, 4, 10, 7, accent)
        box(p, 6, 9, 9, 11, "f8fafc")
        write("item/" + iname, p)


def ultimate_wp68():
    # 9.0.0 Ultimate Edition: 6 benches (12 PNGs) + 8 items (8 PNGs) = 20 PNGs -> 358 total!
    for name, body, trim, accent in [
        ("fuel_cascade_purex_bench", "273847", "d97706", "fbbf24"),
        ("containment_safety_console", "2b3838", "059669", "34d399"),
        ("materials_pie_hotcell", "3b3421", "ca8a04", "fef08a"),
        ("nuclear_forensics_bench", "242b47", "3b82f6", "93c5fd"),
        ("dating_astrophysics_lab", "332345", "9333ea", "d8b4fe"),
        ("aerospace_ndt_bench", "1f3545", "06b6d4", "67e8f9"),
    ]:
        p = casing(body)
        box(p, 2, 2, 13, 10, "0a1320")
        frame(p, 2, 2, 13, 10, trim, body)
        box(p, 4, 4, 11, 8, accent)
        box(p, 5, 5, 10, 7, "0f172a")
        box(p, 6, 6, 9, 6, accent)
        box(p, 3, 12, 12, 13, trim)
        write("block/" + name, p)
        pt = casing(body)
        box(pt, 3, 3, 12, 12, "0d1926")
        box(pt, 5, 5, 10, 10, accent)
        box(pt, 7, 7, 8, 8, "f8fafc")
        write("block/" + name + "_top", pt)

    for iname, body, accent in [
        ("uf6_cylinder", "334155", "a3e635"),
        ("tbp_solvent_reagent", "b45309", "fde68a"),
        ("recycled_mox_pellet", "dc2626", "fca5a5"),
        ("ki_iodide_tablet", "e2e8f0", "38bdf8"),
        ("irradiated_alloy_coupon", "475569", "f97316"),
        ("forensic_seized_sample", "1d4ed8", "facc15"),
        ("ancient_fossil_specimen", "78716c", "d6d3d1"),
        ("tmr_radhard_chip", "0f766e", "5eead4"),
    ]:
        p = canvas()
        box(p, 3, 2, 12, 13, "14202b")
        box(p, 4, 3, 11, 12, body)
        box(p, 5, 4, 10, 7, accent)
        box(p, 6, 9, 9, 11, "f8fafc")
        write("item/" + iname, p)


def frontier_wp74():
    # 10.0.0 Monumental Scale, Space/ADS Frontier, Exosuit Armor & Trophies:
    # 5 consoles (10 PNGs) + 24 monumental blocks (24 PNGs) + 9 items (9 PNGs) + 2 armor layers (2 PNGs) = 45 PNGs -> 403 total!
    for name, body, trim, accent in [
        ("nuclear_rocket_test_stand", "263345", "0284c7", "38bdf8"),
        ("kilopower_space_reactor", "38291f", "ea580c", "fbbf24"),
        ("ads_transmutation_console", "2b2242", "9333ea", "d8b4fe"),
        ("nuclear_quiz_terminal", "1f3832", "10b981", "6ee7b7"),
        ("nuclear_trophy_pedestal", "3a3222", "eab308", "fef08a"),
    ]:
        p = casing(body)
        box(p, 2, 2, 13, 10, "0a1320")
        frame(p, 2, 2, 13, 10, trim, body)
        box(p, 4, 4, 11, 8, accent)
        box(p, 5, 5, 10, 7, "0f172a")
        box(p, 6, 6, 9, 6, accent)
        box(p, 3, 12, 12, 13, trim)
        write("block/" + name, p)
        pt = casing(body)
        box(pt, 3, 3, 12, 12, "0d1926")
        box(pt, 5, 5, 10, 10, accent)
        box(pt, 7, 7, 8, 8, "f8fafc")
        write("block/" + name + "_top", pt)

    # 24 Crisp 1:1 Industrial Monumental Multiblock Textures
    for name, base, rim, band in [
        ("vertex_silicon_barrel", "1e3a4c", "67e8f9", "22d3ee"),
        ("gem_tracker_shell", "1d3557", "93c5fd", "38bdf8"),
        ("crystal_ecal_ring", "423519", "fde68a", "facc15"),
        ("hadron_hcal_iron", "213b32", "6ee7b7", "10b981"),
        ("solenoid_cryostat_ring", "31214a", "d8b4fe", "a855f7"),
        ("muon_chamber_plate", "45212c", "fda4af", "f43f5e"),
        ("containment_concrete_dome", "64748b", "cbd5e1", "94a3b8"),
        ("steel_liner_wall", "334155", "94a3b8", "475569"),
        ("par_recombiner_unit", "273b2e", "a3e635", "84cc16"),
        ("core_catcher_crucible", "3d261c", "fb923c", "ea580c"),
        ("prhr_gravity_tank", "1e3a5f", "7dd3fc", "0284c7"),
        ("srf_cryomodule_block", "1f364d", "bae6fd", "0ea5e9"),
        ("fodo_dipole_magnet", "4c1d24", "fca5a5", "dc2626"),
        ("rf_klystron_tower", "3d2c1e", "fdba74", "d97706"),
        ("gantry_steel_drum", "3f4b5b", "e2e8f0", "64748b"),
        ("superconducting_bending_magnet", "3b1f47", "f0abfc", "c026d3"),
        ("treatment_couch_block", "475569", "f8fafc", "38bdf8"),
        ("pmt_array_wall", "1e293b", "fbbf24", "d97706"),
        ("water_shield_veto_wall", "15324a", "38bdf8", "0369a1"),
        ("centrifuge_rotor_column", "2a3a45", "a3e635", "65a30d"),
        ("purex_pulse_column", "3b311c", "fde047", "ca8a04"),
        ("ntr_graphite_nozzle", "262930", "94a3b8", "111827"),
        ("space_radiator_panel", "472a1c", "fbbf24", "f97316"),
    ]:
        p = speckle(base, 6, len(name) + 7)
        frame(p, 0, 0, 15, 15, rim, "111827")
        frame(p, 1, 1, 14, 14, base, rim)
        box(p, 2, 6, 13, 9, "0f172a")
        box(p, 3, 7, 12, 8, band)
        for rx in (2, 13):
            for ry in (2, 13):
                p[ry][rx] = rgba(rim)
        write("block/" + name, p)

    # Translucent golden JUNO Acrylic Vessel Shell!
    p = canvas(rgba("f59e0b38"))
    frame(p, 0, 0, 15, 15, "fcd34d", "92400e")
    frame(p, 1, 1, 14, 14, "fbbf24b0", "fde68ab0")
    for i in range(4):
        p[5 - i][2 + i] = rgba("fef3c790")
        p[13 - i][9 + i] = rgba("fef3c760")
    write("block/acrylic_vessel_shell", p)

    # 9 Frontier Items & Lead-Borated Exosuit Armor Icons
    for iname, body, accent in [
        ("exosuit_helmet", "334155", "38bdf8"),
        ("exosuit_chestplate", "334155", "facc15"),
        ("exosuit_leggings", "334155", "94a3b8"),
        ("exosuit_boots", "334155", "0ea5e9"),
        ("isotopic_survey_scanner", "1e293b", "34d399"),
        ("carbide_ntr_fuel_rod", "475569", "f97316"),
        ("liquid_hydrogen_tank", "0284c7", "e0f2fe"),
        ("minor_actinide_target", "6b21a8", "f472b6"),
        ("academician_medallion", "ca8a04", "fef08a"),
    ]:
        p = canvas()
        box(p, 3, 2, 12, 13, "0f172a")
        box(p, 4, 3, 11, 12, body)
        box(p, 5, 4, 10, 7, accent)
        box(p, 6, 9, 9, 11, "f8fafc")
        write("item/" + iname, p)

    # Lead-Borated Exosuit 3D Worn Armor Layers (layer_1 & layer_2)
    for layer in (1, 2):
        p = canvas()
        box(p, 0, 8, 13, 15, "334155")
        box(p, 0, 8, 13, 9, "64748b")
        box(p, 0, 13, 13, 13, "facc15")
        box(p, 0, 15, 13, 15, "1e293b")
        if layer == 1:
            box(p, 0, 0, 7, 4, "475569")
            box(p, 0, 5, 7, 6, "0f172a")
            box(p, 2, 5, 3, 5, "38bdf8")
            box(p, 4, 10, 9, 10, "94a3b8")
            box(p, 6, 11, 6, 11, "22d3ee")
            box(p, 4, 13, 9, 13, "eab308")
        else:
            box(p, 4, 11, 9, 11, "475569")
        write("models/armor/lead_exosuit_layer_" + str(layer), p)


def medicine_wp86():
    # 11.0.0 Clinical PET/CT & SPECT Suite, Neutron Cross-Section Lab & Control Room Emergency Drills (10 crisp 16x16 PNGs!)
    # Ac-225 Targeted Alpha Therapy Clinical Vial
    sprite("item/ac225_tat_vial", [
        ".....kkkkkk.....",
        "....kssssssk....",
        ".....kggggk.....",
        "....kgwwwwgk....",
        "...kgwppppwgk...",
        "...kgppyyppgk...",
        "...kgpywwypgk...",
        "...kgppyyppgk...",
        "...kgwppppwgk...",
        "...kgppppppgk...",
        "...kgwppppwgk...",
        "...kgppppppgk...",
        "....kgwwwwgk....",
        ".....kggggk.....",
        "......kkkk......",
        "................",
    ], {"k": "131c2b", "s": "9fb4c8", "g": "d8f3ff", "w": "ffffff", "p": "e879f9", "y": "fde047"})
    # Senior Reactor Operator (SRO) License Gold/Emerald Badge
    sprite("item/operator_license_badge", [
        "....kkkkkkkk....",
        "..kkggggggggkk..",
        ".kggyyyyyyyyggk.",
        ".kgyeeeeeeeeygk.",
        "kgyeewwwwwwyeegk",
        "kgyeewyyyyweeygk",
        "kgyeewyccyweeygk",
        "kgyeewyccyweeygk",
        "kgyeewyyyyweeygk",
        "kgyeewwwwwwyeegk",
        ".kgyeeeeeeeeygk.",
        ".kggyyyyyyyyggk.",
        "..kkggggggggkk..",
        "....kkyyyykk....",
        ".....kgyygk.....",
        "......kkkk......",
    ], {"k": "101b29", "g": "d97706", "y": "facc15", "e": "10b981", "w": "f8fafc", "c": "38bdf8"})
    # 1:1 PET LYSO Detector Ring Block & Helical CT Gantry Arch
    sprite("block/pet_lyso_detector_ring", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbcccccccccccbk.".replace(".", "k"),
        "kbcddddddddddcbk",
        "kbcdyyyyyyyyddbk",
        "kbcdywwccwwydcbk",
        "kbcdywccccwydcbk",
        "kbcdyccccccydcbk",
        "kbcdyccccccydcbk",
        "kbcdywccccwydcbk",
        "kbcdywwccwwydcbk",
        "kbcdyyyyyyyyddbk",
        "kbcddddddddddcbk",
        "kbccccccccccccbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "152236", "b": "334155", "c": "38bdf8", "d": "1e293b", "y": "facc15", "w": "e0f2fe"})
    sprite("block/ct_helical_gantry_arch", [
        "kkkkkkkkkkkkkkkk",
        "kwwwwwwwwwwwwwwk",
        "kwsssssssssssswk",
        "kwsbbbbbbbbbbbsk".replace("bsk", "swk"),
        "kwsbccccccccbswk",
        "kwsbcddddddcbssw".replace("ssw", "swk"),
        "kwsbcdwwwwdcbswk",
        "kwsbcdwbbwdcbswk",
        "kwsbcdwbbwdcbswk",
        "kwsbcdwwwwdcbswk",
        "kwsbcddddddcbssw".replace("ssw", "swk"),
        "kwsbccccccccbswk",
        "kwsbbbbbbbbbbbsw".replace("bsw", "swk"),
        "kwsssssssssssswk",
        "kwwwwwwwwwwwwwwk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "334155", "w": "f1f5f9", "s": "cbd5e1", "b": "64748b", "c": "0ea5e9", "d": "1e293b"})
    # 3 Interactive Consoles (side + top)
    for face in ("", "_top"):
        sprite("block/spect_camera_console" + face, [
            "kkkkkkkkkkkkkkkk", "kssssssssssssssk",
            "ksbbbbbbbbbbbbsk", "ksbccccbbccccbsk",
            "ksbcsscbbcsscbsk", "ksbcsscbbcsscbsk",
            "ksbcsscyycsscbsk", "ksbcsscyycsscbsk",
            "ksbcsscbbcsscbsk", "ksbccccbbccccbsk",
            "ksbbbbbbbbbbbbsk", "kssssssssssssssk",
            "ksbbccccbbcybbsk", "ksbbbbbbbbbbbbsk",
            "kssssssssssssssk", "kkkkkkkkkkkkkkkk",
        ], {"k":"172544","s":"dde6e9","b":"293a64","c":"41d5ce","y":"ffc75a"})
    sprite("block/pet_ct_scanner_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdccccccccccdsk",
        "ksdcddyyyyddcdsk",
        "ksdcdyooooydcdsk",
        "ksdcdoooooocdsk.".replace(".", "k"),
        "ksdcdyooooydcdsk",
        "ksdcddyyyyddcdsk",
        "ksdccccccccccdsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "ksbbccbbccbbbbsk",
        "ksbbbbbbbbbbbbsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "1e293b", "s": "e2e8f0", "d": "0f172a", "c": "38bdf8", "y": "fde047", "o": "f97316", "b": "475569"})
    sprite("block/pet_ct_scanner_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kwwwwwwwwwwwwwwk",
        "kwccccccccccccwk",
        "kwcddddddddddcck".replace("cck", "cwk"),
        "kwcdwwwwwwwwdcwk",
        "kwcdwyyyyyywdcwk",
        "kwcdwyccccywdcwk",
        "kwcdwycwwcywdcwk",
        "kwcdwycwwcywdcwk",
        "kwcdwyccccywdcwk",
        "kwcdwyyyyyywdcwk",
        "kwcdwwwwwwwwdcwk",
        "kwcddddddddddcwk",
        "kwccccccccccccwk",
        "kwwwwwwwwwwwwwwk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "1e293b", "w": "e2e8f0", "c": "38bdf8", "d": "0f172a", "y": "facc15"})
    sprite("block/neutron_cross_section_bench", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbddddddddddddbk",
        "kbdddddcddddddbk",
        "kbdddddcodddddbk",
        "kbdddcddooddddbk",
        "kbddcddddoooddbk",
        "kbccddddddooocbk",
        "kbddddddddddoObk".replace("O", "o"),
        "kbccccccccccccbk",
        "kbddddddddddddbk",
        "kbbbbbbbbbbbbbbk",
        "kbssoobbccbbssbk",
        "kbssssssssssssbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "334155", "d": "09101d", "c": "38bdf8", "o": "f59e0b", "s": "64748b"})
    sprite("block/neutron_cross_section_bench_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksbbbbbbbbbbbbsk",
        "ksbddddddddddbsk",
        "ksbdooooooooodsk".replace("dsk", "bsk"),
        "ksbdodccccccodsk".replace("dsk", "bsk"),
        "ksbdocdwwwwcdbsk",
        "ksbdocdwyywcdbsk",
        "ksbdocdwyywcdbsk",
        "ksbdocdwwwwcdbsk",
        "ksbdodccccccodsk".replace("dsk", "bsk"),
        "ksbdooooooooodsk".replace("dsk", "bsk"),
        "ksbddddddddddbsk",
        "ksbbbbbbbbbbbbsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "b": "334155", "d": "09101d", "o": "f59e0b", "c": "38bdf8", "w": "f8fafc", "y": "facc15"})
    sprite("block/emergency_drill_console", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbrrrrrrrrrrrrbk",
        "kbrddddddddddrbk",
        "kbrdyyrrrrryyrbk",
        "kbrdyyrrrrryyrbk",
        "kbrddddddddddrbk",
        "kbrggggggggggrbk",
        "kbrgddddddddgrbk",
        "kbrgddccccddgrbk",
        "kbrggggggggggrbk",
        "kbbbbbbbbbbbbbbk",
        "kbssrrssyyssggbk",
        "kbssssssssssssbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "334155", "r": "ef4444", "d": "09101d", "y": "facc15", "g": "10b981", "c": "38bdf8", "s": "64748b"})
    sprite("block/emergency_drill_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbrrrryyyyggggbk",
        "kbddddddddddddbk",
        "kbddrrrrrrrrddbk",
        "kbddrwwwwwwrddbk",
        "kbddrwyyyywrddbk",
        "kbddrwyrrryrddbk".replace("rryr", "ryyr"),
        "kbddrwyrrryrddbk".replace("rryr", "ryyr"),
        "kbddrwyyyywrddbk",
        "kbddrwwwwwwrddbk",
        "kbddrrrrrrrrddbk",
        "kbddddddddddddbk",
        "kbggggyyyyrrrrbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "334155", "r": "ef4444", "y": "facc15", "g": "10b981", "d": "09101d", "w": "f8fafc"})


def nobel_wp93():
    # 12.0.0 Nobel Hall of Nuclear & Particle Physics + 1:1 Monumental Scale Inspector (11 crisp 16x16 PNGs!)
    sprite("item/blueprint_scale_inspector", [
        ".........kkkkk..",
        "........kccwwck.",
        ".......kcwbbwck.",
        "......kcbbybbck.",
        ".....kccbbbbbck.",
        "....kssskcccck..",
        "...kssysk.kkk...",
        "..kssysk........",
        ".kssysk.........",
        "kssysk..........",
        "kgyyk...........",
        "kggk............",
        ".kk.............",
        "................",
        "................",
        "................",
    ], {"k": "101b29", "c": "38bdf8", "w": "e0f2fe", "b": "1e3a8a", "y": "facc15", "s": "94a3b8", "g": "d97706"})
    sprite("item/heavy_water_d2o_drum", [
        "....kkkkkkkk....",
        "...kssssssssk...",
        "..ksbbbbbbbbsk..",
        "..ksccccccccsk..",
        "..kscwwccwwcsk..",
        "..kscwccccwcsk..",
        "..ksccccccccsk..",
        "..ksddddddddsk..",
        "..ksdccccccdsk..",
        "..ksdccwwccdsk..",
        "..ksdccccccdsk..",
        "..ksddddddddsk..",
        "..ksbbbbbbbbsk..",
        "...kssssssssk...",
        "....kkkkkkkk....",
        "................",
    ], {"k": "101b29", "s": "cbd5e1", "b": "475569", "c": "38bdf8", "w": "e0f2fe", "d": "1e40af"})
    sprite("item/co57_mossbauer_foil", [
        "................",
        "..kkkkkkkkkkkk..",
        ".kssssssssssssk.",
        ".ksyyyyyyyyyysk.",
        ".ksyppppppppysk.",
        ".ksypccccccpysk.",
        ".ksypcwwwwcpysk.",
        ".ksypcwyywcpysk.",
        ".ksypcwyywcpysk.",
        ".ksypcwwwwcpysk.",
        ".ksypccccccpysk.",
        ".ksyppppppppysk.",
        ".ksyyyyyyyyyysk.",
        ".kssssssssssssk.",
        "..kkkkkkkkkkkk..",
        "................",
    ], {"k": "151c29", "s": "cbd5e1", "y": "facc15", "p": "a855f7", "c": "38bdf8", "w": "f8fafc"})
    sprite("block/bubble_chamber_window", [
        "kkkkkkkkkkkkkkkk",
        "kcccccccccccccck",
        "kc............ck",
        "kc..ww........ck",
        "kc.w..w.......ck",
        "kc..ww...w....ck",
        "kc.......w.r..ck",
        "kc......w..r..ck",
        "kc.......rr...ck",
        "kc............ck",
        "kc.....w......ck",
        "kc....w.w.....ck",
        "kc.....w......ck",
        "kc............ck",
        "kcccccccccccccck",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "334155", "c": "38bdf8", "w": "e0f2fe", "r": "f43f5e"})
    sprite("block/mossbauer_tower_column", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbppbbbbbbbbppbk",
        "kbppbsddddsbppbk",
        "kbppbsdpddsbppbk",
        "kbppbsdpddsbppbk",
        "kbppbsdcddsbppbk",
        "kbppbsdcddsbppbk",
        "kbppbsdpddsbppbk",
        "kbppbsdpddsbppbk",
        "kbppbsdrddsbppbk",
        "kbppbsdrddsbppbk",
        "kbppbsddddsbppbk",
        "kbppbbbbbbbbppbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "475569", "p": "9333ea", "s": "94a3b8", "d": "1e293b", "c": "38bdf8", "r": "f87171"})
    sprite("block/bubble_chamber_console", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbddddddddddddbk",
        "kbddccccccccddbk",
        "kbdcddddddddcdbk",
        "kbdcdccddrrdcdbk",
        "kbdcdcdddrddcdbk",
        "kbdcddddddddcdbk",
        "kbdcdyddddgdcdbk",
        "kbddccccccccddbk",
        "kbddddddddddddbk",
        "kbbbbbbbbbbbbbbk",
        "kbssccssrrssyybk",
        "kbssssssssssssbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "334155", "d": "060d19", "c": "38bdf8", "r": "f43f5e", "y": "facc15", "g": "34d399", "s": "64748b"})
    sprite("block/bubble_chamber_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksbbbbbbbbbbbbsk",
        "ksbddddddddddbsk",
        "ksbdccccccccdbsk",
        "ksbdcddddddcdbsk",
        "ksbdcdwddrdcdbsk",
        "ksbdcdwddrdcdbsk",
        "ksbdcdwddrdcdbsk",
        "ksbdcdwddrdcdbsk",
        "ksbdcddddddcdbsk",
        "ksbdccccccccdbsk",
        "ksbddddddddddbsk",
        "ksbbbbbbbbbbbbsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "b": "334155", "d": "060d19", "c": "38bdf8", "w": "e0f2fe", "r": "f43f5e"})
    sprite("block/solar_neutrino_observatory", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbddddddddddddbk",
        "kbddddggggddddbk",
        "kbddggddddggddbk",
        "kbdgddccccddgdbk",
        "kbdgdcddddcdgdbk",
        "kbdgdcddddcdgdbk",
        "kbdgddccccddgdbk",
        "kbddggddddggddbk",
        "kbddddggggddddbk",
        "kbbbbbbbbbbbbbbk",
        "kbssccssggssyybk",
        "kbssssssssssssbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "334155", "d": "060e1c", "g": "34d399", "c": "38bdf8", "y": "facc15", "s": "64748b"})
    sprite("block/solar_neutrino_observatory_top", [
        "kkkkkkkkkkkkkkkk",
        "kyyyyyyyyyyyyyyk",
        "kyddddddddddddyk",
        "kydcccccccccdyk.".replace(".", "k"),
        "kydcddddddddcdyk",
        "kydcdggggggdcdyk",
        "kydcdgddddgdcdyk",
        "kydcdgdccdgdcduk".replace("u", "y"),
        "kydcdgdccdgdcduk".replace("u", "y"),
        "kydcdgddddgdcdyk",
        "kydcdggggggdcdyk",
        "kydcddddddddcdyk",
        "kydccccccccccdyk",
        "kyddddddddddddyk",
        "kyyyyyyyyyyyyyyk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "y": "eab308", "d": "060e1c", "c": "38bdf8", "g": "34d399"})
    sprite("block/mossbauer_gravity_tower", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbddddddddddddbk",
        "kbdppppppppppdbk",
        "kbdpddddddddpdbk",
        "kbdpdccccccdpdbk",
        "kbdpdcdppdcdpdbk",
        "kbdpddcppcddpdbk",
        "kbdpdddppdddpdbk",
        "kbdppppppppppdbk",
        "kbddddddddddddbk",
        "kbbbbbbbbbbbbbbk",
        "kbssppssrrssccbk",
        "kbssssssssssssbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "334155", "d": "060d19", "p": "a855f7", "c": "38bdf8", "r": "f87171", "s": "64748b"})
    sprite("block/mossbauer_gravity_tower_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksppppppppppppsk",
        "kspddddddddddpsk",
        "kspddrrrrrrddpsk",
        "kspddrddddrddpsk",
        "kspddrdccdrddpsk",
        "kspddrdccdrddpsk",
        "kspddrdccdrddpsk",
        "kspddrdccdrddpsk",
        "kspddrddddrddpsk",
        "kspddrrrrrrddpsk",
        "kspddddddddddpsk",
        "ksppppppppppppsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "p": "9333ea", "d": "060d19", "r": "f87171", "c": "38bdf8"})


def quantum_wp100():
    # 13.0.0 Quantum & Precision Nuclear Physics Institute (+10 crisp 16x16 PNGs -> 434 total!)
    sprite("item/nuclear_emergency_kit", [
        "................",
        ".....kkkkkk.....",
        "....krrrrrrk....",
        "..kkwwwwwwwwkk..",
        ".kwwwwwrrwwwwwk.",
        ".kwwwwwrrwwwwwk.",
        ".kwwwrrrrrrwwwk.",
        ".kwwwrrrrrrwwwk.",
        ".kwwwwwrrwwwwwk.",
        ".kwwwwwrrwwwwwk.",
        ".kwwwwggggwwwwk.",
        ".kwwgwwwwwwgwwk.",
        ".kwwwwwwwwwwwwk.",
        "..kkkkkkkkkkkk..",
        "................",
        "................",
    ], {"k": "0f172a", "r": "ef4444", "w": "f8fafc", "g": "22c55e"})
    sprite("item/cmn_cryo_crystal", [
        "................",
        ".......kk.......",
        "......kcck......",
        ".....kcwwck.....",
        "....kcwbbwck....",
        "...kcwbbbbwck...",
        "..kcwbbwwbbwck..",
        "..kcwbbwwbbwck..",
        "...kcwbbbbwck...",
        "....kcwbbwck....",
        ".....kcppck.....",
        "......kppk......",
        ".......kk.......",
        "................",
        "................",
        "................",
    ], {"k": "0f172a", "c": "38bdf8", "w": "e0f2fe", "b": "0284c7", "p": "a855f7"})
    sprite("block/penning_electrode_ring", [
        "kkkkkkkkkkkkkkkk",
        "kggggggggggggggk",
        "kgddddddddddddgk",
        "kgdggyyyyyyggdgk",
        "kgdgyddddddygdgk",
        "kgdgyddccddygdgk",
        "kgdgyddccddygdgk",
        "kgdgyddddddygdgk",
        "kgdgyddddddygdgk",
        "kgdgyddccddygdgk",
        "kgdgyddccddygdgk",
        "kgdgyddddddygdgk",
        "kgdggyyyyyyggdgk",
        "kgddddddddddddgk",
        "kggggggggggggggk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "g": "d97706", "y": "facc15", "d": "1e293b", "c": "38bdf8"})
    sprite("block/adiabatic_cryostat_wall", [
        "kkkkkkkkkkkkkkkk",
        "kcccccccccccccck",
        "kcbbbbbbbbbbbbck",
        "kcbiiiiiiiiiiibk",
        "kcbiibbbbbbiibck",
        "kcbiibwwwwbiibck",
        "kcbiibwwwwbiibck",
        "kcbiibbbbbbiibck",
        "kcbiibbbbbbiibck",
        "kcbiibwwwwbiibck",
        "kcbiibwwwwbiibck",
        "kcbiibbbbbbiibck",
        "kcbiiiiiiiiiiibk",
        "kcbbbbbbbbbbbbck",
        "kcccccccccccccck",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "c": "c2410c", "b": "334155", "i": "38bdf8", "w": "bae6fd"})
    sprite("block/binding_energy_bench", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbddddddddddddbk",
        "kbdddyydddddddbk",
        "kbddgyyggggdddbk",
        "kbdggyggggggddbk",
        "kbdgggggggggggbk",
        "kbdcggggggggggbk",
        "kbdccdddddddddbk",
        "kbddddddddddddbk",
        "kbbbbbbbbbbbbbbk",
        "kbssggssyyssrrbk",
        "kbssssssssssssbk",
        "kbssssssssssssbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "334155", "d": "060d19", "y": "facc15", "g": "34d399", "c": "38bdf8", "r": "ef4444", "s": "64748b"})
    sprite("block/binding_energy_bench_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksddccyyyyggddsk",
        "ksddccyyyyggddsk",
        "ksddddddddddddsk",
        "ksddggggggggddsk",
        "ksddggggggggddsk",
        "ksddddddddddddsk",
        "ksddrrrrrrrrddsk",
        "ksddrrrrrrrrddsk",
        "ksddddddddddddsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "d": "060d19", "c": "38bdf8", "y": "facc15", "g": "34d399", "r": "ef4444"})
    sprite("block/penning_trap_spectrometer", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbddddddddddddbk",
        "kbddyyyyyyyyddbk",
        "kbdyddddddddydbk",
        "kbdyddccccddydbk",
        "kbdyddcwwcddydbk",
        "kbdyddccccddydbk",
        "kbdyddddddddydbk",
        "kbddyyyyyyyyddbk",
        "kbbbbbbbbbbbbbbk",
        "kbssyyssccssggbk",
        "kbssssssssssssbk",
        "kbssssssssssssbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "334155", "d": "060d19", "y": "facc15", "c": "38bdf8", "w": "e0f2fe", "g": "22c55e", "s": "64748b"})
    sprite("block/penning_trap_spectrometer_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksyyyyyyyyyyyysk",
        "ksyddddddddddysk",
        "ksydccccccccdysk",
        "ksydcddddddcdysk",
        "ksydcdwwwwdcdysk",
        "ksydcdwwwwdcdysk",
        "ksydcdwwwwdcdysk",
        "ksydcdwwwwdcdysk",
        "ksydcddddddcdysk",
        "ksydccccccccdysk",
        "ksyddddddddddysk",
        "ksyyyyyyyyyyyysk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "y": "facc15", "d": "060d19", "c": "38bdf8", "w": "e0f2fe"})
    sprite("block/wu_parity_cryostat", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbddddddddddddbk",
        "kbddccddddyyddbk",
        "kbddccddddyyddbk",
        "kbddccddddyyddbk",
        "kbddccrrrrryddbk",
        "kbddccrrrrryddbk",
        "kbddccrrrrryddbk",
        "kbddddddddddddbk",
        "kbbbbbbbbbbbbbbk",
        "kbssccssrrssyybk",
        "kbssssssssssssbk",
        "kbssssssssssssbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "334155", "d": "060d19", "c": "38bdf8", "r": "f43f5e", "y": "facc15", "s": "64748b"})
    sprite("block/wu_parity_cryostat_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksccccccccccccsk",
        "kscddddddddddcsK".lower(),
        "kscddrrrrrrddcsK".lower(),
        "kscddrddddrddcsK".lower(),
        "kscddrdwwdrddcsK".lower(),
        "kscddrdwwdrddcsK".lower(),
        "kscddrdwwdrddcsK".lower(),
        "kscddrdwwdrddcsK".lower(),
        "kscddrddddrddcsK".lower(),
        "kscddrrrrrrddcsK".lower(),
        "kscddddddddddcsK".lower(),
        "ksccccccccccccsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "c": "38bdf8", "d": "060d19", "r": "f43f5e", "w": "e0f2fe"})


def applied_wp107():
    # 14.0.0 Applied Nuclear Industry, Radon Safety & Deep-Space MMRTG Bay (+10 crisp 16x16 PNGs -> 444 total!)
    sprite("item/gamma_radiography_camera", [
        "................",
        "....kkkkkkkk....",
        "...kyyyyyyyyk...",
        "..kydkkyykydyk..",
        "..kyyyyyyyyyyk..",
        ".kssyyyyyyyyssk.",
        ".ksddyyyyyyddsk.",
        ".ksddykcckyddsk.",
        ".ksddykcckyddsk.",
        ".ksddyyyyyyddsk.",
        ".kssyyyyyyyyssk.",
        "..kssssssssssk..",
        "...kksssssskk...",
        "....kkkkkkkk....",
        "................",
        "................",
    ], {"k": "0f172a", "y": "eab308", "d": "1e293b", "s": "64748b", "c": "38bdf8"})
    sprite("item/gphs_pu238_module", [
        "................",
        "................",
        "..kkkkkkkkkkkk..",
        ".kddddddddddddk.",
        ".kdggoooooooggk.",
        ".kdgooyyyyoodgk.",
        ".kdgooywwyoodgk.",
        ".kdgooywwyoodgk.",
        ".kdgooyyyyoodgk.",
        ".kdggoooooooggk.",
        ".kddddddddddddk.",
        ".kdgddddddddgdk.",
        ".kddddddddddddk.",
        "..kkkkkkkkkkkk..",
        "................",
        "................",
    ], {"k": "0f172a", "d": "1f2937", "g": "4b5563", "o": "f97316", "y": "facc15", "w": "fef08a"})
    sprite("block/irradiator_maze_concrete", [
        "kkkkkkkkkkkkkkkk",
        "kggggggggggggggk",
        "kgssssssssssssgk",
        "kgsyyyyyyyyyysgk",
        "kgsyssssssssysgk",
        "kgsysggggggsysgk",
        "kgsysgddddgsysgk",
        "kgsysgddddgsysgk",
        "kgsysgddddgsysgk",
        "kgsysgddddgsysgk",
        "kgsysggggggsysgk",
        "kgsyssssssssysgk",
        "kgsyyyyyyyyyysgk",
        "kgssssssssssssgk",
        "kggggggggggggggk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "g": "475569", "s": "64748b", "y": "eab308", "d": "1e293b"})
    sprite("block/thermal_vac_chamber_wall", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdbbbbbbbbbbdsk",
        "ksdbccccccccbdsk",
        "ksdbcddddddcbdsk",
        "ksdbcdwwwwdcbdsk",
        "ksdbcdwwwwdcbdsk",
        "ksdbcdwwwwdcbdsk",
        "ksdbcdwwwwdcbdsk",
        "ksdbcddddddcbdsk",
        "ksdbccccccccbdsk",
        "ksdbbbbbbbbbbdsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "d": "1e293b", "b": "334155", "c": "0ea5e9", "w": "e0f2fe"})
    sprite("block/industrial_irradiator_console", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbddddddddddddbk",
        "kbddcycycycyddbk",
        "kbddcycycycyddbk",
        "kbddcycycycyddbk",
        "kbddcycycycyddbk",
        "kbddggggggggddbk",
        "kbddggggggggddbk",
        "kbddddddddddddbk",
        "kbbbbbbbbbbbbbbk",
        "kbssccssyyssggbk",
        "kbssssssssssssbk",
        "kbssssssssssssbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "334155", "d": "060d19", "c": "38bdf8", "y": "facc15", "g": "22c55e", "s": "64748b"})
    sprite("block/industrial_irradiator_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksyyyyyyyyyyyysk",
        "ksyddddddddddysk",
        "ksydccccccccdysk",
        "ksydccccccccdysk",
        "ksydccwwwwccdysk",
        "ksydccwwwwccdysk",
        "ksydccwwwwccdysk",
        "ksydccwwwwccdysk",
        "ksydccccccccdysk",
        "ksydccccccccdysk",
        "ksyddddddddddysk",
        "ksyyyyyyyyyyyysk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "y": "eab308", "d": "060d19", "c": "0284c7", "w": "bae6fd"})
    sprite("block/radon_mitigation_bench", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbddddddddddddbk",
        "kbddrrddddddddbk",
        "kbddrrddddddddbk",
        "kbddrrddddggddbk",
        "kbddrrddddggddbk",
        "kbddrrccddggddbk",
        "kbddrrccddggddbk",
        "kbddddddddddddbk",
        "kbbbbbbbbbbbbbbk",
        "kbssrrssccssggbk",
        "kbssssssssssssbk",
        "kbssssssssssssbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "334155", "d": "060d19", "r": "ef4444", "c": "38bdf8", "g": "22c55e", "s": "64748b"})
    sprite("block/radon_mitigation_bench_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksggggggggggggsk",
        "ksgddddddddddgsk",
        "ksgddccccccddgsk",
        "ksgdcddddddcdgsk",
        "ksgdcdrrrrdcdgsk",
        "ksgdcdrrrrdcdgsk",
        "ksgdcdrrrrdcdgsk",
        "ksgdcdrrrrdcdgsk",
        "ksgdcddddddcdgsk",
        "ksgddccccccddgsk",
        "ksgddddddddddgsk",
        "ksggggggggggggsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "g": "22c55e", "d": "060d19", "c": "38bdf8", "r": "f87171"})
    sprite("block/space_rtg_bay_console", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbddddddddddddbk",
        "kbddooddddddddbk",
        "kbddooodddddddbk",
        "kbddoooyydddddbk",
        "kbddoooyyyggddbk",
        "kbddoooyyyggggbk",
        "kbddoooyyyggggbk",
        "kbddddddddddddbk",
        "kbbbbbbbbbbbbbbk",
        "kbssoossyyssggbk",
        "kbssssssssssssbk",
        "kbssssssssssssbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "334155", "d": "060d19", "o": "f97316", "y": "facc15", "g": "34d399", "s": "64748b"})
    sprite("block/space_rtg_bay_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksoooooooooooosk",
        "ksoddddddddddosk",
        "ksodyyyyyyyyydsk",
        "ksodyddddddydosk",
        "ksodyddoooddyosk",
        "ksodyddoooddyosk",
        "ksodyddoooddyosk",
        "ksodyddoooddyosk",
        "ksodyddddddydosk",
        "ksodyyyyyyyyydsk",
        "ksoddddddddddosk",
        "ksoooooooooooosk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "o": "f97316", "d": "060d19", "y": "facc15"})


def centennial_wp114():
    # 15.0.0 Centennial Capstone (+8 crisp 16x16 PNGs -> 452 total!)
    sprite("item/muon_pocket_scanner", [
        "................",
        "....kkkkkkkk....",
        "...kddddddddk...",
        "...kdccccccdk...",
        "...kdcddddcdk...",
        "...kdcddyycdk...",
        "...kdccyyyyck...",
        "...kdccddddck...",
        "...kddddddddk...",
        "...kdbbggbbdk...",
        "...kdbbbbbddk...",
        "...kdbbbbbddk...",
        "...kddddddddk...",
        "....kkkkkkkk....",
        "................",
        "................",
    ], {"k": "0f172a", "d": "1e293b", "c": "38bdf8", "y": "facc15", "b": "475569", "g": "22c55e"})
    sprite("item/li6_breeder_pebble", [
        "................",
        "................",
        ".....kkkkkk.....",
        "...kkggggggkk...",
        "..kggwwwwggggk..",
        "..kgwggggggggk..",
        ".kggwggllllgggk.",
        ".kgggggllllgggk.",
        ".kgggggllllgggk.",
        ".kgggggllllgggk.",
        "..kggggggggggk..",
        "..kggggggggggk..",
        "...kkggggggkk...",
        ".....kkkkkk.....",
        "................",
        "................",
    ], {"k": "0f172a", "g": "16a34a", "w": "bbf7d0", "l": "86efac"})
    sprite("block/muon_hodoscope_plane", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdccccccccccdsk",
        "ksddddddddddddsk",
        "ksdccccccccccdsk",
        "ksddddddddddddsk",
        "ksdcyyyyyyyycdsk",
        "ksdcyyyyyyyycdsk",
        "ksddddddddddddsk",
        "ksdccccccccccdsk",
        "ksddddddddddddsk",
        "ksdccccccccccdsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "64748b", "d": "1e293b", "c": "38bdf8", "y": "facc15"})
    sprite("block/cryo_distillation_column", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksbbbbbbbbbbbbsk",
        "ksbccccccccccbSk".lower(),
        "ksbddddddddddbsk",
        "ksbggggggggggbsk",
        "ksbddddddddddbsk",
        "ksbyyyyyyyyyybsk",
        "ksbddddddddddbsk",
        "ksbggggggggggbsk",
        "ksbddddddddddbsk",
        "ksbccccccccccbSk".lower(),
        "ksbbbbbbbbbbbbsk",
        "ksbbbbbbbbbbbbsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "b": "334155", "d": "060d19", "c": "38bdf8", "g": "22c55e", "y": "facc15"})
    sprite("block/muography_scanner_console", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbddddddddddddbk",
        "kbdddddyydddddbk",
        "kbddddyyyyddddbk",
        "kbdddyyccyydddbk",
        "kbddyyyyyyyyddbk",
        "kbdyyyyyyyyyydbk",
        "kbddddddddddddbk",
        "kbddddddddddddbk",
        "kbbbbbbbbbbbbbbk",
        "kbssccssyyssggbk",
        "kbssssssssssssbk",
        "kbssssssssssssbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "334155", "d": "060d19", "y": "d97706", "c": "38bdf8", "g": "22c55e", "s": "64748b"})
    sprite("block/muography_scanner_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksccccccccccccsk",
        "kscddddddddddcsK".lower(),
        "kscddyyyyyyddcsK".lower(),
        "kscddyddddyddcsK".lower(),
        "kscddydccdyddcsK".lower(),
        "kscddydccdyddcsK".lower(),
        "kscddydccdyddcsK".lower(),
        "kscddydccdyddcsK".lower(),
        "kscddyddddyddcsK".lower(),
        "kscddyyyyyyddcsK".lower(),
        "kscddddddddddcsK".lower(),
        "ksccccccccccccsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "c": "38bdf8", "d": "060d19", "y": "facc15"})
    sprite("block/tritium_fuel_plant_console", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbddddddddddddbk",
        "kbddccggyyddddbk",
        "kbddccggyyddddbk",
        "kbddccggyyccddbk",
        "kbddccggyyccddbk",
        "kbddccggyyccggbk",
        "kbddccggyyccggbk",
        "kbddddddddddddbk",
        "kbbbbbbbbbbbbbbk",
        "kbssggssccssyybk",
        "kbssssssssssssbk",
        "kbssssssssssssbk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "334155", "d": "060d19", "c": "38bdf8", "g": "22c55e", "y": "facc15", "s": "64748b"})
    sprite("block/tritium_fuel_plant_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksggggggggggggsk",
        "ksgddddddddddgsk",
        "ksgdccccccccdgsk",
        "ksgdcddddddcdgsk",
        "ksgdcdyyyycdcgsk",
        "ksgdcdyyyycdcgsk",
        "ksgdcdyyyycdcgsk",
        "ksgdcdyyyycdcgsk",
        "ksgdcddddddcdgsk",
        "ksgdccccccccdgsk",
        "ksgddddddddddgsk",
        "ksggggggggggggsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "g": "22c55e", "d": "060d19", "c": "38bdf8", "y": "facc15"})


def history_wp120():
    """16.0.0 Nuclear History, Natural Reactors & Deep-Time AMS (11 crisp 16x16 textures)."""
    # 1. Oklo Geochronology Rock Hammer (item)
    sprite("item/oklo_geochron_hammer", [
        "................",
        "....kkkkkkkk....",
        "...ksssssssskk..",
        "..kssyyyyyssggk.",
        "..kssyyyyyssggk.",
        "...ksssssssskk..",
        "....kkkbbkkk....",
        "......kbbk......",
        "......kbbk......",
        "......kbbk......",
        "......kbbk......",
        "......kbbk......",
        "......kbbk......",
        ".....kbbbbk.....",
        ".....kkkkkk.....",
        "................",
    ], {"k": "0f172a", "s": "cbd5e1", "y": "f59e0b", "g": "22c55e", "b": "78350f"})
    # 2. Gabon Uraninite Drill Core (item)
    sprite("item/gabon_uraninite_core", [
        "................",
        ".....kkkkkk.....",
        "....kssssssk....",
        "....ksddddsk....",
        "....ksdggdsk....",
        "....ksddddsk....",
        "....ksdggdsk....",
        "....ksdyydsk....",
        "....ksdggdsk....",
        "....ksddddsk....",
        "....ksdggdsk....",
        "....ksddddsk....",
        "....kssssssk....",
        ".....kkkkkk.....",
        "................",
        "................",
    ], {"k": "0f172a", "s": "d97706", "d": "451a03", "g": "22c55e", "y": "facc15"})
    # 3. 1:1 Oklo Sandstone Matrix (block)
    sprite("block/oklo_sandstone_matrix", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksyyyyyyyyyyyyyk",
        "ksyysggssyyssysk",
        "ksysggggsyyssysk",
        "ksyyssggssyggysk",
        "ksyyyyyyssggggyk",
        "ksbbbbbbsyyggysk",
        "ksbbbbbbssyyyyyk",
        "ksyyggyyyyyyyyyk",
        "ksyggggssyyssysk",
        "ksyyggssyyggsysk",
        "ksyyyyyyyggggysk",
        "ksyyyyyyyyyyyyyk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "451a03", "s": "d97706", "y": "f59e0b", "g": "22c55e", "b": "38bdf8"})
    # 4. 1:1 CP-1 AGOT Nuclear Graphite Brick (block)
    sprite("block/cp1_graphite_brick", [
        "kkkkkkkkkkkkkkkk",
        "kggggggkgggggggk",
        "kgddddgkggddddgk",
        "kgdyydgkggdyydgk",
        "kgddddgkggddddgk",
        "kggggggkgggggggk",
        "kkkkkkkkkkkkkkkk",
        "kgggkgggggggkggk",
        "kgdgkgdddddgkgdk",
        "kgdgkgdrrrdgkgdk",
        "kgdgkgdddddgkgdk",
        "kgggkgggggggkggk",
        "kkkkkkkkkkkkkkkk",
        "kggggggkgggggggk",
        "kgddddgkggddddgk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "020617", "g": "334155", "d": "1e293b", "y": "94a3b8", "r": "ef4444"})
    # 5. 1:1 5 MV AMS 90-Degree Magnet Yoke (block)
    sprite("block/ams_magnet_yoke", [
        "kkkkkkkkkkkkkkkk",
        "kooooooooooooook",
        "koyyyyyyyyyyyyok",
        "koyddddddddddyok",
        "koydccccccccdyok",
        "koydcddddddcdoek",
        "koydcddddddcdoek",
        "koydcddddddcdoek",
        "koydcddddddcdoek",
        "koydcddddddcdoek",
        "koydcddddddcdoek",
        "koydccccccccdyok",
        "koyddddddddddyok",
        "koyyyyyyyyyyyyok",
        "kooooooooooooook",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "o": "ea580c", "y": "f59e0b", "d": "1e293b", "c": "38bdf8", "e": "ea580c"})
    # 6-7. Oklo Natural Reactor Console (side + top)
    sprite("block/oklo_natural_reactor_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdggggggbbdddsk",
        "ksdgddddgbbdddsk",
        "ksdgdyydgbbdddsk",
        "ksdgddddgbbdddsk",
        "ksdggggggbbdddsk",
        "ksddddddddddddsk",
        "ksyyyyyyyyyyyyyk",
        "ksdggddbbddyyysk",
        "ksdggddbbddyyysk",
        "ksddddddddddddsk",
        "ksyyyyyyyyyyyyyk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "1c1917", "s": "d97706", "d": "060d19", "g": "22c55e", "b": "38bdf8", "y": "facc15"})
    sprite("block/oklo_natural_reactor_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksyyyyyyyyyyyyyk",
        "ksyddddddddddysk",
        "ksydggggggggdysk",
        "ksydgbbbbbbgdysk",
        "ksydgbyyyybgdysk",
        "ksydgbyyyybgdysk",
        "ksydgbyyyybgdysk",
        "ksydgbyyyybgdysk",
        "ksydgbbbbbbgdysk",
        "ksydggggggggdysk",
        "ksyddddddddddysk",
        "ksyyyyyyyyyyyyyk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "1c1917", "s": "d97706", "y": "f59e0b", "d": "060d19", "g": "22c55e", "b": "38bdf8"})
    # 8-9. Chicago Pile-1 Console (side + top)
    sprite("block/cp1_historic_pile_console", [
        "kkkkkkkkkkkkkkkk",
        "kggggggggggggggk",
        "kgddddddddddddgk",
        "kgdccccccccdddgk",
        "kgdcdddcdddcddgk",
        "kgdcddccdddcddgk",
        "kgdccccddddcddgk",
        "kgddddddddddddgk",
        "kggggggggggggggk",
        "kgdrrddggddyyygk",
        "kgdrrddggddyyygk",
        "kgddddddddddddgk",
        "kgdrrrrrrrrrrdgk",
        "kgddddddddddddgk",
        "kggggggggggggggk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "020617", "g": "475569", "d": "0f172a", "c": "34d399", "r": "ef4444", "y": "facc15"})
    sprite("block/cp1_historic_pile_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kggggggggggggggk",
        "kgddddddddddddgk",
        "kgdssssssssssdgk",
        "kgdsddddddddsdgk",
        "kgdsdrrrrrrdsdgk",
        "kgdsdrccccrdsdgk",
        "kgdsdrccccrdsdgk",
        "kgdsdrccccrdsdgk",
        "kgdsdrccccrdsdgk",
        "kgdsdrrrrrrdsdgk",
        "kgdsddddddddsdgk",
        "kgdssssssssssdgk",
        "kgddddddddddddgk",
        "kggggggggggggggk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "020617", "g": "475569", "d": "0f172a", "s": "94a3b8", "r": "ef4444", "c": "34d399"})
    # 10-11. 5 MV Tandem AMS Spectrometer Console (side + top)
    sprite("block/ams_spectrometer_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdccccccoodddsk",
        "ksdccccccoodddsk",
        "ksdddddddoooddsk",
        "ksdddddddoooddsk",
        "ksdddddddggdddsk",
        "ksdddddddggdddsk",
        "ksoooooooooooosk",
        "ksdggddccddyyysk",
        "ksdggddccddyyysk",
        "ksddddddddddddsk",
        "ksoooooooooooosk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "d": "060d19", "c": "38bdf8", "o": "f59e0b", "g": "34d399", "y": "a855f7"})
    sprite("block/ams_spectrometer_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksoooooooooooosk",
        "ksoddddddddddosk",
        "ksodccccccccdosk",
        "ksodcddddddcdosk",
        "ksodcdggggcdcosk",
        "ksodcdggggcdcosk",
        "ksodcdggggcdcosk",
        "ksodcdggggcdcosk",
        "ksodcddddddcdosk",
        "ksodccccccccdosk",
        "ksoddddddddddosk",
        "ksoooooooooooosk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "o": "f59e0b", "d": "060d19", "c": "38bdf8", "g": "34d399"})


def precision_wp127():
    """17.0.0 Precision Quantum Frontier (11 crisp 16x16 textures)."""
    # 1. Portable Neutron-Spin Compass (item)
    sprite("item/neutron_spin_compass", [
        "................",
        "....kkkkkkkk....",
        "...kssssssssk...",
        "..ksddddddddsk..",
        "..ksdccccccdsk..",
        "..ksdcdddrcdsk..",
        "..ksdcddrrddsk..",
        "..ksdcdyyrddsk..",
        "..ksdddyyccdsk..",
        "..ksddyyddcdsk..",
        "..ksdccccccdsk..",
        "..ksddddddddsk..",
        "...kssssssssk...",
        "....kkkkkkkk....",
        "................",
        "................",
    ], {"k": "0f172a", "s": "cbd5e1", "d": "060d19", "c": "38bdf8", "r": "ef4444", "y": "facc15"})
    # 2. Ni-58 / Ti Supermirror Wafer (item)
    sprite("item/ni58_supermirror_wafer", [
        "................",
        "....kkkkkkkk....",
        "...kcccccccck...",
        "..kcwwwwwwwwck..",
        "..kcwbbbbbbwck..",
        "..kcwbccccbwck..",
        "..kcwbcwwcbwck..",
        "..kcwbcwwcbwck..",
        "..kcwbccccbwck..",
        "..kcwbbbbbbwck..",
        "..kcwwwwwwwwck..",
        "...kcccccccck...",
        "....kkkkkkkk....",
        "................",
        "................",
        "................",
    ], {"k": "0f172a", "c": "38bdf8", "w": "e0f2fe", "b": "0369a1"})
    # 3. 1:1 Cold-Neutron Ni-58 Supermirror Guide (block)
    sprite("block/neutron_supermirror_guide", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksccccccccccccsk",
        "kscddddddddddcsK".lower(),
        "kscdwwwwwwwwdcsk",
        "kscdwbbbbbbwdcsk",
        "kscdwbggggbwdcsk",
        "kscdwbggggbwdcsk",
        "kscdwbggggbwdcsk",
        "kscdwbggggbwdcsk",
        "kscdwbbbbbbwdcsk",
        "kscdwwwwwwwwdcsk",
        "kscddddddddddcsk",
        "ksccccccccccccsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "c": "38bdf8", "d": "060d19", "w": "bae6fd", "b": "0284c7", "g": "34d399"})
    # 4. 1:1 Halbach UCN Magnetic Trap Coil (block)
    sprite("block/ucn_magnetic_trap_coil", [
        "kkkkkkkkkkkkkkkk",
        "kppppppppppppppk",
        "kpddddddddddddpk",
        "kpdyyyyyyyyyydpk",
        "kpdydccccccdydpk",
        "kpdydcddddcdydpk",
        "kpdydcdppdcdydpk",
        "kpdydcdppdcdydpk",
        "kpdydcdppdcdydpk",
        "kpdydcdppdcdydpk",
        "kpdydcddddcdydpk",
        "kpdydccccccdydpk",
        "kpdyyyyyyyyyydpk",
        "kpddddddddddddpk",
        "kppppppppppppppk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "p": "a855f7", "d": "1e1b4b", "y": "f59e0b", "c": "38bdf8"})
    # 5. 1:1 Muon g-2 Superconducting Storage Magnet (block)
    sprite("block/muon_storage_magnet", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbyyyyyyyyyyyybk",
        "kbyddddddddddybk",
        "kbydccccccccdybk",
        "kbydcddddddcdybk",
        "kbydcdyyyycdcybk",
        "kbydcdyyyycdcybk",
        "kbydcdyyyycdcybk",
        "kbydcdyyyycdcybk",
        "kbydcddddddcdybk",
        "kbydccccccccdybk",
        "kbyddddddddddybk",
        "kbyyyyyyyyyyyybk",
        "kbbbbbbbbbbbbbbk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "1d4ed8", "y": "facc15", "d": "060d19", "c": "38bdf8"})
    # 6-7. Cold-Neutron SANS Diffractometer Console (side + top)
    sprite("block/neutron_diffractometer_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdccggggggccdsk",
        "ksdcgddddddgcdsk",
        "ksdcgdccccdgcdsk",
        "ksdcgddddddgcdsk",
        "ksdccggggggccdsk",
        "ksddddddddddddsk",
        "ksccccccccccccsk",
        "ksdggddccddyyysk",
        "ksdggddccddyyysk",
        "ksddddddddddddsk",
        "ksccccccccccccsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "d": "060d19", "c": "38bdf8", "g": "34d399", "y": "facc15"})
    sprite("block/neutron_diffractometer_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksccccccccccccsk",
        "kscddddddddddcsk",
        "kscdggggggggdcsk",
        "kscdgddddddgdcsk",
        "kscdgdccccdgdcsk",
        "kscdgdccccdgdcsk",
        "kscdgdccccdgdcsk",
        "kscdgdccccdgdcsk",
        "kscdgddddddgdcsk",
        "kscdggggggggdcsk",
        "kscddddddddddcsk",
        "ksccccccccccccsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "c": "38bdf8", "d": "060d19", "g": "34d399"})
    # 8-9. UCN Magnetic Bottle Console (side + top)
    sprite("block/ucn_lifetime_bottle_console", [
        "kkkkkkkkkkkkkkkk",
        "kppppppppppppppk",
        "kpddddddddddddpk",
        "kpdccppppppccdpk",
        "kpdcddddddddcdpk",
        "kpdcdccccccdcdpk",
        "kpdcddddddddcdpk",
        "kpdccppppppccdpk",
        "kpddddddddddddpk",
        "kppppppppppppppk",
        "kpdyyddccddggdpk",
        "kpdyyddccddggdpk",
        "kpddddddddddddpk",
        "kppppppppppppppk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "p": "a855f7", "s": "94a3b8", "d": "060d19", "c": "38bdf8", "y": "f59e0b", "g": "34d399"})
    sprite("block/ucn_lifetime_bottle_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "kppppppppppppppk",
        "kpddddddddddddpk",
        "kpdcccccccccdppk",
        "kpdcddddddddcdpk",
        "kpdcdppppppdcdpk",
        "kpdcdppppppdcdpk",
        "kpdcdppppppdcdpk",
        "kpdcdppppppdcdpk",
        "kpdcddddddddcdpk",
        "kpdcccccccccdppk",
        "kpddddddddddddpk",
        "kppppppppppppppk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "p": "a855f7", "d": "060d19", "c": "38bdf8"})
    # 10-11. Muon g-2 Magic Storage Ring Console (side + top)
    sprite("block/muon_g2_ring_console", [
        "kkkkkkkkkkkkkkkk",
        "kbbbbbbbbbbbbbbk",
        "kbddddddddddddbk",
        "kbdyyddyyddyyybk",
        "kbddyyddyyddydbk",
        "kbdddyyddyydddbk",
        "kbddddyyddyyddbk",
        "kbddddddddddddbk",
        "kbyyyyyyyyyyyybk",
        "kbdccddyyddggdbk",
        "kbdccddyyddggdbk",
        "kbddddddddddddbk",
        "kbyyyyyyyyyyyybk",
        "kbbbbbbbbbbbbbbk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "b": "1d4ed8", "s": "94a3b8", "d": "060d19", "y": "facc15", "c": "38bdf8", "g": "34d399"})
    sprite("block/muon_g2_ring_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "kbbbbbbbbbbbbbbk",
        "kbddddddddddddbk",
        "kbdyyyyyyyyyydbk",
        "kbdyddddddddydbk",
        "kbdydccccccdydbk",
        "kbdydccccccdydbk",
        "kbdydccccccdydbk",
        "kbdydccccccdydbk",
        "kbdyddddddddydbk",
        "kbdyyyyyyyyyydbk",
        "kbddddddddddddbk",
        "kbbbbbbbbbbbbbbk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "b": "1d4ed8", "d": "060d19", "y": "facc15", "c": "38bdf8"})


def cosmos_wp134():
    """18.0.0 Cosmos, Antimatter & Multimessenger Astrophysics (11 crisp 16x16 textures)."""
    # 1. Magnetic Penning Antimatter Containment Flask (item)
    sprite("item/antimatter_containment_flask", [
        "................",
        ".....kkkkkk.....",
        "....kssssssk....",
        "....kcccccck....",
        "...kcddddddcK...".lower(),
        "...kcdppppdck...",
        "...kcdprrpdck...",
        "...kcdprrpdck...",
        "...kcdppppdck...",
        "...kcddddddck...",
        "...kcccccccck...",
        "....kssssssk....",
        "....kssssssk....",
        ".....kkkkkk.....",
        "................",
        "................",
    ], {"k": "0f172a", "s": "94a3b8", "c": "38bdf8", "d": "060d19", "p": "a855f7", "r": "f43f5e"})
    # 2. r-Process Kilonova Gold-Platinum Ingot (item)
    sprite("item/rprocess_kilonova_ingot", [
        "................",
        "................",
        "....kkkkkkkk....",
        "...kyyyyyyyyk...",
        "..kywwyyyywwyk..",
        "..kywpyyyypwyk..",
        "..kyyyyyyyyyyk..",
        "..koyyywwyyyok..",
        "..kooyyyyyyook..",
        "..koooooooooook."[:16],
        "...kkkkkkkkkk...",
        "................",
        "................",
        "................",
        "................",
        "................",
    ], {"k": "451a03", "y": "facc15", "w": "fef9c3", "p": "c084fc", "o": "d97706"})
    # 3. 1:1 CERN AD/ELENA Antiproton Decelerator Ring (block)
    sprite("block/antiproton_decelerator_ring", [
        "kkkkkkkkkkkkkkkk",
        "krrrrrrrrrrrrrrk",
        "krddddddddddddrk",
        "krdsccccccccsdrk",
        "krdsddddddddsdrk",
        "krdsdrrrrrrdsdrk",
        "krdsdrppppdrsdrk",
        "krdsdrppppdrsdrk",
        "krdsdrppppdrsdrk",
        "krdsdrppppdrsdrk",
        "krdsdrrrrrrdsdrk",
        "krdsddddddddsdrk",
        "krdsccccccccsdrk",
        "krddddddddddddrk",
        "krrrrrrrrrrrrrrk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "r": "e11d48", "d": "060d19", "s": "94a3b8", "c": "38bdf8", "p": "a855f7"})
    # 4. 1:1 LIGO Vacuum Beam Tube (block)
    sprite("block/ligo_vacuum_beam_tube", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdsssssssssssdk",
        "ksdsddddddddsdsk",
        "ksdsccccccccsdsk",
        "ksdswwwwwwwwsdsk",
        "ksdsccccccccsdsk",
        "ksdsddddddddsdsk",
        "ksdsssssssssssdk",
        "ksddddddddddddsk",
        "ksdccccddddddcck",
        "ksddddddddddddsk",
        "ksyyyyyyyyyyyyyk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "d": "0f172a", "c": "38bdf8", "w": "e0f2fe", "y": "f59e0b"})
    # 5. 1:1 Borexino Ultra-Pure Liquid-Scintillator Dome (translucent glass-like block)
    sprite("block/borexino_scintillator_dome", [
        "yyyyyyyyyyyyyyyy",
        "yccccccccccccccy",
        "yc............cy",
        "yc..yy....yy..cy",
        "yc.ywwy..ywwy.cy",
        "yc..yy....yy..cy",
        "yc............cy",
        "yc.....ww.....cy",
        "yc.....ww.....cy",
        "yc............cy",
        "yc..yy....yy..cy",
        "yc.ywwy..ywwy.cy",
        "yc..yy....yy..cy",
        "yc............cy",
        "yccccccccccccccy",
        "yyyyyyyyyyyyyyyy",
    ], {"y": "f59e0b", "c": "38bdf8", "w": "fef08a"})
    # 6-7. CERN ALPHA-g Antimatter Console (side + top)
    sprite("block/antimatter_trap_console", [
        "kkkkkkkkkkkkkkkk",
        "krrrrrrrrrrrrrrk",
        "krddddddddddddrk",
        "krdcccddrrddccrk",
        "krdcdddrdddrddrk",
        "krdcdddrrrrdddrk",
        "krdcdddrdddrddrk",
        "krdcccddrrddccrk",
        "krddddddddddddrk",
        "krrrrrrrrrrrrrrk",
        "krdppddccddrrdrk",
        "krdppddccddrrdrk",
        "krddddddddddddrk",
        "krrrrrrrrrrrrrrk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "r": "e11d48", "s": "94a3b8", "d": "060d19", "c": "38bdf8", "p": "a855f7"})
    sprite("block/antimatter_trap_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "krrrrrrrrrrrrrrk",
        "krddddddddddddrk",
        "krdppppppppppdrk",
        "krdpddddddddpdrk",
        "krdpdccccccdpdrk",
        "krdpdccccccdpdrk",
        "krdpdccccccdpdrk",
        "krdpdccccccdpdrk",
        "krdpddddddddpdrk",
        "krdppppppppppdrk",
        "krddddddddddddrk",
        "krrrrrrrrrrrrrrk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "r": "e11d48", "d": "060d19", "p": "a855f7", "c": "38bdf8"})
    # 8-9. LIGO GW170817 Kilonova Console (side + top)
    sprite("block/gw_kilonova_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdcccddddyyydsk",
        "ksddddccddyyydsk",
        "ksddddddccyyydsk",
        "ksddddccddyyydsk",
        "ksdcccddddyyydsk",
        "ksddddddddddddsk",
        "ksccccccccccccsk",
        "ksdyyddccddppdsk",
        "ksdyyddccddppdsk",
        "ksddddddddddddsk",
        "ksccccccccccccsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "d": "060d19", "c": "38bdf8", "y": "facc15", "p": "a855f7"})
    sprite("block/gw_kilonova_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksccccccccccccsk",
        "kscddddddddddcsk",
        "kscdyyyyyyyydcsk",
        "kscdyddddddydcsk",
        "kscdydccccdydcsk",
        "kscdydccccdydcsk",
        "kscdydccccdydcsk",
        "kscdydccccdydcsk",
        "kscdyddddddydcsk",
        "kscdyyyyyyyydcsk",
        "kscddddddddddcsk",
        "ksccccccccccccsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "94a3b8", "c": "38bdf8", "d": "060d19", "y": "facc15"})
    # 10-11. Borexino Solar Core Console (side + top)
    sprite("block/solar_core_console", [
        "kkkkkkkkkkkkkkkk",
        "koyyyyyyyyyyyyok",
        "koddddddddddddkk",
        "kodyyyyyyyyyydok",
        "kodywwwwwwwwydok",
        "kodywccccccwydok",
        "kodywwwwwwwwydok",
        "kodyyyyyyyyyydok",
        "koddddddddddddok",
        "koyyyyyyyyyyyyok",
        "kodggddyyddccdok",
        "kodggddyyddccdok",
        "koddddddddddddok",
        "koyyyyyyyyyyyyok",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "1c1917", "o": "ea580c", "y": "facc15", "w": "fef08a", "s": "94a3b8", "d": "060d19", "c": "38bdf8", "g": "34d399"})
    sprite("block/solar_core_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "koyyyyyyyyyyyyok",
        "koddddddddddddok",
        "kodyyyyyyyyyydok",
        "kodyddddddddydok",
        "kodydwwwwwwdydok",
        "kodydwwwwwwdydok",
        "kodydwwwwwwdydok",
        "kodydwwwwwwdydok",
        "kodyddddddddydok",
        "kodyyyyyyyyyydok",
        "koddddddddddddok",
        "koyyyyyyyyyyyyok",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "1c1917", "s": "94a3b8", "o": "ea580c", "y": "facc15", "w": "fef08a", "d": "060d19"})


def engfrontier_wp146():
    """19.0.0 Nuclear Engineering Frontier Hall (11 crisp 16x16 textures)."""
    # 1. Digital ALARA Wristwatch Dosimeter (item)
    sprite("item/rad_dosimeter_watch", [
        "................",
        "......kkkk......",
        "......kssk......",
        ".....kssssk.....",
        "....kkkkkkkk....",
        "...kddddddddk...",
        "...kdccccccdk...",
        "...kdcggygcdk...",
        "...kdcgddgcdk...",
        "...kdccccccdk...",
        "...kddddddddk...",
        "....kkkkkkkk....",
        ".....kssssk.....",
        "......kssk......",
        "......kkkk......",
        "................",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "c": "38bdf8", "g": "22c55e", "y": "facc15"})
    # 2. 99.99% 7Li-Enriched FLiBe Molten Salt (item)
    sprite("item/flibe_enriched_salt", [
        "................",
        "................",
        "......kkkk......",
        ".....kggggk.....",
        "....kgwwwwgk....",
        "...kggllllggk...",
        "...kglwwwwlgk...",
        "..kgglgggglggk..",
        "..kgglgggglggk..",
        "...kgllllllgk...",
        "...kggggggggk...",
        "....kddddddk....",
        ".....kkkkkk.....",
        "................",
        "................",
        "................",
    ], {"k": "0f172a", "g": "22c55e", "l": "86efac", "w": "ecfdf5", "d": "15803d"})
    # 3. 1:1 Cyclotron Borated Self-Shielding Bunker Wall (block)
    sprite("block/cyclotron_self_shield_wall", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "kssccccccccccssk",
        "kscbbbbbbbbbbcsk",
        "kscbssssssssbcsk",
        "kscbsyyssyybscsk",
        "kscbsyyssyybscsk",
        "kscbssssssssbcsk",
        "kscbssssssssbcsk",
        "kscbsccssccbscsk",
        "kscbsccssccbscsk",
        "kscbssssssssbcsk",
        "kscbbbbbbbbbbcsk",
        "kssccccccccccssk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "1e293b", "s": "64748b", "b": "334155", "c": "38bdf8", "y": "facc15"})
    # 4. 1:1 Hastelloy-N Molten-Salt Chemistry Vessel (block)
    sprite("block/hastelloy_salt_vessel", [
        "kkkkkkkkkkkkkkkk",
        "kmmmmmmmmmmmmmmk",
        "kmddddddddddddmk",
        "kmdggggggggggdmk",
        "kmdgllllllllgdmk",
        "kmdglmmmmmmlgdmk",
        "kmdglmwwwwmlgdmk",
        "kmdglmwwwwmlgdmk",
        "kmdglmmmmmmlgdmk",
        "kmdgllllllllgdmk",
        "kmdggggggggggdmk",
        "kmddddddddddddmk",
        "kmmssmmmmmmssmmk",
        "kmmssmmmmmmssmmk",
        "kmmmmmmmmmmmmmmk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "m": "475569", "s": "94a3b8", "d": "1e293b", "g": "16a34a", "l": "4ade80", "w": "e0f2fe"})
    # 5. 1:1 ITER Tungsten-184 Monoblock Divertor Armor (block)
    sprite("block/tungsten_monoblock_tile", [
        "kkkkkkkkkkkkkkkk",
        "ktttkttttttktttk",
        "ktttkttttttktttk",
        "ktttkttttttktttk",
        "kcccccccccccccck",
        "ktttkttttttktttk",
        "ktttkttttttktttk",
        "ktttkttwwttktttk",
        "ktttkttwwttktttk",
        "ktttkttttttktttk",
        "ktttkttttttktttk",
        "kcccccccccccccck",
        "ktttkttttttktttk",
        "ktttkttttttktttk",
        "ktttkttttttktttk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "t": "334155", "c": "b45309", "w": "38bdf8"})
    # 6-7. 18 MeV H- Medical Cyclotron Console (front + top)
    sprite("block/medical_cyclotron_vault_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksddccccccccddsk",
        "ksdcddddddddcdsk",
        "ksdcdppppppdcdsk",
        "ksdcdpccccpdcdsk",
        "ksdcdppppppdcdsk",
        "ksdcddddddddcdsk",
        "ksddccccccccddsk",
        "ksddddddddddddsk",
        "kssggssyyssrrssk",
        "kssggssyyssrrssk",
        "kssssssssssssssk",
        "kssddddddddddssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "64748b", "d": "06101c", "c": "38bdf8", "p": "a855f7", "g": "22c55e", "y": "facc15", "r": "ef4444"})
    sprite("block/medical_cyclotron_vault_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdccccccccccdsk",
        "ksdcddddddddcdsk",
        "ksdcdppppppdcdsk",
        "ksdcdpddddpdcdsk",
        "ksdcdpdccdpdcdsk",
        "ksdcdpdccdpdcdsk",
        "ksdcdpddddpdcdsk",
        "ksdcdppppppdcdsk",
        "ksdcddddddddcdsk",
        "ksdccccccccccdsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "64748b", "d": "06101c", "c": "38bdf8", "p": "a855f7"})
    # 8-9. Thorium FLiBe Molten-Salt Chemistry Console (front + top)
    sprite("block/msr_chemistry_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksddggggggggddsk",
        "ksdgddwwwwddgdsk",
        "ksdgdgllllgdgdsk",
        "ksdgdglgglgdgdsk",
        "ksdgdgllllgdgdsk",
        "ksdgddwwwwddgdsk",
        "ksddggggggggddsk",
        "ksddddddddddddsk",
        "kssggssccssyyssk",
        "kssggssccssyyssk",
        "kssssssssssssssk",
        "kssddddddddddssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "g": "22c55e", "l": "86efac", "w": "e0f2fe", "c": "38bdf8", "y": "facc15"})
    sprite("block/msr_chemistry_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdggggggggggdsk",
        "ksdgddddddddgdsk",
        "ksdgdlllllldgdsk",
        "ksdgdlwwwwldgdsk",
        "ksdgdlwggwldgdsk",
        "ksdgdlwggwldgdsk",
        "ksdgdlwwwwldgdsk",
        "ksdgdlllllldgdsk",
        "ksdgddddddddgdsk",
        "ksdggggggggggdsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "g": "22c55e", "l": "86efac", "w": "e0f2fe"})
    # 10-11. Tokamak W-184 Divertor Detachment Console (front + top)
    sprite("block/divertor_plasma_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksddoorrrrooddsk",
        "ksdooccccccoodsk",
        "ksdoccwwwwccodsk",
        "ksdocwccccwcodsk",
        "ksdoccwwwwccodsk",
        "ksddttttttttddsk",
        "ksddttttttttddsk",
        "ksddddddddddddsk",
        "kssccssggssoossk",
        "kssccssggssoossk",
        "kssssssssssssssk",
        "kssddddddddddssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "334155", "d": "06101c", "o": "f97316", "r": "ef4444", "c": "38bdf8", "w": "e0f2fe", "t": "64748b", "g": "22c55e"})
    sprite("block/divertor_plasma_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdttttttttttdsk",
        "ksdtcccccccctdsk",
        "ksdtcwwwwwwctdsk",
        "ksdtcwrrrwwctdsk",
        "ksdtcwroorwctdsk",
        "ksdtcwroorwctdsk",
        "ksdtcwrrrwwctdsk",
        "ksdtcwwwwwwctdsk",
        "ksdtcccccccctdsk",
        "ksdttttttttttdsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "334155", "d": "06101c", "t": "64748b", "c": "38bdf8", "w": "e0f2fe", "r": "ef4444", "o": "f97316"})


def grand20_wp152():
    """20.0.0 Grand Sanctuary (11 crisp 16x16 textures)."""
    # 1. Nuclear Facility Diagnostics Survey Tablet (item)
    sprite("item/radiation_survey_tablet", [
        "................",
        "..kkkkkkkkkkkk..",
        ".kssssssssssssk.",
        ".ksddddddddddsk.",
        ".ksdccccccccdsk.",
        ".ksdcddggddcdsk.",
        ".ksdcdgyygdcdsk.",
        ".ksdcddggddcdsk.",
        ".ksdccccccccdsk.",
        ".ksddyyddccddsk.",
        ".ksddddddddddsk.",
        ".kssccssggssysk.",
        ".kssssssssssssk.",
        "..kkkkkkkkkkkk..",
        "................",
        "................",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "c": "38bdf8", "g": "22c55e", "y": "facc15"})
    # 2. 88% Enriched Ge-76 Ultra-Low-Background Boule (item)
    sprite("item/enriched_ge76_boule", [
        "................",
        ".....kkkkkk.....",
        "....kssssssk....",
        "...kssyyyyssk...",
        "...ksyywwyysk...",
        "...ksywwwwysk...",
        "...ksywwwwysk...",
        "...ksywwwwysk...",
        "...ksyywwyysk...",
        "...kssyyyyssk...",
        "...kssssssssk...",
        "....kddddddk....",
        ".....kkkkkk.....",
        "................",
        "................",
        "................",
    ], {"k": "0f172a", "s": "94a3b8", "d": "334155", "y": "facc15", "w": "fef08a"})
    # 3. 1:1 LEGEND/CDEX Ge-76 Liquid-Argon Cryostat Wall (block)
    sprite("block/enriched_ge76_cryostat", [
        "kkkkkkkkkkkkkkkk",
        "kcccccccccccccck",
        "kcddddddddddddck",
        "kcdssssssssssdck",
        "kcdsccccccccsdck",
        "kcdscyyyyyycsdck",
        "kcdscywwwwycsdck",
        "kcdscywwwwycsdck",
        "kcdscyyyyyycsdck",
        "kcdsccccccccsdck",
        "kcdssssssssssdck",
        "kcddddddddddddck",
        "kcccccccccccccck",
        "kssccccccccccssk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "c": "38bdf8", "d": "06101c", "s": "94a3b8", "y": "facc15", "w": "fef08a"})
    # 4. 1:1 Deep-Space NEP Xenon Hall/Ion Thruster Ring (block)
    sprite("block/xenon_hall_thruster_ring", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksddccccccccddsk",
        "ksdccwwwwwwccdsk",
        "ksdcwddddddwcdsk",
        "ksdcwdppppdwcdsk",
        "ksdcwdppppdwcdsk",
        "ksdcwddddddwcdsk",
        "ksdccwwwwwwccdsk",
        "ksddccccccccddsk",
        "ksddddddddddddsk",
        "kssyyssssssyyssk",
        "kssyyssssssyyssk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "c": "38bdf8", "w": "e0f2fe", "p": "a855f7", "y": "facc15"})
    # 5. 1:1 ITER 20 K Shattered-Pellet Gun Wall (block)
    sprite("block/shattered_pellet_gun_wall", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdwwwwwwwwwwdsk",
        "ksdwccccccccwdsk",
        "ksdwcdwddwdcwdsk",
        "ksdwcdwwwwdcwdsk",
        "ksdwcdwddwdcwdsk",
        "ksdwccccccccwdsk",
        "ksdwwwwwwwwwwdsk",
        "ksddddddddddddsk",
        "kssoossssssoossk",
        "kssoossssssoossk",
        "kssssssssssssssk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "334155", "d": "06101c", "w": "e0f2fe", "c": "38bdf8", "o": "f97316"})
    # 6-7. LEGEND-1000 0vbb Console (front + top)
    sprite("block/double_beta_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdccccccccccdsk",
        "ksdcdddyydddcdsk",
        "ksdcddyyyyddcdsk",
        "ksdcddyyyyddcdsk",
        "ksdcdddyydddcdsk",
        "ksdccccccccccdsk",
        "ksddddddddddddsk",
        "ksddccddyyddggsk",
        "kssggssyyssccssk",
        "kssggssyyssccssk",
        "kssssssssssssssk",
        "kssddddddddddssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "64748b", "d": "06101c", "c": "38bdf8", "y": "facc15", "g": "22c55e"})
    sprite("block/double_beta_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdccccccccccdsk",
        "ksdcddddddddcdsk",
        "ksdcddyyyyddcdsk",
        "ksdcdywwwwydcdsk",
        "ksdcdywyywydcdsk",
        "ksdcdywyywydcdsk",
        "ksdcdywwwwydcdsk",
        "ksdcddyyyyddcdsk",
        "ksdcddddddddcdsk",
        "ksdccccccccccdsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "64748b", "d": "06101c", "c": "38bdf8", "y": "facc15", "w": "fef08a"})
    # 8-9. 1 MWe Deep-Space NEP Ion Console (front + top)
    sprite("block/nep_thruster_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksddccccccccddsk",
        "ksdcwwwwwwwwcdsk",
        "ksdcwppppppwcdsk",
        "ksdcwpwwwwpwcdsk",
        "ksdcwppppppwcdsk",
        "ksdcwwwwwwwwcdsk",
        "ksddccccccccddsk",
        "ksddddddddddddsk",
        "kssccssyyssggssk",
        "kssccssyyssggssk",
        "kssssssssssssssk",
        "kssddddddddddssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "c": "38bdf8", "w": "e0f2fe", "p": "a855f7", "y": "facc15", "g": "22c55e"})
    sprite("block/nep_thruster_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdccccccccccdsk",
        "ksdcwwwwwwwwcdsk",
        "ksdcwddddddwcdsk",
        "ksdcwdppppdwcdsk",
        "ksdcwdpwwpdwcdsk",
        "ksdcwdpwwpdwcdsk",
        "ksdcwdppppdwcdsk",
        "ksdcwddddddwcdsk",
        "ksdcwwwwwwwwcdsk",
        "ksdccccccccccdsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "c": "38bdf8", "w": "e0f2fe", "p": "a855f7"})
    # 10-11. ITER 20 K SPI Disruption Console (front + top)
    sprite("block/disruption_spi_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdwwwwwwwwwwdsk",
        "ksdwccwwwwccwdsk",
        "ksdwcwggggwcwdsk",
        "ksdwcwggggwcwdsk",
        "ksdwccwwwwccwdsk",
        "ksdwwwwwwwwwwdsk",
        "ksddddddddddddsk",
        "ksddrrddooddggsk",
        "kssggssccssrrssk",
        "kssggssccssrrssk",
        "kssssssssssssssk",
        "kssddddddddddssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "334155", "d": "06101c", "w": "e0f2fe", "c": "38bdf8", "g": "22c55e", "o": "f97316", "r": "ef4444"})
    sprite("block/disruption_spi_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdwwwwwwwwwwdsk",
        "ksdwccccccccwdsk",
        "ksdwcdggggdcwdsk",
        "ksdwcdgwwgdcwdsk",
        "ksdwcdgwwgdcwdsk",
        "ksdwcdgwwgdcwdsk",
        "ksdwcdgwwgdcwdsk",
        "ksdwcdggggdcwdsk",
        "ksdwccccccccwdsk",
        "ksdwwwwwwwwwwdsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "334155", "d": "06101c", "w": "e0f2fe", "c": "38bdf8", "g": "22c55e"})


def quantumbio_wp158():
    """21.0.0 Quantum & Bio-Nuclear Frontiers (11 crisp 16x16 textures)."""
    # 1. 5-Gauss Superconducting Stray-Field Magnetometer Wand (item)
    sprite("item/gauss_magnetometer_wand", [
        "................",
        ".........kkkk...",
        "........kccrrk..",
        ".......kcwwwcrk.",
        ".......kcwwwcrk.",
        "........kccrrk..",
        ".......kssssk...",
        "......ksddsk....",
        ".....ksggsk.....",
        "....ksddsk......",
        "...kssssk.......",
        "..kddddk........",
        "..kssdk.........",
        "...kkk..........",
        "................",
        "................",
    ], {"k": "0f172a", "c": "38bdf8", "r": "ef4444", "w": "f8fafc", "s": "64748b", "d": "1e293b", "g": "22c55e"})
    # 2. Th-229 Doped CaF2 VUV Nuclear Clock Crystal (item)
    sprite("item/th229_caf2_crystal", [
        "................",
        "......kkkk......",
        ".....kppppk.....",
        "....kpwwwwpk....",
        "...kppyyyyppk...",
        "...kpywwwwypk...",
        "..kppywppwyppk..",
        "..kppywppwyppk..",
        "...kpywwwwypk...",
        "...kppyyyyppk...",
        "....kpwwwwpk....",
        ".....kppppk.....",
        "......kkkk......",
        "................",
        "................",
        "................",
    ], {"k": "0f172a", "p": "a855f7", "w": "f8fafc", "y": "facc15"})
    # 3. 1:1 3.0 T Superconducting MRI Magnet Bore (block)
    sprite("block/superconducting_mri_bore", [
        "kkkkkkkkkkkkkkkk",
        "kwwwwwwwwwwwwwwk",
        "kwsssssssssssswk",
        "kwsccccccccccswk",
        "kwscwwwwwwwwcswk",
        "kwscwddddddwcswk",
        "kwscwdccccdwcswk",
        "kwscwdccccdwcswk",
        "kwscwddddddwcswk",
        "kwscwwwwwwwwcswk",
        "kwsccccccccccswk",
        "kwsssssssssssswk",
        "kwwwwwwwwwwwwwwk",
        "kwwccccccccccwwk",
        "kwwwwwwwwwwwwwwk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "1e293b", "w": "f1f5f9", "s": "cbd5e1", "c": "38bdf8", "d": "0f172a"})
    # 4. 1:1 Heavy-Ion Radiobiology Microbeam Cell Chamber (block)
    sprite("block/microbeam_cell_chamber", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksccccccccccccsk",
        "ksc..........csk",
        "ksc..g....g..csk",
        "ksc...g..g...csk",
        "ksc....gg....csk",
        "ksc...y..y...csk",
        "ksc..g....g..csk",
        "ksc...g..g...csk",
        "ksc....gg....csk",
        "ksc..........csk",
        "ksccccccccccccsk",
        "kssggggggggggssk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "1e293b", "s": "94a3b8", "c": "38bdf8", "g": "22c55e", "y": "facc15"})
    # 5. 1:1 Thorium-229 148.38 nm VUV Optical Clock Cavity (block)
    sprite("block/th229_vuv_cavity_wall", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdppppppppppdsk",
        "ksdpddddddddpdsk",
        "ksdpddyyyyddpdsk",
        "ksdppywwwwyppdsk",
        "ksdppywwwwyppdsk",
        "ksdpddyyyyddpdsk",
        "ksdpddddddddpdsk",
        "ksdppppppppppdsk",
        "ksddddddddddddsk",
        "kssyyssssssyyssk",
        "kssyyssssssyyssk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "p": "a855f7", "y": "facc15", "w": "fef08a"})
    # 6-7. 3.0 T Superconducting MRI / NMR Console (front + top)
    sprite("block/mri_nmr_console", [
        "kkkkkkkkkkkkkkkk",
        "kwwwwwwwwwwwwwwk",
        "kwddddddddddddwk",
        "kwdccccccccccdwk",
        "kwdcdwwwwwwdcdwk",
        "kwdcdwccccwdcdwk",
        "kwdcdwcyycwdcdwk",
        "kwdcdwccccwdcdwk",
        "kwdcdwwwwwwdcdwk",
        "kwdccccccccccdwk",
        "kwddddddddddddwk",
        "kwwggwwccwwyywwk",
        "kwwggwwccwwyywwk",
        "kwwwwwwwwwwwwwwk",
        "kwwddddddddddwwk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "1e293b", "w": "e2e8f0", "d": "06101c", "c": "38bdf8", "y": "facc15", "g": "22c55e"})
    sprite("block/mri_nmr_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kwwwwwwwwwwwwwwk",
        "kwddddddddddddwk",
        "kwdccccccccccdwk",
        "kwdcddddddddcdwk",
        "kwdcdwwwwwwdcdwk",
        "kwdcdwddddwdcdwk",
        "kwdcdwdccdwcdwk".replace("cdwk", "dcdwk"),
        "kwdcdwdccdwcdwk".replace("cdwk", "dcdwk"),
        "kwdcdwddddwdcdwk",
        "kwdcdwwwwwwdcdwk",
        "kwdcddddddddcdwk",
        "kwdccccccccccdwk",
        "kwddddddddddddwk",
        "kwwwwwwwwwwwwwwk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "1e293b", "w": "e2e8f0", "d": "06101c", "c": "38bdf8"})
    # 8-9. Heavy-Ion Radiobiology LET/RBE Console (front + top)
    sprite("block/radiobiology_lab_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdggggggggggdsk",
        "ksdgddccddgggdsk",
        "ksdgdgddggddgdsk",
        "ksdgddyyyyddgdsk",
        "ksdgddggddgdgdsk",
        "ksdggggggggggdsk",
        "ksddddddddddddsk",
        "ksddccddggddrrsk",
        "kssggssccssyyssk",
        "kssggssccssyyssk",
        "kssssssssssssssk",
        "kssddddddddddssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "64748b", "d": "06101c", "g": "22c55e", "c": "38bdf8", "y": "facc15", "r": "ef4444"})
    sprite("block/radiobiology_lab_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdggggggggggdsk",
        "ksdgddddddddgdsk",
        "ksdgddccccddgdsk",
        "ksdgdcddddcdgdsk",
        "ksdgdcdyydcdgdsk",
        "ksdgdcdyydcdgdsk",
        "ksdgdcddddcdgdsk",
        "ksdgddccccddgdsk",
        "ksdgddddddddgdsk",
        "ksdggggggggggdsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "64748b", "d": "06101c", "g": "22c55e", "c": "38bdf8", "y": "facc15"})
    # 10-11. Thorium-229 148.38 nm VUV Nuclear Clock Console (front + top)
    sprite("block/nuclear_clock_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdppppppppppdsk",
        "ksdpddyyyyddpdsk",
        "ksdppywwwwyppdsk",
        "ksdppywwwwyppdsk",
        "ksdpddyyyyddpdsk",
        "ksdppppppppppdsk",
        "ksddddddddddddsk",
        "ksddppddyyddccsk",
        "kssppggssyyccssk",
        "kssppggssyyccssk",
        "kssssssssssssssk",
        "kssddddddddddssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "p": "a855f7", "y": "facc15", "w": "fef08a", "c": "38bdf8", "g": "22c55e"})
    sprite("block/nuclear_clock_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdppppppppppdsk",
        "ksdpddddddddpdsk",
        "ksdpddyyyyddpdsk",
        "ksdpdywwwwydpdsk",
        "ksdpdywppwydpdsk",
        "ksdpdywppwydpdsk",
        "ksdpdywwwwydpdsk",
        "ksdpddyyyyddpdsk",
        "ksdpddddddddpdsk",
        "ksdppppppppppdsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "p": "a855f7", "y": "facc15", "w": "fef08a"})


def civ22_wp164():
    # 22.0.0 Nuclear Civilization & Extreme Frontier Pavilion (11 crisp 16x16 PNGs!)
    # WHO Drinking-Water & Coolant Tritium Quality Tester
    sprite("item/tritium_water_tester", [
        "......kkkk......",
        ".....kcccck.....",
        ".....kcwwck.....",
        "....kksssskk....",
        "...kssddddssk...",
        "...ksdggggdsk...",
        "...ksdgwwgdsk...",
        "...ksdggggdsk...",
        "...kssddddssk...",
        "...kssccycssk...",
        "...kssssssssk...",
        "....kksssskk....",
        ".....kssssk.....",
        ".....kcccck.....",
        "......kkkk......",
        "................",
    ], {"k": "0f172a", "s": "64748b", "d": "082f49", "c": "38bdf8", "g": "22c55e", "y": "facc15", "w": "e0f2fe"})
    # Reactor-Grade 99.75% D2O Heavy-Water Ampoule
    sprite("item/deuterated_water_ampoule", [
        "......kkkk......",
        ".....kggggk.....",
        ".....kgwwgk.....",
        "....kgwwwwgk....",
        "...kgwccccwgk...",
        "...kgccbbccgk...",
        "...kgcbwwbcgk...",
        "...kgccbbccgk...",
        "...kgccccccgk...",
        "...kgccbbccgk...",
        "...kgccccccgk...",
        "....kgccccgk....",
        ".....kggggk.....",
        "......kkkk......",
        "................",
        "................",
    ], {"k": "0f172a", "g": "cbd5e1", "w": "f8fafc", "c": "38bdf8", "b": "0284c7"})
    # 1:1 Girdler-Sulfide H2S/H2O Dual-Temp Exchange Column
    sprite("block/girdler_sulfide_column", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksccccswwsaaaask",
        "kscbbcswwsawwask",
        "ksccccswwsaaaask",
        "kssssssssssssssk",
        "ksccccswwsaaaask",
        "kscbbcswwsawwask",
        "ksccccswwsaaaask",
        "kssssssssssssssk",
        "ksccccswwsaaaask",
        "kscbbcswwsawwask",
        "ksccccswwsaaaask",
        "kssssssssssssssk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "475569", "w": "94a3b8", "c": "38bdf8", "b": "0284c7", "a": "f59e0b"})
    # 1:1 Aneutronic FRC Direct Electrostatic Copper Ring
    sprite("block/frc_direct_converter_ring", [
        "kkkkkkkkkkkkkkkk",
        "kooooooooooooook",
        "kocccccccccccook",
        "kocddddddddddcok",
        "kocdeeeeeeeedcok",
        "kocdewwwwwwedcok",
        "kocdeeeeeeeedcok",
        "kocddddddddddcok",
        "kocddddddddddcok",
        "kocdeeeeeeeedcok",
        "kocdewwwwwwedcok",
        "kocdeeeeeeeedcok",
        "kocddddddddddcok",
        "kocccccccccccook",
        "kooooooooooooook",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "o": "b45309", "c": "f59e0b", "d": "06101c", "e": "34d399", "w": "ecfdf5"})
    # 1:1 12-Effect Nuclear MED Desalination Evaporator
    sprite("block/med_desalination_evaporator", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdccccccccccdsk",
        "ksdcwwwwwwwwcdsk",
        "ksdccccccccccdsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdggggggggggdsk",
        "ksdgwwwwwwwwgdsk",
        "ksdggggggggggdsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "64748b", "d": "082f49", "c": "38bdf8", "g": "22c55e", "w": "e0f2fe"})
    # Heavy-Water Tower Console (side & top)
    sprite("block/heavy_water_tower_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdccddwwddaadsK".lower(),
        "ksdccddggddaadsK".lower(),
        "ksdccddggddaadsK".lower(),
        "ksddddddddddddsk",
        "ksdccccggaaaadsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "ksccssaassggsssk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdccccccccccdsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "c": "38bdf8", "a": "f59e0b", "g": "22c55e", "w": "e0f2fe"})
    sprite("block/heavy_water_tower_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdccccddaaaadsk",
        "ksdcwwcddaawwdsk",
        "ksdccccddaaaadsk",
        "ksddddddddddddsk",
        "ksddddggggddddsk",
        "ksddddgwwgddddsk",
        "ksddddggggddddsk",
        "ksddddddddddddsk",
        "ksdccccddaaaadsk",
        "ksdccccddaaaadsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "c": "38bdf8", "a": "f59e0b", "g": "22c55e", "w": "e0f2fe"})
    # Aneutronic FRC Direct Converter Console (side & top)
    sprite("block/aneutronic_frc_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdooodeeedooosk",
        "ksdooewwwwweoosk",
        "ksdooodeeedooosk",
        "ksddddddddddddsk",
        "ksdppppppppppdsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kseessppppoosssk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdeeeeeeeeeedsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "o": "f59e0b", "e": "34d399", "p": "a855f7", "w": "ecfdf5"})
    sprite("block/aneutronic_frc_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdooooooooooosk",
        "ksdodddddddddosk",
        "ksdodeeeeeeeedsk",
        "ksdodewwwwwwedsk",
        "ksdodewwwwwwedsk",
        "ksdodeeeeeeeedsk",
        "ksdodddddddddosk",
        "ksdooooooooooosk",
        "ksddddddddddddsk",
        "ksdppppppppppdsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "o": "f59e0b", "e": "34d399", "p": "a855f7", "w": "ecfdf5"})
    # Nuclear Cogeneration & Desalination Console (side & top)
    sprite("block/nuclear_cogeneration_console", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdccccccccccdsk",
        "ksdcwwwwwwwwcdsk",
        "ksdccccccccccdsk",
        "ksddddggggddddsk",
        "ksdaaaaaaaaaadsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "ksccssggssaasssk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdccccggaaaadsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "c": "38bdf8", "a": "f59e0b", "g": "22c55e", "w": "e0f2fe"})
    sprite("block/nuclear_cogeneration_console_top", [
        "kkkkkkkkkkkkkkkk",
        "kssssssssssssssk",
        "ksddddddddddddsk",
        "ksdccccccccccdsk",
        "ksdcddddddddcdsk",
        "ksdcdggggggdcdsk",
        "ksdcdgwwwwgdcdsk",
        "ksdcdgwwwwgdcdsk",
        "ksdcdggggggdcdsk",
        "ksdcddddddddcdsk",
        "ksdccccccccccdsk",
        "ksddddddddddddsk",
        "ksdaaaaaaaaaadsk",
        "ksddddddddddddsk",
        "kssssssssssssssk",
        "kkkkkkkkkkkkkkkk",
    ], {"k": "0f172a", "s": "475569", "d": "06101c", "c": "38bdf8", "a": "f59e0b", "g": "22c55e", "w": "e0f2fe"})


def instrument_finishes():
    for finish, (edge, field, bright) in {
        "iron": ("344252", "637c8b", "a2b7ba"),
        "carbon": ("151f2b", "263346", "44556a"),
        "ceramic": ("6c858e", "c5d3ce", "edf4df"),
        "window": ("14354c", "236686", "82d8df"),
        "teal": ("0c515c", "198d92", "60d4c2"),
        "amber": ("a44a1e", "eca32a", "ffe38b"),
        "oxide": ("662c37", "c84b38", "ff9c6a"),
        "cobalt": ("24365c", "36598c", "669fd3"),
        "alloy": ("495769", "98afb8", "d3e5e5"),
        "gold": ("aa661f", "ffca52", "fff0ac"),
        "brass": ("713c2b", "b96a39", "f5b95c"),
        "vent": ("101c27", "364455", "647685"),
        "signal": ("113442", "165363", "66e2d0"),
    }.items():
        p = canvas(rgba(edge))
        box(p, 1, 1, 14, 14, field)
        box(p, 1, 1, 14, 1, bright)
        if finish == "vent":
            for y in range(3, 14, 3):
                box(p, 2, y, 13, y, edge)
                box(p, 2, y+1, 13, y+1, bright)
        elif finish == "window":
            for i in range(2, 13):
                for j in range(2, 13):
                    if i+j in (8, 9, 12, 20):
                        p[j][i] = rgba("499cb2" if i+j != 8 else bright)
            box(p, 2, 13, 13, 13, "19415b")
        elif finish in ("teal", "amber", "oxide", "cobalt", "alloy", "gold"):
            box(p, 1, 2, 1, 13, bright)
            box(p, 2, 14, 13, 14, edge)
            box(p, 13, 12, 14, 13, edge)
            box(p, 3, 3, 5, 3, bright)
        elif finish == "signal":
            for x in range(3, 13, 2):
                box(p, x, 5 + x * 7 % 6, x, 12, bright)
            box(p, 3, 3, 7, 3, "fdcb68")
        elif finish == "brass":
            for y in (4, 8, 12):
                box(p, 1, y, 14, y, edge)
                box(p, 1, y+1, 14, y+1, bright)
        else:
            box(p, 1, 2, 1, 13, bright)
            for x in (2, 13):
                for y in (2, 13):
                    p[y][x] = rgba(edge)
        write("block/lab_" + finish, p)


def architectural_finishes():
    """Tileable material families for large surfaces. Keep readouts on the console."""
    panels = {
        "steel_liner_wall": ("536776", "96acba", "344451"),
        "solenoid_cryostat_ring": ("454560", "aba7d0", "2b2a43"),
        "containment_concrete_dome": ("acafb0", "cbcfc9", "888e8d"),
        "irradiator_maze_concrete": ("928f80", "b6b096", "747066"),
        "adiabatic_cryostat_wall": ("457183", "83bbca", "2b4550"),
        "thermal_vac_chamber_wall": ("565362", "a48680", "3d3744"),
        "microbeam_cell_chamber": ("a1c0ba", "e9eee1", "338f85"),
        "tungsten_monoblock_tile": ("454a54", "707984", "232836"),
        "enriched_ge76_cryostat": ("405375", "80a8d2", "233758"),
        "hastelloy_salt_vessel": ("296366", "60a897", "293b47"),
        "water_shield_veto_wall": ("213f60", "3e6894", "1c3146"),
        "gantry_steel_drum": ("adc2c4", "e1e8e7", "677982"),
        "pet_lyso_detector_ring": ("369c9a", "bbede9", "285966"),
        "ct_helical_gantry_arch": ("bbcccf", "ecf4ef", "627e8a"),
        "superconducting_mri_bore": ("a6b8c7", "c8e4f0", "527587"),
        "th229_vuv_cavity_wall": ("403152", "836997", "291e41"),
        "ams_magnet_yoke": ("863b37", "d87450", "492835"),
        "neutron_supermirror_guide": ("367279", "94c6c7", "294851"),
        "ligo_vacuum_beam_tube": ("8d9aaa", "d0d3dd", "53697e"),
    }
    for name, (base, edge, seam) in panels.items():
        stone = name.endswith(("dome", "concrete"))
        p = speckle(base, 9 if stone else 4, len(name))
        box(p, 0, 15, 15, 15, seam)
        box(p, 15, 0, 15, 14, seam)
        if not stone:
            box(p, 0, 0, 14, 0, edge)
            for x in (2, 12):
                for y in (2, 11):
                    p[y][x] = rgba(seam)
                    p[y+1][x] = rgba(edge)
        else:
            for x in (3, 11):
                for y in (4, 10):
                    p[y][x] = rgba(seam)
        write("block/" + name, p)

    for name, base, glint, shade_code in [
        ("mossbauer_tower_column", "75432f", "c99c6a", "463331"),
        ("cryo_distillation_column", "39597b", "75b5e4", "1b3457"),
        ("med_desalination_evaporator", "4f8088", "9cd7d4", "305963"),
        ("girdler_sulfide_column", "45716e", "96c5bc", "2a4147"),
        ("space_radiator_panel", "314459", "64819c", "18262f"),
        ("muon_hodoscope_plane", "2d7781", "57d7e7", "19334b"),
        ("penning_electrode_ring", "bd692f", "f7c165", "884525"),
        ("ucn_magnetic_trap_coil", "9a4136", "ee8c54", "632927"),
        ("frc_direct_converter_ring", "915333", "e58854", "562842"),
        ("ntr_graphite_nozzle", "424854", "6c717d", "242834"),
    ]:
        p = speckle(base, 6, 4)
        for x in range(0,16,4):
            box(p, x, 0, x, 15, shade_code)
            box(p, x+1, 0, x+1, 15, glint)
        box(p, 0, 0, 15, 0, base)
        box(p, 0, 15, 15, 15, shade_code)
        if name.endswith(("ring", "coil")):
            p = list(zip(*p))
        write("block/" + name, p)

    # Gold photocathode with a stepped glass highlight and dark mounting frame.
    for name, rim, center in [("pmt_array_wall", "ac6a23", "fdc959"),
                              ("borexino_scintillator_dome", "854527", "ff8638")]:
        p = speckle("152738", 6, 21)
        for y in range(16):
            for x in range(16):
                r = (x-7.5)**2 + (y-7.5)**2
                if r < 48:
                    p[y][x] = rgba(rim if r > 32 else "704020" if r > 23 else center)
        box(p, 5, 4, 7, 5, "fff2c4")
        box(p, 4, 6, 5, 7, "fff2c4")
        write("block/" + name, p)

    p = speckle("2e3237", 7, 12)
    for y in range(0,16,4):
        box(p, 0, y, 15, y, "181923")
        for x in range(y % 8,16,8):
            box(p, x, y, x, y+3, "181923")
            box(p, x+1, y+1, x+3, y+1, "484e56")
    write("block/cp1_graphite_brick", p)
    p = speckle("95613e", 18, 83)
    for x in range(16):
        y = 2 + abs(x-8)//3
        p[y][x] = rgba("bd905d")
        p[y+1][x] = rgba("b27845")
        p[y+6][x] = rgba("58442f")
        if noise(x,y)>52:
            p[y+7][x] = rgba("48503d")
    write("block/oklo_sandstone_matrix", p)


def oncology():
    for name, base in (("porcelain","E6F2EF"),("graphite","213547"),("marine","136177"),
                       ("ion","60F8EE"),("bronze","D57B49"),("screen","123C50"),("banner","AB2238")):
        a = speckle(base, 8, 43)
        box(a, 0, 0, 15, 0, shade(rgba(base), 16))
        box(a, 0, 15, 15, 15, shade(rgba(base), -24))
        if name == "screen":
            for x, y in enumerate((9,9,9,8,7,10,12,3,6,8,9,9,8,9)):
                box(a,x+1,y,x+1,9,"66F8DD")
            box(a,2,2,5,2,"FFAC51")
        if name == "banner":
            frame(a,0,0,15,15,"FFE180","FAC142")
            box(a,6,2,9,11,"FFE496");box(a,3,5,12,8,"FFE496")
            box(a,5,13,10,13,"FFBC56")
        write("block/clinic_"+name, a)
    for name, hue in (("diagnosis_report","26BFC1"),("recovery_certificate","F9C249")):
        a = canvas()
        box(a,2,0,13,15,"263E4D")
        box(a,3,1,12,14,"F7F5DA")
        box(a,4,2,11,3,hue)
        for y in (5,7,9):
            box(a,4,y,10,y,"5A8B97")
        box(a,8,10,13,13,hue);box(a,10,9,11,14,hue)
        write("item/"+name,a)
    for name,hue in (("iodine_capsule","F6984E"),("lutetium_rlt","8A75E8"),
                     ("actinium_rlt","D44967"),("boron_bpa","36C5C6")):
        a=canvas()
        box(a,3,4,12,13,"20485F");box(a,4,5,11,12,"C1E4EA")
        box(a,5,7,10,11,hue);box(a,5,2,10,4,"FAF3DC");box(a,4,1,11,2,"516978")
        box(a,5,5,5,8,"F7FFFF");box(a,7,8,8,10,"FDFAF5")
        write("item/"+name,a)
    a=canvas()
    box(a,4,5,15,11,"F1F5ED");box(a,0,12,15,15,"F5F7F3")
    box(a,5,5,5,9,"20788A");box(a,7,5,7,9,"11576B")
    box(a,11,5,14,7,"F2FFFC");box(a,13,5,13,7,"D84C52");box(a,12,6,14,6,"D84C52")
    box(a,4,9,10,9,"399FA2");box(a,6,7,6,7,"FFBB54")
    write("entity/villager/profession/physician",a)


def village_climate():
    # Copper sashes, ventilation louvers and independent instrument enamel.
    for name,base,accent in (
        ("science_lectern","815544","F6BF58"),("science_board","244F53","FCDB81"),
        ("mist_lab","286684","BCF6FA"),("geiger_desk","866552","F8B948"),
        ("village_boiler","453A39","EE773D"),("coal_generator","364453","FBA543"),
        ("climate_observatory","BBDAD7","147A87"),("induction_furnace","274461","4BF2F0"),
        ("graphite_kiln","50445A","F8AC67"),("district_grid","247072","FADE8C"),
        ("dac_tower","287373","A0F6DB"),("stored_carbonate","D3DCD2","91AFAB")):
        a=speckle(base,12,35)
        for i in (0,15):
            box(a,0,i,15,i,shade(rgba(base),-36))
            box(a,i,0,i,15,shade(rgba(base),-28))
        if name=="stored_carbonate":
            for i in range(4,14):
                a[i][i//2+3]=rgba(accent)
        elif name=="dac_tower":
            for i in range(1,14,4):
                for j in range(1,14,4):
                    box(a,i,j,i+2,j+2,"102D3A")
                    box(a,i+1,j,i+1,j,accent)
        else:
            for j in (2,12):
                box(a,1,j,14,j,accent)
                for x in (2,13):box(a,x,j,x,j+1,"E9DDCA")
            box(a,3,5,12,10,"142934")
            for j in (6,8):box(a,4,j,11,j,accent)
        write("block/"+name,a)
    for i,(name,tint) in enumerate((("carbon_analyzer","52EEDE"),("ore_compass","F8BF49"),
                                     ("power_blueprint","69BCF0"),("nuclear_graphite","44556D"))):
        a=canvas()
        for y in range(16):
            for x in range(16):
                d=(x-7.5)**2+(y-7.5)**2
                if i==1 and d<52:a[y][x]=rgba("19313F" if d<34 else tint)
        if i==1:
            for k in range(10):box(a,10-k//2,k+3,11-k//2,k+3,"F0774E" if k<5 else "E6FFFA")
        elif i==0:
            box(a,5,0,6,4,"C2E4EB");box(a,3,3,12,14,"19313F")
            box(a,4,4,11,9,tint);box(a,6,11,8,12,"F5A55F")
        elif i==2:
            box(a,3,2,12,13,tint)
            for j in (1,13):box(a,1,j,14,j+1,"EAC387")
            frame(a,5,5,10,10,"F9FAED","F9FAED")
        else:
            for j in range(4):box(a,2+j,6-j,11+j,13-j,shade(rgba(tint),j*15))
            box(a,4,4,12,4,"9EBDC9")
        write("item/"+name,a)
    # Minecraft's villager profession overlay uses normalized UVs.
    a=canvas()
    box(a,4,5,15,11,"E0F2F0");box(a,5,5,5,11,"187082")
    box(a,4,8,11,8,"29616F");box(a,6,6,6,6,"FFC35D")
    box(a,11,5,14,7,"22818B");box(a,0,12,15,15,"197888")
    write("entity/villager/profession/mentor",a)


def fieldwork():
    for name, stone, vein in [
            ('monazite_sand', 'cbb695', 'c06730'), ('zircon_ore', '786f72', 'acdceb'),
            ('fluorite_cluster', '394764', '68fcd1'), ('brine_ore', 'b3715e', 'ffe6ed'),
            ('oklo_seam', '483734', 'edac41'), ('bentonite', '877169', 'bda492')]:
        p = canvas()
        for y in range(16):
            for x in range(16):
                delta = (x * 13 + y * 53 + (x*y) % 19) % 31 - 15
                p[y][x] = tuple(max(0,min(255,v+delta)) for v in rgba(stone)[:3]) + (255,)
        for x,y in ((1,3),(4,2),(11,5),(8,9),(2,12),(12,13)):
            box(p,x,y,x+2,y+2,'4a3e49')
            box(p,x,y,x+1,y+1,vein)
            p[y][x] = rgba('fff6d3')
            if name == 'fluorite_cluster':
                box(p,x+1,y-2,x+1,y,'a0faff')
        write('block/'+name,p)
    for name, fruit in [('hardy_wheat','ffcb58'),('hardy_potato','e7b677'),
                        ('hardy_carrot','ff8234'),('hardy_oak','528455')]:
        for stage in range(4):
            p = canvas()
            for x in (2,6,10,13):
                y = 12-stage*3-x%3
                box(p,x,y,x+1,15,'336441')
                box(p,x,y,x,14,'9dc650')
                for h in range(y+3,15,4):
                    box(p,x-2,h-1,x-1,h,'7ba339')
                    box(p,x+1,h-2,x+2,h-1,'9cb641')
                if stage == 3:
                    box(p,x-1,y,x+1,y+4,fruit)
                    box(p,x,y,x,y+3,'fff097' if name=='hardy_wheat' else 'a0ca60')
            write('block/'+name+'_'+str(stage),p)
        write('item/'+name,p)
    materials = ['nickel_target','sealed_nickel_source','nickel_diamond_cell', 'rare_earth', 'yb_target', 'zircon_cladding', 'hafnium_rod', 'lithium6_blanket', 'lithium7_salt', 'yellowcake', 'uf6_feed', 'haleu_pellet', 'uranium_grain', 'mineral_tailings', 'ancient_case', 'mapped_case', 'relic_plan', 'rare_core', 'cracked_assembly', 'mapped_fuel', 'long_life_fuel', 'disposal_canister', 'sterile_ration', 'clean_hydrogen', 'green_ammonia', 'muon_record', 'field_journal', 'broken_meter']
    for i,name in enumerate(materials):
        p = canvas()
        c = {'yellowcake':'ffda25','rare_earth':'efae7f','nickel_diamond_cell':'61ddfe',
             'uranium_grain':'deb95c','uf6_feed':'95a68d','clean_hydrogen':'6acded',
             'zircon_cladding':'aec6d2','green_ammonia':'80d999','lithium6_blanket':'faada9',
             'lithium7_salt':'efc7dc'}.get(name,('e49355','a0d6cc','9faabc','f5c484')[i%4])
        if name in ('field_journal','muon_record','relic_plan','sterile_ration'):
            box(p,2,2,13,14,'263e57')
            box(p,3,1,12,13,'45739c' if name=='relic_plan' else 'efd49b')
            for y in (4,6,10): box(p,5,y,10,y,'394f60' if name!='relic_plan' else '9af7ff')
            box(p,8,7,11,8,c)
        elif name in ('ancient_case','mapped_case','lithium6_blanket','broken_meter'):
            box(p,1,4,14,13,'27344a')
            box(p,2,3,13,12,'af6839')
            for x in (3,11): box(p,x,3,x+1,12,'fdd885')
            box(p,2,7,13,8,'54332a')
            box(p,7,7,8,9,'59f9f5' if name=='mapped_case' else 'f6c958')
        elif name in ('rare_earth','mineral_tailings','uranium_grain','rare_core','yellowcake','lithium7_salt'):
            for x,y in ((2,9),(5,5),(8,3),(9,9),(5,10)):
                box(p,x,y,x+4,y+4,'534047')
                box(p,x,y,x+3,y+3,c)
                box(p,x+1,y,x+2,y+1,'fff1d8')
        else:
            box(p,4,2,11,14,'142639')
            box(p,5,1,10,14,'536d7e')
            box(p,4,4,11,11,c)
            box(p,5,4,5,11,'e1faff')
            box(p,7,6,10,9,'203448')
            for j in range(i%3+1): box(p,7+j,7,7+j,8,'ff9257' if name=='cracked_assembly' else '74f9ed')
        write('item/'+name,p)


def isotope_art():
    # A dark instrument bezel, trace and a different badge for each operator face.
    ink, edge, steel, white = "102030", "324960", "8ba3b4", "d8eef0"
    brass, gold, shadow, cyan = "bf7132", "ffd27a", "764628", "55e6eb"
    panels = (
        ("isotope_rabbit", "ffac52", (2, 2, 4, 4, 4, 2, 2, 6, 6, 6, 3, 3)),
        ("source_assay", "57e7d2", (1, 1, 2, 3, 6, 7, 4, 2, 1, 3, 2, 1)),
        ("isotope_cell_press", "ff8853", (6, 5, 4, 3, 2, 1, 1, 2, 3, 4, 5, 6)),
        ("isotope_power_dock", "ffcb54", (7, 7, 6, 6, 5, 5, 5, 4, 4, 3, 3, 3)),
        ("transmission_gauge", "73f3ff", (2, 2, 6, 6, 6, 2, 2, 4, 4, 4, 2, 2)),
        ("transmission_receiver", "75d9ff", (3, 1, 1, 7, 3, 1, 4, 1, 1, 5, 2, 1)),
    )
    for name, color, trace in panels:
        p = canvas(rgba(ink))
        frame(p, 0, 0, 15, 15, steel, edge)
        for x in (2, 5, 8, 11):
            box(p, x, 3, x, 11, edge)
        for x, h in enumerate(trace, 2):
            box(p, x, 11 - h, x, 11, "14657c")
            box(p, x, 11 - h, x, 11 - h, color)
        box(p, 2, 2, 6, 2, white)
        box(p, 11, 2, 13, 2, color)
        box(p, 2, 13, 7, 13, cyan)
        box(p, 12, 13, 13, 13, gold)
        write("block/" + name, p)
        if name != "transmission_receiver":
            # The live display has a bright border and longer, solid trace.
            frame(p, 0, 0, 15, 15, "acf5ff", "147187")
            for x, h in enumerate(trace, 2):
                box(p, x, 11 - h, x, 11, color)
                box(p, x, 11 - h, x, 11 - h, "fff7ce")
            box(p, 2, 13, 13, 13, "b3ffff")
            write("block/" + name + "_live", p)

    # A copper-ringed empty can, a pneumatic capsule and a sealed gold puck.
    for name, sealed in (("source_jacket", False), ("assayed_source", True)):
        p = canvas()
        for i, (w, color) in enumerate(((1, ink), (0, ink), (0, edge), (0, steel), (0, edge),
                                        (0, brass), (0, gold), (0, edge), (0, steel), (0, edge), (1, ink))):
            box(p, 3 + w, 3 + i, 12 - w, 3 + i, color)
        box(p, 4, 4, 4, 11, white)
        box(p, 11, 4, 12, 11, shadow)
        box(p, 3, 7, 12, 8, brass)
        box(p, 4, 7, 9, 7, gold)
        box(p, 4, 2, 11, 4, steel)
        box(p, 5, 2, 10, 2, white)
        box(p, 5, 3, 10, 4, gold if sealed else ink)
        if sealed:
            box(p, 7, 1, 8, 3, brass)
            box(p, 7, 1, 8, 1, gold)
            box(p, 7, 9, 10, 12, ink)
            stamp(p, 7, 9, ["...x", "x.x.", ".x.."], cyan)
        write("item/" + name, p)

    p = canvas()
    box(p, 5, 1, 10, 14, ink)
    box(p, 4, 3, 11, 12, edge)
    box(p, 5, 4, 10, 11, "2a8092")
    box(p, 6, 4, 6, 11, white)
    box(p, 8, 5, 9, 10, cyan)
    for y in (2, 11):
        box(p, 3, y, 12, y + 2, shadow)
        box(p, 4, y, 11, y + 1, brass)
        box(p, 5, y, 9, y, gold)
    write("item/return_capsule", p)

    p = canvas()
    for d, color in ((0, ink), (1, brass), (2, gold), (3, "167882"), (4, cyan)):
        for y in range(1+d, 15-d):
            dx = abs(15-2*y)//2
            box(p, 1+dx+d, y, 14-dx-d, y, color)
    stamp(p, 5, 5, ["..xx", ".xx.", "xx.."], white)
    box(p, 8, 8, 9, 8, white)
    write("item/diamond_junction", p)
    p = canvas()
    for x in (2, 6, 10):
        box(p, x, 4, x+3, 11, ink)
        box(p, x, 5, x, 10, "509ebc")
        box(p, x+2, 5, x+2, 10, brass)
        box(p, x, 4, x+2, 4, gold)
        box(p, x, 11, x+2, 11, steel)
    for y, color in ((2, white), (12, steel)):
        box(p, 1, y, 14, y+1, edge)
        box(p, 1, y, 13, y, color)
    write("item/thermopile_stack", p)

    # Terminal and outline silhouettes also differ when seen in greyscale.
    for index, (iso, color) in enumerate((("ni63", "66e6e8"), ("c14", "5d9bea"), ("h3", "c5a5eb"))):
        p = canvas()
        x, y = (2, 4) if index == 0 else (3, 3) if index == 1 else (1, 5)
        for offset in range(index+1):
            xx = 7 - 2*index + offset*4
            box(p, xx, y-2, xx+1, y+1, gold)
        box(p, x, y, 15-x, 13, edge)
        frame(p, x, y, 15-x, 13, white, ink)
        box(p, x+1, y+1, 14-x, 10, ink)
        box(p, x+1, 11, 14-x, 11, color)
        if index == 0:
            for xx in (4, 7, 10):
                box(p, xx, 6, xx+1, 9, color)
                box(p, xx, 6, xx, 6, white)
        elif index == 1:
            stamp(p, 5, 4, ["..xx..", ".xxxx.", "xxxxxx", ".xxxx.", "..xx.."], color)
            box(p, 6, 5, 7, 5, white)
        else:
            for xx in (3, 6, 9):
                box(p, xx, 7, xx+2, 9, color)
                box(p, xx, 7, xx+1, 7, white)
        box(p, 6, 12, 9, 12, gold)
        write("item/" + iso + "_power_module", p)

    for k, (iso, color) in enumerate((("pu238", "ffc46b"), ("sr90", "87bfe5"), ("am241", "e18268"))):
        p = canvas()
        box(p, 5, 1, 10, 14, ink)
        box(p, 6, 1, 9, 2, steel)
        box(p, 4, 3, 11, 12, edge)
        box(p, 5, 4, 10, 11, shadow)
        for y in range(4, 13, 2 + k):
            box(p, 1, y, 14, y+1, ink)
            box(p, 1, y, 13, y, steel)
            box(p, 2, y, 4, y, white)
        box(p, 5, 3, 10, 12, edge)
        box(p, 6, 3, 8, 12, color)
        box(p, 6, 3, 6, 10, white)
        box(p, 4, 4, 11, 5, brass)
        box(p, 4, 4, 10, 4, gold)
        box(p, 5, 12, 10, 13, color)
        for x in range(6-k, 7+k, 2):
            box(p, x, 1, x, 2, gold)
        write("item/" + iso + "_power_module", p)


def lighting():
    # The vanilla templates sample the two centre columns and the cap at row six.
    sprite("block/spent_wick", ["." * 16] * 6 + [
        "......." + row + "......." for row in
        ("ga", "ac", "cc", "db", "bh", "dh", "bb", "dh", "bh", "db")
    ], {"g": "90897a", "a": "504a47", "c": "2d2522", "d": "623c23", "b": "986336", "h": "c78c4c"})

    # A coiled wick with charcoal chips tucked beneath the paper band.
    sprite("item/charcoal_wick", [
        "................",
        "..........cc....",
        ".........cssc...",
        ".......cccwscc..",
        ".....ccdssdwdc..",
        "....cddsddssdc..",
        "...cdsssscddc...",
        "..ccsdwwwdcc....",
        ".cddswaaatc.....",
        ".csswaatdddc....",
        ".cddaatdddc.....",
        "..cctddccc......",
        "..csccc.........",
        ".cws.c..........",
        "..c.............",
        "................"
    ], {"c": "162232", "s": "6c8690", "w": "efe1bc", "d": "354859",
        "t": "9d5435", "a": "eba457"})
    for name, lo, mid, hi in [
            ("wick_0","27212a","443535","67544c"),
            ("wick_5","773327","c65022","ff9946"),
            ("wick_10","db5026","ff9c36","ffdf7b"),
            ("wick_14","e87f17","ffe052","fff6c0"),
            ("wick_stem","653528","93512d","c0894a"),
            ("conduit_jacket","11283a","194c56","329b9b"),
            ("lens_idle","354454","596c77","8b9da7"),
            ("lens_led","1a827c","4ed9c5","e7fff7"),
            ("lens_array","b68a4a","ffd584","ffffd7"),
            ("lens_round","8fc2db","d3edfe","faffff"),
            ("lens_strip","aecac1","d8f0d4","f3fff4")]:
        p = canvas(rgba(mid))
        for y in range(16):
            for x in range(16):
                border = min(x, 15-x, y, 15-y)
                if name == "conduit_jacket" or name == "wick_stem":
                    tone = (lo, mid, hi, hi, mid, mid, mid, mid)[x % 8]
                    if name == "wick_stem" and (x*29+y*13)%51 == 0:
                        tone = lo
                elif name.startswith("wick"):
                    tone = lo if y > 11 else hi if y < 5 else mid
                    if (x*13+y*37)%19 < 4:
                        tone = (mid, hi, lo)[(x+y)%3]
                elif name == "lens_array":
                    r = min(x%8,7-x%8,y%8,7-y%8)
                    tone = lo if r == 0 else hi if r > 1 else mid
                elif name == "lens_round":
                    r = (x-7.5)**2 + (y-7.5)**2
                    tone = lo if r > 80 else mid if r > 39 or r < 5 else hi
                elif name == "lens_strip":
                    tone = hi if y%4 in (1,2) else mid
                else:
                    tone = lo if border < 2 else hi if y < 4 or x == 3 else mid
                p[y][x] = rgba(tone)
        write("block/" + name, p)
    for on in (False, True):
        p = canvas(rgba("0f2635"))
        line = "49edd3" if on else "485b6b"
        box(p, 1, 2, 14, 2, line)
        for x,h in [(2, 3), (5, 7), (8, 5), (11, 9)]:
            box(p,x,13-h,x+1,12,line if on else "253f51")
        if on:
            box(p,11,4,12,5,"ffcd68")
        write("block/feeder_" + ("live" if on else "idle"),p)


def microgrid():
    palettes = {
        "lead": ["8b95b2","566083","363d60","c9d8ed"],
        "uranium": ["92988d","59665d","3d474a","e3e8ce"],
        "zircon": ["d28555","965848","61404a","ffcf9b"],
        "fluorite": ["57c2c3","5377b4","3e4d88","bdffef"],
        "monazite": ["dfa241","a35f39","702e32","ffe5a6"],
        "borax": ["d7e5ed","89afc7","647b9a","ffffff"],
        "lithium": ["e2bbc0","ba7892","7c5272","ffefed"],
        "zirconium": ["aac1cc","568ca3","3e5a73","ecffff"],
        "hafnium": ["c2bbd0","8a739e","5b5575","f1eefc"],
        "thorium": ["b6afa2","826f64","645351","fff3c5"],
    }
    def material(forms, key, rows):
        for name in forms.split():
            mid, shade, low, light = palettes[name]
            sprite("item/" + key.format(name), rows, {"k":"182137","w":"ffffff","h":light,
                                                      "m":mid,"s":shade,"d":low})
    material("lead uranium zircon fluorite monazite borax lithium", "raw_{}", [
        "................",
        "................",
        ".....kkkkk......",
        "....khhmmmk.....",
        "...khhmmsmmkk...",
        "...kmhmsdddshk..",
        "..ksmssdhhmdsk..",
        "..kdsskhhmmdsk..",
        "..kdkkshmmsdsk..",
        "...kkmmmsdddk...",
        "..kmhmsmsddk....",
        "..kmmssddkk.....",
        "...ksddkk.......",
        "....kkk.........",
        "................",
        "................",
    ])
    material("lead uranium zirconium hafnium thorium lithium borax fluorite", "{}_dust", [
        "................",
        "................",
        ".......kk.......",
        "...k..khmk..k...",
        ".....khhmmk.....",
        "....khmhhmsk....",
        "...khhmsmssmk.k.",
        "..kmmmsmsmsmdk..",
        ".khmhssmssdsmdk.",
        ".kmmssssdsddsdk.",
        "..ksssdddddkkk..",
        "...kkkdkkkk..k..",
        "......k.........",
        "................",
        "................",
        "................",
    ])
    material("lead uranium zirconium hafnium thorium", "{}_ingot", [
        "................",
        "................",
        "................",
        "......kkkkkkk...",
        ".....khhhhhhmk..",
        "....khmhhmmmsk..",
        "...khmmhmmmsmsk.",
        "..khmmmmmssmmsk.",
        ".khhhhhhmsmmssk.",
        ".kmmmmmmsmsdsdk.",
        ".ksmssmsdsddkk..",
        ".kddssddsdk.....",
        "..kkkkkkkk......",
        "................",
        "................",
        "................",
    ])
    material("lead uranium zirconium hafnium thorium", "{}_plate", [
        "................",
        "................",
        ".......kk.......",
        ".....kkhhkk.....",
        "...kkhhmmmmkk...",
        "..khhmmmhmmmmk..",
        ".khmmmhmmmsmmmk.",
        ".kmhhmmmssmmsmk.",
        ".ksmmmhmmmmmsdk.",
        ".kdsmmmmmssdddk.",
        "..kkdsmmssddkk..",
        "....kksdddkk....",
        "......kkkk......",
        "................",
        "................",
        "................",
    ])
    material("fluorite", "{}_gem", [
        "................",
        ".......kkkk.....",
        ".....kkwhhmkk...",
        "....kwwhhmmssk..",
        "...kwhhmhmmshk..",
        "...khhmmmssshk..",
        "...khmhhmmssmk..",
        "...kmmhmmmssdk..",
        "...kmmmmmsmsdk..",
        "....ksmmmsddk...",
        ".....kssmsdk....",
        "......kdsdk.....",
        ".......kdk......",
        "........k.......",
        "................",
        "................",
    ])
    sprite("item/facility_card", [
        "................",
        "................",
        "....dddddddd....",
        "..ddwbbxxbbwdd..",
        ".dwwwtttttttwsd.",
        ".dwwwwwwwwwswsd.",
        ".dtdddddddddstd.",
        ".dtggdggdddxxtd.",
        ".dtggdggdwwwwtd.",
        ".dtddddddddddtd.",
        ".dsbbbbbttwwbsd.",
        ".dsbbbbbbbbbbsd.",
        "..dddddddddddd..",
        "................",
        "................",
        "................"
    ], {"d":"101b32","b":"245574","s":"477495","w":"dbf4f8",
        "t":"3cbdc4","x":"8dfff4","g":"ffbd58"})
    # Verdigris castings and opal diffusers shared by the village night school.
    for name, tones in [("patina", ["163e45", "22615d", "307971", "409182", "68a897"]),
                        ("opal", ["a27041", "dcac6c", "f4cf87", "ffe6ac", "fff4cc"])]:
        face = []
        for y in range(16):
            row = ""
            for x in range(16):
                k = (x*11 + y*19 + x*y*3) % 43
                n = 0 if x == 15 or y == 15 else 4 if x == 0 or y == 0 else 1 if k < 5 else 3 if k > 25 else 2
                if name == "opal" and 2 <= x <= 13 and 2 <= y <= 13:
                    n = 4 if x < 6 or (x+2*y)%13 < 3 else 3
                row += str(n)
            face.append(row)
        sprite("block/civic_"+name, face, {str(i):c for i,c in enumerate(tones)})
    sprite("item/community_plan", [
        "................",
        "...dddddddddd...",
        "..dggggggggghd..",
        ".dhhhhhhhhhggd..",
        ".dfttttttttbd...",
        ".dfaaatwattbd...",
        ".dfatwwwwatbd...",
        ".dfawtwwtwtbd...",
        ".dfaawggwatbd...",
        ".dfatwggtwtbd...",
        ".dfawwwwwwabd...",
        ".dfaaaaaaaaad...",
        "..dggggggggghd..",
        ".dhhhhhhhhhggd..",
        "..ddddddddddd...",
        "................",
    ], {"d":"102939","g":"d49046","h":"f4d289","a":"327880","b":"164954",
        "t":"28586d","f":"69c9bb","w":"bcf4ec"})
    sprite("item/conductor_spool", [
        "................",
        "........ddddd...",
        "......ddfgggfdd.",
        ".....dfghhggbbd.",
        "...ddftfwsssgbd.",
        "..dgggdwstswfgd.",
        ".dghhggdwswstbd.",
        ".dhggfgbdwssfgd.",
        ".dfgwdfbdtssgbd.",
        ".dfgdsfbdwsfbd..",
        "..dbggbbdfbd....",
        "...dbbbdssdtwd..",
        "....ddd..ddswtd.",
        "..........d....d",
        "................",
        "................"
    ], {"d":"101a28","f":"c9772f","g":"efa842","h":"ffe795","b":"80451f",
        "w":"e7f6ff","t":"adc7d6","s":"65819a"})
    sprite("item/reserve_pack", [
        "................",
        "................",
        ".......dddd.....",
        ".....ddmmmbdd...",
        "...ddmmwbwbbbdd.",
        ".ddmwwwbbbbsbbbd",
        "dbbbbbbbbsbbbsbd",
        "dttbbbbbbbbbbbsd",
        "dgxttbbbbbbbsbsd",
        "dgxrrttbbbbssbdd",
        "dddbbrrttbbdd...",
        "..dddbaaadd.....",
        ".....dddd.......",
        "................",
        "................",
        "................"
    ], {"d":"101c2e", "m":"87a9bb", "w":"cde1e6", "b":"405976", "s":"59738a",
        "t":"92a7ad", "g":"4bdbb0", "x":"d7ffdc", "r":"bd4836", "a":"e5b157"})
    for name,lo,mid,hi in [
            ("frame","24344a","485e73","778ca5"),
            ("steel","4c6272","89a0ad","c3d3de"),
            ("porcelain","247077","66b7ba","d3fff2"),
            ("sage","26454b","476d6b","709493"),
            ("shell","768a97","c5d3d4","e6f3f0"),
            ("cable","414759","92a8b5","d7ebf0"),
            ("bus","8c5222","dda435","ffe78a"),
            ("orange","9a3d1b","e87529","ffb747"),
            ("gold","8b511f","ebaa3b","ffdb63"),
            ("red","6a2531","c4433e","fa8064"),
            ("blue","193d69","2467a3","5aabdf"),
            ("drawer","111527","1d3044","3d5569"),
            ("vent","0b1825","233447","587081")]:
        p=canvas(rgba(mid))
        for y in range(16):
            for x in range(16):
                if name=="bus":
                    col=lo if x in [0,15] or y in [0,15] else hi if x in [3,4] else mid
                elif name=="vent":
                    col=(lo,mid,hi,lo)[y%4] if 1<=x<=14 else mid
                elif name=="cable":
                    col=(mid,lo,mid,hi,mid,mid,lo,mid)[(x+y//2)%8]
                elif name in ("porcelain","shell","sage"):
                    col=hi if y in (0,1) or x==1 else lo if y==15 or x==15 else mid
                elif name=="drawer":
                    col=hi if y in [0,2,14] or x in [0,15] else lo if y>=12 or (x<6 and y<5) else mid
                else:
                    col=lo if x==15 or y==15 else hi if min(x,y)==0 else mid
                p[y][x]=rgba(col)
        write("block/grid_"+name,p)
    fan=canvas(rgba("132237"))
    for y in range(16):
        for x in range(16):
            u,v=2*x-15,2*y-15
            for i in range(4):
                if 0<=u<=7 and 1<=v<=12 and abs(2*u-v)<=6:
                    fan[y][x]=rgba("88a6b5" if 2*u<v else "506982")
                u,v=v,-u
            q=u*u+v*v
            if q<20 or 182<q<240:
                fan[y][x]=rgba("b9c8c2" if x+y<=14 else "748792")
            elif q>240:
                fan[y][x]=rgba("202f3b")
    write("block/grid_fan",fan)
    for lit in (False,True):
        p=canvas(rgba("0f1c29"))
        for i in (3,7,11):
            box(p,i,0,i,15,"1c3745")
            box(p,0,i,15,i,"1c3745")
        if lit:
            for x,y in enumerate([8,6,5,4,4,5,7,9,11,12,12,11,10,8,7,6]):
                p[y][x]=rgba("85ffdf")
                p[y+1][x]=rgba("37b8ad")
            box(p,12,2,14,2,"ffab49")
        write("block/grid_"+("sine" if lit else "idle"),p)


def ocean():
    tones = ["192837", "134067", "506c81", "aecbd0", "edf0db", "ef6a18", "f6bf45", "bd3734",
             "aa6541", "245576", "36ecec", "fff4a8", "922b34", "167995", "78c7dc", "b97f49"]
    def lit(code, n):
        return tuple(max(0, min(255, c + n)) for c in rgba(code)[:3]) + (255,)
    atlas = canvas()
    for i, tone in enumerate(tones):
        for y in range(4):
            for x in range(4):
                glint = (16 if y == 0 else -18 if y == 3 else 0) + (4*x + 7*y + i) % 11 - 5
                atlas[(i//4)*4+y][(i%4)*4+x] = lit(tone, glint)
    write("entity/sounder", atlas)
    for name, index in (("keel", 1), ("brace", 15), ("glass", 9), ("lens", 10), ("foam", 5)):
        tile = canvas()
        for y in range(16):
            for x in range(16):
                grain = (11*x + 7*y + x*y) % 17 - 8
                if name in ("lens", "glass"):
                    grain += 33 if (x+y)%13 < 2 else -15 if y > 10 else 0
                elif name == "brace":
                    grain += 30 if x%5 == 1 else -14
                else:
                    grain += -22 if y % 8 == 7 or x == 0 else 15 if y % 8 == 0 else 0
                tile[y][x] = lit(tones[index], grain)
        write("block/abyss_"+name, tile)
    paint = dict(zip("knsmwogrdactvbih", tones))
    icons = {
        "sounder_kit": [
            ".......s", "......mms", "....smwms", "......gs", ".....kws...ks", "....kwowk.kmk",
            "....kwmwkkkk...k", "..kswwowwkmwk.ko", ".swwaanaawwwwkgo", "knmwwwwwwwooogok",
            ".krnnniiiiiinnk", "..kvrrrvvvvrvk", "....kkkkkkkkk", ".bc..bbb...icbb", "...bb...bic", ""],
        "echo_sounder": [
            "", ".....kkk", "...ksssssk", "..kmwwwwsmk", ".kmkcbbbcnmk", ".kwkbckcbnsk",
            ".kwkbkckbnsk", ".kskbcccbnsk", "..ksnnnnnsk", "...kkgggkkm", ".....kos..km",
            ".....kos..km", ".....kks..ks", ".......ksms", "........kk", ""],
        "abyss_array":[
            "......kkkk", ".....kgttok", ".....kooogk", "......hhhh", "......s..s", ".....kmccmk",
            ".....kabbak", "......knnk", "......s..s", ".....kmccmk", ".....kabbak", "......knnk",
            "....kksssskk", "..ksnnoooonnsk", ".ksskkknnkkkssk", ".kk..........kk"],
        "manganese_nodule":[
            "", "", "......kkk", "....kkshdkk", "...ksmsdhvnkk", "..kmshdnkksnnk",
            ".kssndkvshddsk", ".kmdvkksddvnnnk", ".ksnksmssnknhvk", ".kvssnsddvnnkvk",
            "..knnvnshvkvnk", "...kknddknvvk", ".....kkvknnk", ".......kkk", "", ""],
        "abyss_water":[
            "", ".....kkkkkk", ".....khhggk", ".....kwwsmk", ".....kw..mk", "....km....mk",
            "...km..m...mk", "..kw..icci..mk", "..kwiibbccibbk", "..kmtcbbbabank",
            "..kmbibaaibank", "..kiaaaanannnk", "...kinannnnak", "....kkmmmmkk", "......kkkk", ""],
        "coincidence_film":[
            "", "....kkkkkkkkkkk", "...kswswswswssk", "...knacnnncaank", "..knnnncncaank",
            "..ksnnnnccnnnk", "..knnngccnnank", ".knnnncngnnnk", ".ksnacnnngnnk", ".knncnnnnntnk",
            "knncnnnannnk", "kscnnnnnnnsk", "kmswswswsmsk", "knnnnnnnnnk", ".kkkkkkkkk", ""]}
    for name, rows in icons.items():
        sprite("item/"+name, [s.ljust(16, ".") for s in rows], paint)


def expedition():
    paint={
        "k":"111d2e","d":"2b3c51","s":"547493","m":"9db5bb","w":"d9e3db","h":"fff5d9",
        "a":"d46421","g":"f3ad40","y":"ffda75","r":"a63230","t":"108c95","c":"62e4df"
    }
    sprite("item/rover_kit",[
        "................",
        "...........m....",
        "..........mwm...",
        ".....km...dg....",
        "....dsmd..d.....",
        "...dkkdm.dsd.wd.",
        ".kdmaagd.dgdhwk.",
        "dskaawwhwmmmaakk",
        "kkkgmmmddkkkkddk",
        "dskkkkggggdkksdk",
        ".ddksdkgggkgksdk",
        "...kmdskkkkdkdk.",
        "....ksdk..kkdk..",
        ".....kk.........",
        "................",
        "................"
    ],paint)
    sprite("item/field_slate",[
        "................",
        "....kkkkkkkkk...",
        "...khwwwwwmmkd..",
        "...kwkkkkkkmkd..",
        "...kwkctttkmkd..",
        "...kwktktckmkd..",
        "...kwkcttckmkd..",
        "...kwkkkkkkmkd..",
        "...kwkggggkmkd..",
        "...kwkkkkkkmkd..",
        "...kwkggtckmkd..",
        "...kwkkkkkkmkd..",
        "...ktattgggtkd..",
        "...kdddsdsddkd..",
        "....kkkkkkkkk...",
        "................"
    ],paint)
    # One 16x16 texel atlas. Each swatch is a distinct material, e.g. woven
    # upholstery, the bright rim, tyre cleats and the fins of the power unit.
    palette=[
      ("0b1421","192333","263345"),("1c282f","344453","54667a"),
      ("44586b","768ca0","a3b6c8"),("748795","a9bec6","d6e1e4"),
      ("b4bbb7","e2e4d4","fbfaf2"),("9e401d","ec6f2b","ffad41"),
      ("995414","d99932","ffda67"),("713125","b94031","f36441"),
      ("153a57","1d6282","3988ab"),("142331","203544","314958"),
      ("436f73","4ec3ca","a8ffec"),("db923b","f4cf80","fff0b5"),
      ("493a2b","8e6242","c6925d"),("2a4647","358784","62d4c0"),
      ("303647","515678","7b81a8"),("6b583e","c69e65","ebca85")
    ]
    img=canvas()
    for i,cols in enumerate(palette):
        for x in range(4):
            for y in range(4):
                k=2 if y==0 and x!=3 else 0 if y==3 or x==3 and y==2 else 1
                if i in (0,1,8,9,12,14): k=1 if (x+y)%2==0 else 0
                if i in (10,11): k=2 if 0<x<3 and 0<y<3 else 1
                img[(i//4)*4+y][(i%4)*4+x]=rgba(cols[k])
    write("entity/survey_rover",img)
    page=canvas(rgba("10323e"))
    box(page,1,1,14,1,"c3ebe5")
    for at in [4,8,12]:
        box(page,1,at,2,at+1,"ffb744")
        box(page,4,at,13-(at//4),at+1,"77cbd3")
    write("block/field_record",page)
    view=canvas(rgba("081726"))
    for x in [3,7,11]:
        box(view,x,0,x,15,"15404c")
        box(view,0,x,15,x,"15404c")
    for x,y in enumerate([11,11,9,8,9,7,5,2,6,7,9,9,7,4,6,7]):
        box(view,x,y,x,y+1,"6bf0da")
    box(view,2,13,10,14,"ffbb43")
    write("block/field_trace",view)
    for name, low, mid, high in (
            ("fabric","c3cbcc","e1e6df","f5f5e7"),
            ("seam","667988","7c8e9e","afbfca")):
        surface=canvas(rgba(mid))
        for y in range(16):
            for x in range(16):
                if (x*47+y*19+(x*y)%7)%17==0:
                    surface[y][x]=rgba(low if (x+y)%2 else high)
                if name=="seam" and (x%8==0 or y==0):
                    surface[y][x]=rgba(high if (x+y)%4==0 else low)
        write("block/field_"+name,surface)


def polar_equipment():
    palette = {"k": "162538", "l": "38627d", "s": "8ea6b9", "w": "e3f4f6",
               "g": "ac5638", "o": "ffae53", "t": "28d1d4", "h": "60454b"}
    sprite("item/rover_drill", [
        "....kkkkkkk.....",
        "...kwwwwwggkk...",
        "...ksssttookk...",
        "....kkskkggkk...",
        "....ktsk.kkk....",
        "....kwwk.kkk....",
        "....koogkkhk....",
        "....kggkkkkk....",
        "....kkkkkwkk....",
        "........ksgk....",
        "........kgsk....",
        "........ksgk....",
        ".........kgk....",
        ".........kks....",
        "..........k.....",
        "................",
    ], palette)
    sprite("item/titanium_shell", [
        "................",
        "...kkkkkkkk.....",
        "..kwwwsssggk....",
        ".kwwtttsssggk...",
        "kwtttttttsssgk..",
        "klsstttttsssskk.",
        "koowwwwwwwggook.",
        "kgokkkssskkkggk.",
        "ksswsswsswsssskk",
        "klswsswsswssssk.",
        ".kkwsswsswsssk..",
        "..kksswsswssk...",
        "....kgooogsk....",
        ".....kkkkkk.....",
        "................",
        "................",
    ], palette)
    sprite("item/survey_dish", [
        "...........kk...",
        ".......kk.ktwk..",
        ".....ksskkktk...",
        "....kwssktskk...",
        "...kwwsktkk.....",
        "...kwwktkk...k..",
        "...ksktsssk.kok.",
        "...ksswwwwskggk.",
        "...kkswwwwwwskk.",
        "....kksswwsskk..",
        ".....kggkkkk....",
        ".....kook.......",
        "....ksssskk.....",
        "...kwwllsssk....",
        "...kkkkkkkkk....",
        "................",
    ], palette)
    sprite("item/island_drive", [
        ".....kkkkkk.....",
        "....kwwwwwsk....",
        "...ksslllsssk...",
        "...kgoooooggk...",
        "..ksttttttttsk..",
        "..kslkwwwwklsk..",
        ".kklkwttttwklkk.",
        ".kslktlkkltklsk.",
        ".kslktlkkltklsk.",
        ".kklkwttttwklkk.",
        "..kslkwwwwklsk..",
        "..ksskkkkssssk..",
        "...kggssggggk...",
        "....kkttttkk....",
        "......kttk......",
        ".......kk.......",
    ], palette)
    sprite("item/surface_core", [
        "................",
        ".....kkkkkk.....",
        "....kwwwwwsk....",
        "....kssssssk....",
        "....kooggogk....",
        "....kshhwshk....",
        "....khooohhk....",
        "....khhshhhk....",
        "....kshhhsok....",
        "....khhohhsk....",
        "....ksoghhhk....",
        "....kshhhsok....",
        "....ktttttlk....",
        "....kwwsssskk...",
        ".....kkkkkk.....",
        "................",
    ], palette)
    # Sintered cermet, coated radiator and the particle track in a blue crystal.
    plate = canvas(rgba("19233f"))
    rock = canvas(rgba("422f33"))
    fin = canvas(rgba("15304b"))
    for y in range(16):
        box(fin, 0, y, 15, y, ("0e2639", "35647f", "213e56", "263e4f")[y % 4])
        for x in range(16):
            rock[y][x] = rgba(("403948", "78423b", "b46546", "51404a")[(7*x + (y//2) + x*y//3) % 4])
            if (x + y//2) % 11 in (0, 1):
                rock[y][x] = rgba("ffa654" if x % 2 == 0 else "c06c44")
            if min(x, y, 15-x, 15-y) == 0:
                plate[y][x] = rgba("43aaa8")
            elif (x*x + 3*y) % 23 == 2:
                plate[y][x] = rgba("45748e")
        if 1 <= y <= 14:
            plate[y][3 + 2*y//3] = rgba("d5fcff")
            plate[y][4 + 2*y//3] = rgba("55dcf2")
        if 5 <= y < 10:
            plate[y][16-y] = rgba("f3b880")
    write("block/polar_trail", plate)
    write("block/polar_alloy", rock)
    write("block/polar_wing", fin)


def engineering():
    palette = dict(zip("knbtclmwhyaor", [
        "101d2c", "23465c", "376689", "126674", "18b2b8", "81f5ef", "92acb3",
        "f8edd4", "ffffff", "ffda61", "ea922c", "9b5328", "c04335"]))
    icons = {
        "work_order": [
            ".....kkkkkk", "..kkkmyyymkkk", ".kaoohmmmhhoak", ".kawwbnnnbwwok",
            ".kawbbbbbbbwok", ".kawblblblbwok", ".kawbblllbbyokk", ".kawblblbbyakk",
            ".kawbbbbbyakok", ".kawwwwwyakook", ".kawtttmakwwok", ".kawwwkkwwwwok",
            ".kawtwwwwctwok", ".kawwwwwwwwwok", ".koooooooooook", "..kkkkkkkkkk"],
        "commissioning_certificate": [
            "............", "..kkkkkkkkkkkk", ".kmhhhhhhhhhwmk", ".khhhwwwwwwhhwk",
            "..kwwbbbbbbwwk", "..kwwwwwwwwwwk", "..kwmmmmmmmwwk", "..kwwwwwwwwwwk",
            "..kwmmmmwyywwk", "..kwwwwwyaaywk", "..kwwbbwaryawk", ".kmwwwwwyaaywmk",
            ".kmhhhhroorrook", "..kkkkkrokrkkr", ".......rr.rr", ".......r...r"],
        "blueprint_cannon": [
            "...........kk", "..........kmyk", ".........kmhyak", "........kmntclak",
            "....kk.kmnnttkk", "...kyokmnmmkk", "..kammymnnk", "..ktclyokkk",
            "..ktcltokyok", "...kttkkoyk", "..kmmmmmmmak", ".knbbbbbbbnkk",
            "kymttllllttmakk", "kkmnnttttnnmnok", "kkk.kkkkkk.kkk", "..."]
    }
    for name, lines in icons.items():
        sprite("item/"+name, [line.ljust(16, ".") for line in lines], palette)
    paper = canvas(rgba("fcf2da"))
    for i in range(0,16,4):
        box(paper, i, 0, i, 15, "abcdd2")
        box(paper, 0, i, 15, i, "abcdd2")
    box(paper,2,3,12,3,"246487")
    box(paper,8,2,8,12,"246487")
    write("block/works_paper",paper)
    # Villager overlay. The hard hat and instrument badge are separate solids on the model.
    coat=canvas()
    box(coat,4,5,15,10,"126674")
    # The last quadrant is the vanilla brim. Leave it transparent under the hard hat.
    box(coat,0,11,6,15,"214258")
    box(coat,4,9,15,9,"ffce58")
    box(coat,4,10,15,10,"fff2cb")
    box(coat,8,5,8,9,"f68626")
    box(coat,7,5,7,9,"fee798")
    box(coat,4,6,4,9,"f68626")
    write("entity/villager/profession/construction_engineer",coat)
    grid=canvas()
    for i, name in enumerate("knbtclmwhyaorctw"):
        for x in range(4):
            for y in range(4):
                lum = (9 if y==0 else -13 if y==3 else 0) + (x*5 + y*3 + i*7)%9 - 4
                grid[i//4*4+y][i%4*4+x]=tuple(max(0,min(255,c+lum)) for c in rgba(palette[name])[:3])+(255,)
    write("entity/works",grid)


def gallery():
    palette = dict(zip("kntblcwhmyadofvr", ["10192e", "223858", "064753", "307396",
        "4ccdd8", "a2faf5", "ffe9bf", "ffffff", "7a9cbd", "ffd662", "ee9236", "9e4a2a",
        "be7144", "5963b8", "be98ff", "de4858"]))
    icons = {
        "defence_journal": [
            "....kkkkkkkkk", "...kyahhhhhwak", "..khotnnnnntadk", "..kwotttttttadk",
            "..kwotcwhwctadk", "..kwotwwhwwtadk", "..kwotlwhwltadk", "..kwotlwwwltadk",
            "..kwottlwlttadk", "..kwotttltttadk", "..kwotttttttadk", "..kwoyyyyyyyodk",
            "..kdommmmmmmmdk", "..khwwwwwrrwwak", "...kddddkrrkkk", ".........r.r"],
        "archive_glass": [
            "............", "..kkkkkkkkkkkk", ".kmwcccccccclmk", ".kwhbbbbbbblctk",
            ".kcbttttttlbbtk", ".kcbtttttlbbntk", ".kcbttttlbbnntk", ".kcbtttlbbnnntk",
            ".kcbttbbbnntltk", ".kcbtbbbnntlctk", ".kclrbbnntlcctk", ".kclbbnntllcctk",
            ".kmccccccccclmk", "..kkkkkkkkkkkk", "...", "..."],
        "particle_core": [
            "......kkk", "...kkkccclkk", "..kcckknnlhckk", ".klnnkkcckknlck",
            ".klbktlbblknnbk", ".kmkblclllcknbk", "..kblchhwhlkcbk", "..kmllhhwhllbk",
            ".klykblhhclbkk", ".klbkkbllbkkck", ".kcbbkkbbkkbck", "..kbbllllblck",
            "...kkktllnkk", "..kkymccccmykk", ".kmdaaaaaaaadmk", "..kkkkkkkkkkkk"],
        "track_portrait": [
            "...kkkkkkkkkkkk", "..kwwyyyyyyyyyk", ".kymknnnnnnnkak", ".kykccnnnnlnkak",
            ".kakablnclnlkak", ".kaknnllnnnlkak", ".kaknnbhnclnkak", ".kakccnylnnnkak",
            ".kaklnlnnyankak", ".kaknnlnnanakak", ".kaknlnnnyykkak", ".kykllnnnnnmkak",
            ".kwaaaaaaaaaydk", ".kmddddddddddk", "..kkkkkkkkkkk", "..."],
        "museum_specimen": [
            ".....kkkkkk", "....kccwwlck", "...kwbbbnmlck", "...klkkktkkck",
            "...kcmwaoonck", "...kcyadddnck", "...kcoadomlck", "...klmakdbbck",
            "...kllmakkbck", "...kcloaddbck", "...kcbdaoomck", "...klnnkkbnck",
            "..kmllccccclmk", "..kyyyyyyyyyak", ".kmtbbbbbbbtmmk", "..kkkkkkkkkkkk"],
        "defence_medal": [
            "...kkkkkkkkkk", "..krwrblbbrwrk", "..korwblbrwrck", "...krwclbwrk",
            "....kmwllwmk", "....kkyawwkk", "...kyhhhhyyak", "..kyyadyydayak",
            ".khyaadyhdaayak", ".khyayhhhhwayak", ".khyadywhydaaak", ".kyyaawwhydayak",
            "..kyaayyyaaydk", "...kyyyyyyadk", "....kdaaaadk", ".....kkkkkk"]
    }
    for name, rows in icons.items():
        sprite("item/"+name,[line.ljust(16,".") for line in rows],palette)
    for key,lo,mid,hi in [("cabinet","122437","213f59","34607a"),("velvet","140f24","1e1732","302449"),
            ("beacon","16a9bd","43e6e8","d9ffef")]:
        mat=canvas()
        for y in range(16):
            for x in range(16):
                fleck=noise(x,y,29)
                if key=="beacon":
                    ring=(x-7.5)**2+(y-7.5)**2
                    shade=hi if 24<=ring<=33 or ring<6 else mid if (x+y)%3==0 else lo
                else:
                    shade=hi if y==0 or fleck>96 else lo if y==15 or fleck<13 else mid
                mat[y][x]=rgba(shade)
        write("block/gallery_"+key,mat)
    pane=canvas()
    for x,y in [(1,4),(2,3),(3,2),(4,2),(2,5),(3,4),(12,13),(13,12)]:
        pane[y][x]=rgba("c3f5fa" if x%2 else "6bb4c6")
    write("block/gallery_crystal",pane)
    plaque=canvas(rgba("c18a4e"))
    box(plaque,1,1,14,14,"ffe398")
    for y,end in [(3,12),(7,11),(9,13),(11,9)]:
        box(plaque,3,y,end,y+int(y==3),"794634")
    write("block/gallery_caption",plaque)


def beam_art():
    # Deep niobium, ceramic and opposing enamel pole tips. Each texture tiles.
    for key,lo,mid,hi in [
            ("rf","173d64","286395","69acd1"),("sapphire","112942","184360","3883a5"),
            ("pole","882d2e","d85637","ffac6e"),("phase","0d697e","0cabc4","89f3ed"),
            ("platinum","768b99","b2c6d2","f0fbff"),("wave","082033","103249","76ede8")]:
        p=canvas()
        for y in range(16):
            for x in range(16):
                f=noise(x,y,8)
                shade=hi if y==0 or x==0 or f>96 else lo if x==15 or y==15 or f<8 else mid
                if key in ("pole","phase"):
                    shade=hi if y in (0,4,8,12) else lo if y%4==3 else mid
                elif key=="wave":
                    curve=[10,11,10,9,10,10,8,4,12,7,8,9,9,9,8,7]
                    shade=hi if y==curve[x] else mid if x%4==0 or y%4==0 else lo
                elif key=="platinum":
                    shade=(mid,hi,hi,mid,mid,mid,mid,lo,lo,mid,mid,mid,mid,hi,mid,lo)[x]
                    if y in (0,15):shade=mid
                elif x in (2,13) and y in (2,13):shade="bac8c7"
                p[y][x]=rgba(shade)
        write("block/beam_"+key,p)
    palette={"k":"0c192c","n":"193857","r":"af3d57","s":"ff7c76","p":"ffb9ce","d":"684632",
             "c":"1996ab","b":"4477a2","v":"a481f2","q":"6d54ba","l":"45e4e2","w":"eaffff",
             "a":"faa546","y":"ffe79a","m":"9aafbe","x":"47556c"}
    icons={
        "clinical_microcrystal":[
            "......kkkkkk",".....kmwwwmmk",".....kxmxxmxk","......kppxmk",".....kwcxpxmk",
            "....kwcpsspxmk","....kwbpwwpxmk","....kwcpppsxmk","....kwbsrsrxmk","....kwwbssrxmk",
            "....kwlwwlllmk","....kwlvwvlcmk","....kxcccccbmk",".....kmmmmmmk","......kkkkkk"],
        "femtosecond_target_map":[
            "....kkkkkkkkk","...kwwwwwwmmk","..kwlnnnnmnxk",".kwcnklwnnnmk",".kmbnllcnnkmk",
            ".kmbnncnkkcmk",".kmbnnkkllwmk",".kmbyysnclcmk",".kmbaysnncnmk",".kmbdnnkvncmk",
            ".kmbnnnqvvnmk",".kmwnnnnnnnmk",".kmwwmwwmwmmk","..kxxxxxxxxxk","...kkkkkkkkk"],
        "rebco_tape":[
            "......kkkkkk","....kkwwwwmmkk","...kwwmmmmmmxbk","..kwmkkkkkkmxbk",
            "..kmkbcccbbkxnk","..kxklwwwcbkxnk","..kxbkkkkkkbxnk","..kxbbccccbbnnk",
            "..kaxwwwwmmxxak","..kyaadbbdadaak","..kyaaaaaaaadk","..kccbbbbbbkk",".kwlkkkkkkk",
            "kwdcak","kkdak","..kk"],
        "screened_rebco":[
            ".......kkkk",".....kkwwwwkk","....kwccccccwk","...klckkkkkkclk",".kkllkvqvvvvkck",
            "kawlkvlwwllvknk","kylbkvqvvqvvknk","kyccckkkkkkkcck","kyqcllwwllccnkk","kaccbcccccbbkyk",
            ".kavqbbnnbqywk","..kayyaaaaaqk","...kkqqqqqkk",".....kkkkk","...........kyk","............k"],
        "screened_cladding":[
            ".........kkkk","........kwlwmk",".......kwkknxmk","......kwlwxmxkk",".....kwlmllck",
            "....kwlmwcck","...kwlmmbck","..kwwwmxbk","..kwxmxak..k",".kwbklak..kwk",".knbnak..klylk",
            ".kaccnk...kwk","..kyyk.....k","...kk"],
        "molecular_movie":[
            "","..kkkkkkkkkkkk",".kwwbwwbwwbwwmk",".kbbbbbbbbbbbxk",".knnllnnnnnnnnk",
            ".knlwwcnnyannnk",".knclcnnywynnck",".knnnmlnnaannnk",".knnnnmyannllnk",".knrrnnnmnclwnk",
            ".kpsspnnnvclcnk",".knrrnnnnnvnnnk",".kbbbbbbbbbbbxk",".kmmbmmbmmbmmxk","..kkkkkkkkkkkk"]
    }
    for key,rows in icons.items():
        sprite("item/"+key,[s.ljust(16,".") for s in rows+[""]*(16-len(rows))],palette)


def orbital_art():
    # Matte vacuum panels, rolled alloy, thermal seams, foil and dark blue gauges.
    for key,lo,mid,hi in [
        ("radiant","102337","284965","48849b"),("sky","147583","22bacc","affbf7"),
        ("titanium","526073","a3b4c7","e0eeee"),("midnight","0c1929","142c46","35526c"),
        ("blanket","9e532a","da8540","ffca6d"),("foil","6e5234","cdb399","fbe8c3"),
        ("scope","08132a","163559","65fff1")]:
        p=canvas()
        for y in range(16):
            for x in range(16):
                v=noise(x,y,27)
                c=mid
                if key=="radiant":
                    c=(lo,mid,mid,hi,mid,mid,mid,lo)[x%8]
                    if y==0 or y==15:c=lo
                    if y==1 and 2<x<13:c="699fa9"
                    if x in (1,14) and y in (1,14):c="f0d8a8"
                elif key=="scope":
                    c=mid if x%4==0 or y%4==0 else lo
                    if 13<(x-7)**2+(y-8)**2<=21 or x==7 and 2<=y<=13:c=hi
                    if (x,y) in ((4,3),(12,12),(5,7),(11,6)):c="ffb453"
                    if y==14 and x<10:c=hi
                elif key=="sky":
                    c=(lo,mid,hi,mid)[(x+y//8)%4] if 1<y<14 else lo
                    if y in (3,10):c=hi
                elif key in ("blanket","foil"):
                    c=hi if (x+y)%8==0 or v>87 else lo if (x-y)%8==0 or v<14 else mid
                    if x in (0,15):c=lo
                else:
                    c=lo if y==15 or x==15 else hi if y==0 or x==0 or v>95 else mid
                    if x in (2,13) and y in (2,13):c=lo
                p[y][x]=rgba(c)
        write("block/station_"+key,p)
    palette={"k":"0d1429","n":"192645","b":"2b4f7f","c":"2182a0","f":"35d8e2","w":"e0fcff",
             "v":"a696ff","p":"7057b4","z":"563e82","a":"ffb059","y":"ffe49b","s":"ae6033",
             "h":"ccdced","l":"8295a9","m":"3d546d","r":"ed735b"}
    icons={
        "orbital_germanium":[
            ".......kkkkk",".....kkwwwhlk","....kwwhhllllk","...kwhllllmmmk","...kwllmmmnmnk",
            "...kkmmnnbnnnk","...khknnbnnbbk","...klkkkkbbbnk","...klbmmlllnnk","...khhmmmlnnnk",
            "...kkwhhllnnnk","...kmbnnbbbmnk","....kmmmbmmnk",".....kkkkkkk"],
        "flight_specimen":[
            "........k",".......kwk","......kwwvk",".....kwwvvpk","....kkfwvvppk",
            "...kvkfwvvppk","..kwvkwfvppzk.k","..kfvkffvvpzkkwk","..kfppcfvvpzkwvk",
            "...kppcfvpzpvppk","....kpcvvzzppzk","...kkkzppzzzzkk","..kyaakzzkkaaaak",
            "..kssayyyyyyaask","...kkssssssskkk",".....kkkkkkk"],
        "orbital_sky_chart":[
            "...........k",".......k..kwk","......kwk..k","....knkwfk..kkkk","...kffkwk.kkfcck",
            "..kfnnckkkffnck","..knbkffwfnnbfk",".kfnkkfywafnnfk","kffknnrfafknnfk",
            "kcknncfwwcknfk","kkccffknknnfk","..kkknncnnfk","...knkkkkkk","..kkhhllllkk",
            ".kknmbffffbnkk","..kkkkkkkkkkk"],
        "isolation_blueprint":[
            "....kkkkkkkkk","...kwhhhhhhhhk","..kwkkkkkkkkhlk","..kfbnbnnnbnklk",
            "..kbbfybbbbnkk","..kfbywybbbnk","..kbbfybbbbnk","..kffcffccbnk","..kbbbnbbfank",
            "..kbcwwfbbynk","..kbbcfbbcbnk","..kffbbfffcnk",".kkkkkkkkkkk",
            "kwwwlhhhhhhlk","kllmmlmmlllmk",".kkkkkkkkkkk"]}
    for key,rows in icons.items():
        sprite("item/"+key,[s.ljust(16,".") for s in rows+[""]*(16-len(rows))],palette)


def generate():
    orbital_art()
    beam_art()
    gallery()
    engineering()
    polar_equipment()
    expedition()
    ocean()
    microgrid()
    lighting()
    isotope_art()
    fieldwork()
    instrument_finishes()
    detector_wp32()
    metrology_wp52()
    accelerator_wp57()
    megascience_wp63()
    ultimate_wp68()
    frontier_wp74()
    medicine_wp86()
    nobel_wp93()
    quantum_wp100()
    applied_wp107()
    centennial_wp114()
    history_wp120()
    precision_wp127()
    cosmos_wp134()
    engfrontier_wp146()
    grand20_wp152()
    quantumbio_wp158()
    civ22_wp164()
    architectural_finishes()
    village_climate()
    oncology()
    fusion_mcf_part1()
    fusion_icf_wp28()
    fusion_zpinch_craft_wp29()
    plant_part1()
    plant_part2_wp19()
    plant_part2_wp20()
    collider()
    fusion()
    fuel_cycle()
    particle_bench()
    cloud_chamber()
    applications()
    sprite("item/lab_notebook", [
        "................",
        "...kkkkkkkkkkk..",
        "..khhhhhhhhhhdk.",
        "..krdbbbbbbbbdk.",
        ".kwwdbbbybbbbdk.",
        "..krdbbywybbbdk.",
        "..krdbbywybbbdk.",
        ".kwwdbbwywbbbdk.",
        "..krdbwybywbbdk.",
        "..krdbbwwwbbbdk.",
        ".kwwdbbbbbbbbdk.",
        "..krddddddddddk.",
        "..kpppppppyypkk.",
        "..kwwwwwwwyywk..",
        "...kkkkkkkyykk..",
        "..........y.....",
    ], {"k": "101d2c", "h": "62d7eb", "d": "185679", "r": "237a91", "b": "2285ab",
        "w": "e6fdfe", "y": "ffc464", "p": "accccf"})
    # Brushed steel, enamel and windings share restrained edge highlights.
    for name, low, mid, high in [
            ("navy", "182a40", "304964", "506982"),
            ("satin", "738997", "a1b6c2", "d7e4eb"),
            ("winding", "763e2d", "ba6845", "e99d64"),
            ("pane", "7094ac22", "9cdbec16", "b5eff92a"),
            ("glass", "559ab5a0", "75c4dc42", "d4fcff98"),
            ("fluid", "18688ab0", "288ea4b0", "4ecbd2b0")]:
        p = canvas(rgba(mid))
        for y in range(16):
            if name == "winding":
                box(p, 0, y, 15, y, (low, high, mid, mid)[y % 4])
            elif y in (0, 1, 14, 15):
                box(p, 0, y, 15, y, high if y < 2 else low)
            elif name in ("satin", "glass", "fluid"):
                box(p, 3, y, 4, y, high)
                box(p, 12, y, 14, y, low)
            else:
                p[y][1], p[y][14] = rgba(high), rgba(low)
        write("block/lab_" + name, p)
    power_parts()
    reactor_parts()
    analysis_tools()
    shielding()
    instruments()
    sprite("item/lab_badge", [
        ".....OOOOOO.....",
        "...OOWWWSSSOO...",
        "..OWSBBBBBBSOO..",
        ".OWBBWCCBBCCBSO.",
        ".OSBCBBCCCCBCSO.",
        "OWBBCBCBBBCBCBSO",
        "OSBBBCBBBBBCBBSO",
        "OSBCCBBAABBCCBSO",
        "OSBCBBBAABBBCBSO",
        "OSBBCBBBBBBCBBSO",
        "OSBBCBCBBBCBCBSO",
        ".OSBCBBCCCCBWSO.",
        ".OSBBCCBBCCBBSO.",
        "..OSSBBBBBBSSO..",
        "...OOSSSSSSOO...",
        ".....OOOOOO.....",
    ], {"O": "162333", "S": "87a4b9", "W": "f3ffff", "C": "55dcf4",
        "B": "214664", "A": "ffd063"})


if __name__ == "__main__":
    generate()
