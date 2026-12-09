"""TaCZ Armoury: pegboard textures (tan hardboard and steel), 16 x 16.

Four front variants per colour (the block picks one at random), all on the same 4 x 4 hole grid and the same dark
seam on the right and bottom, so panels side by side still tile:
  0 clean        1 scuffed (rubbed patches, scratches)
  2 stained      (a damp / oil stain, drips or rust under some holes)
  3 marked       (a painted tool outline, a strip of tape)
plus a back (holes through, a brace across) and an edge (grain / brushed metal), so the panel looks right from every
side and in the hand.
Run: python3 tacz-armoury/tools/gen_pegboard.py"""
import os
import random
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'tacz_armoury', 'textures', 'block')
HOLES = (1, 5, 9, 13)

PAL = {
    'tan': dict(base=(180, 118, 72), seam=(94, 47, 33), hole=(14, 6, 12), lip=(48, 20, 24), lit=(150, 98, 84),
                scuff=(206, 150, 100), stain=(120, 72, 44), drip=(104, 58, 36), back=(126, 84, 52), brace=(98, 62, 38),
                edge=(128, 83, 49), tape=(150, 152, 150), paint=(226, 222, 206)),
    'steel': dict(base=(168, 176, 192), seam=(54, 58, 84), hole=(2, 2, 10), lip=(18, 18, 34), lit=(106, 110, 136),
                  scuff=(206, 214, 228), stain=(126, 132, 148), drip=(150, 92, 52), back=(118, 124, 136),
                  brace=(88, 92, 104), edge=(122, 128, 142), tape=(222, 184, 36), paint=(236, 236, 230)),
}


def c(v):
    return max(0, min(255, int(v)))


def jit(rng, col, a=6):
    d = rng.randint(-a, a)
    return (c(col[0] + d + rng.randint(-2, 2)), c(col[1] + d + rng.randint(-2, 2)), c(col[2] + d + rng.randint(-2, 2)), 255)


def mix(a, b, t):
    return (c(a[0] * (1 - t) + b[0] * t), c(a[1] * (1 - t) + b[1] * t), c(a[2] * (1 - t) + b[2] * t), 255)


def is_hole(x, y):
    return any(hx <= x <= hx + 1 for hx in HOLES) and any(hy <= y <= hy + 1 for hy in HOLES)


def board(rng, p, grain):
    im = Image.new('RGBA', (16, 16))
    px = im.load()
    for y in range(16):
        tone = rng.randint(-4, 4) if grain else 0           # hardboard: faint horizontal grain
        for x in range(16):
            px[x, y] = jit(rng, (p['base'][0] + tone, p['base'][1] + tone, p['base'][2] + tone), 5)
    return im


def holes(px, p, rng):
    for hy in HOLES:
        for hx in HOLES:
            px[hx, hy] = jit(rng, p['hole'], 3)
            px[hx + 1, hy] = jit(rng, p['hole'], 3)
            px[hx, hy + 1] = jit(rng, p['lip'], 4)             # the hole's lower lip catches some light
            px[hx + 1, hy + 1] = jit(rng, p['lit'], 6)


def seam(px, p, rng):
    for i in range(16):
        px[15, i] = jit(rng, p['seam'], 4)
        px[i, 15] = jit(rng, p['seam'], 4)


def front(colour, v, rng):
    p = dict(PAL[colour])
    shift = (0, 10, -12, -4)[v]                              # each variant its own shade: faded, darker, ...
    p['base'] = tuple(c(x + shift) for x in p['base'])
    im = board(rng, p, colour == 'tan')
    px = im.load()
    if v == 1:                                               # scuffed: rubbed patches and scratches
        for _ in range(3):
            cx, cy, r = rng.randint(1, 13), rng.randint(1, 13), rng.randint(2, 3)
            for y in range(cy - r, cy + r + 1):
                for x in range(cx - r, cx + r + 1):
                    if 0 <= x < 15 and 0 <= y < 15 and (x - cx) ** 2 + (y - cy) ** 2 <= r * r and rng.random() < 0.7:
                        px[x, y] = mix(px[x, y], p['scuff'], 0.45)
        for _ in range(5):
            x, y, dx = rng.randint(0, 10), rng.randint(0, 14), rng.choice((1, 1, -1))
            for k in range(rng.randint(3, 5)):
                if 0 <= x < 15 and 0 <= y < 15:
                    px[x, y] = mix(px[x, y], p['scuff'], 0.7)
                x += 1
                y += dx if rng.random() < 0.4 else 0
    elif v == 2:                                             # stained: a blotch, and drips under some holes
        cx, cy, r = rng.randint(4, 10), rng.randint(4, 10), rng.randint(4, 5)
        for y in range(15):
            for x in range(15):
                d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
                if d < r + rng.random():
                    px[x, y] = mix(px[x, y], p['stain'], 0.45 if d < r - 1 else 0.25)
        for hx in HOLES:
            for hy in HOLES:
                if rng.random() < 0.3:
                    for k in range(2, rng.randint(3, 4)):
                        if hy + k < 15:
                            px[hx + rng.randint(0, 1), hy + k] = mix(px[hx, hy + k], p['drip'], 0.6)
    elif v == 3:                                             # marked: a painted tool outline and a strip of tape
        x0, y0 = rng.choice(((3, 3), (7, 3), (3, 7)))
        w, h = 6, rng.choice((5, 6))
        for x in range(x0, x0 + w + 1):
            for y in (y0, y0 + h):
                if x < 15 and y < 15 and rng.random() < 0.85:
                    px[x, y] = mix(px[x, y], p['paint'], 0.32)
        for y in range(y0, y0 + h + 1):
            for x in (x0, x0 + w):
                if x < 15 and y < 15 and rng.random() < 0.85:
                    px[x, y] = mix(px[x, y], p['paint'], 0.32)
        ty = rng.choice((0, 12))
        tx = rng.randint(0, 8)
        for x in range(tx, tx + rng.randint(4, 6)):
            for y in (ty, ty + 1):
                if y < 15:
                    t = p['tape']
                    if colour == 'steel' and (x + y) % 4 >= 2:
                        t = (30, 30, 28)                     # hazard stripes
                    px[x, y] = jit(rng, t, 4)
    else:                                                    # clean: a little shading towards the bottom
        for y in range(11, 15):
            for x in range(15):
                px[x, y] = mix(px[x, y], p['seam'], 0.05 * (y - 10))
    holes(px, p, rng)
    seam(px, p, rng)
    return im


def back(colour, rng):
    p = PAL[colour]
    im = Image.new('RGBA', (16, 16))
    px = im.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = jit(rng, p['back'], 7)
    for x in range(16):                                      # a brace across the middle
        for y in (7, 8):
            px[x, y] = jit(rng, p['brace'], 4)
        px[x, 6] = mix(px[x, 6], p['brace'], 0.4)
    for hy in HOLES:
        for hx in HOLES:
            if 6 <= hy <= 8:
                continue
            for dx in (0, 1):
                for dy in (0, 1):
                    px[hx + dx, hy + dy] = jit(rng, p['hole'], 3)
    for i in range(16):
        for e in ((0, i), (15, i), (i, 0), (i, 15)):
            px[e] = mix(px[e], p['seam'], 0.5)
    return im


def edge(colour, rng):
    p = PAL[colour]
    im = Image.new('RGBA', (16, 16))
    px = im.load()
    for y in range(16):
        band = rng.randint(-8, 8)
        for x in range(16):
            px[x, y] = jit(rng, (p['edge'][0] + band, p['edge'][1] + band, p['edge'][2] + band), 4)
    for x in range(16):                                      # layered: lighter face, darker core
        for y in range(16):
            if x in (0, 15) or y in (0, 15):
                px[x, y] = mix(px[x, y], p['base'], 0.5)
    return im


def main():
    rng = random.Random(20261208)
    for colour in PAL:
        for v in range(4):
            front(colour, v, rng).save(os.path.join(OUT, f'pegboard_{colour}_{v}.png'))
        back(colour, rng).save(os.path.join(OUT, f'pegboard_{colour}_back.png'))
        edge(colour, rng).save(os.path.join(OUT, f'pegboard_{colour}_edge.png'))
    print('pegboard textures ->', os.path.normpath(OUT))


if __name__ == '__main__':
    main()
