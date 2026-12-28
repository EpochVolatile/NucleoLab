"""Render the First Light project badge on the same pixel grid as the game sprites."""
from math import cos, hypot, sin, tau
from pathlib import Path

import generate_textures as art

ink = '050c20'
white = 'efffff'
cyan = '56fff4'
gold = 'ffcc70'


def badge():
    img = art.canvas(w=64, h=64)

    def dot(x, y, color):
        if 0 <= x < 64 and 0 <= y < 64:
            img[y][x] = art.rgba(color)

    def star(x, y, size, color):
        for i in range(-size, size + 1):
            dot(x, y + i, color)
            dot(x + i, y, color)
        dot(x, y, white)

    def orbit(front):
        for edge, color in [(1, '994525' if front else '853e32'), (0, 'fff6b6' if front else 'ffaa52')]:
            for i in range(850):
                angle = tau * i / 850
                if (sin(angle) > 0) != front:
                    continue
                u, v = 33 * cos(angle), 11.4 * sin(angle)
                x, y = round(31.5 + .884 * u + .468 * v), round(33 - .468 * u + .884 * v)
                dot(x, y + edge, color)

    # The backdrop and rear half of the copper orbit.
    for y in range(64):
        for x in range(64):
            d = int(hypot(x - 31.5, y - 22) / 6)
            dot(x, y, ['0b8d9d', '096683', '104661', '0d3052', '0e2342', '0c1a34', '08142b', '070f23'][min(7, d)])
    for x, y in [(6, 24), (14, 15), (49, 7), (22, 6), (36, 60), (12, 56), (55, 37), (48, 14), (25, 58)]:
        dot(x, y, '50b8ce')
    star(9, 11, 2, gold)
    star(44, 10, 1, cyan)
    star(54, 51, 2, cyan)
    orbit(False)

    # Isometric cutaway. The two faces use different copper and enamel ramps.
    for x in range(10, 54):
        a = abs(x - 31.5)
        rise = int(a / 2)
        top, seam = 13 + rise, 34 - rise
        right = x >= 32
        for y in range(top - 1, seam + 23):
            k = y - seam
            if y < top or k >= 21 or a > 20:
                c = ink
            elif k <= 0:
                c = 'fbfeee' if k == 0 or y == top else 'b1cbd6'
                if 15 < a + 2 * abs(y - 23.5) < 19:
                    c = '49718a'
            else:
                c = ('20314e' if right else '394e6e')
                if k in (1, 2, 18, 19):
                    c = '43597a' if right else '72879a'
                if k in (3, 8, 13, 17, 20):
                    c = ink
                if k in (9, 12):
                    c = '0aa4bc'
                if k in (10, 11):
                    c = cyan if right else white
                if int(a) in (0, 1, 2, 3, 4, 15, 16, 17, 18, 19):
                    c = 'ae4023' if right else 'ff8748'
                    if k in (1, 2, 18) or int(a) in (1, 16):
                        c = 'ff9248' if right else 'ffcc75'
                    if k in (5, 15, 19, 20):
                        c = '70293a'
                    if k in (9, 10, 11, 12):
                        c = '294663' if right else '638197'
                if int(a) in (0, 5, 14, 19):
                    c = ink
                if 7 <= a <= 12 and k in (5, 6, 15):
                    c = '91adbc' if right else 'd5e6e3'
            dot(x, y, c)

    # Concentric pole pieces and an exposed luminous core.
    for y in range(10, 35):
        for x in range(12, 52):
            dx, dy = x - 31.5, y - 22
            radius = hypot(dx, dy * 2)
            if radius > 14.6:
                continue
            c = ink
            if radius < 13.4:
                c = 'cd6131' if dy > 0 else gold
            if radius < 11.6:
                c = ink
            if radius < 9.6:
                c = '00a7be'
            if radius < 7:
                c = cyan
            if radius < 4:
                c = white
            dot(x, y, c)
    for y in range(3, 23):
        for x in range(26, 38):
            d = abs(x - 31.5)
            if d < 1 and y > 5:
                dot(x, y, white)
            elif d < 2 and y > 8:
                dot(x, y, cyan)
            elif d < 3 and y > 13:
                dot(x, y, '03b4ca')
            elif d < 4 and y > 16:
                dot(x, y, '067b9e')
    star(31, 9, 4, cyan)
    star(32, 9, 4, white)
    star(24, 13, 1, cyan)
    orbit(True)
    star(54, 30, 3, gold)
    star(54, 30, 1, white)
    star(8, 45, 1, gold)
    return img


if __name__ == '__main__':
    art.ROOT = Path(__file__).resolve().parents[1] / 'docs' / 'images'
    px = badge()
    art.write('nucleolab', [[p for p in row for _ in range(8)] for row in px for _ in range(8)])
