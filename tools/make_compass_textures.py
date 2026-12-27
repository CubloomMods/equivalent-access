"""Draws the default compass art, three 32x32 layers for each look. Run: python make_compass_textures.py"""
import math
import os
import struct
import zlib

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets',
                   'equivalent_access', 'textures', 'item', 'compass')


def hx(s):
    return tuple(int(s[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


GOLD = ('#2a1a06', '#fff0a0', '#dca82c', '#8c5c10')
IRON = ('#1c1e22', '#f0f4f8', '#a8b0ba', '#5c636e')
WOOD = ('#24150a', '#d0a468', '#9a6c38', '#5c3c1c')
COPPER = ('#2e120a', '#ffb08a', '#c86844', '#7c3420')
STONE = ('#1e1d1b', '#b8b4a8', '#848074', '#4e4b44')
SEA = ('#08262a', '#c8f4e4', '#62b4a2', '#2c6c68')
SCULK = ('#04090c', '#3adce0', '#163c48', '#0a2028')
PURPLE = ('#160c22', '#d0a8f0', '#7c54a8', '#442c64')

# look: case shape, metal, dial pattern, dial colours, needle shape, needle colours
LOOKS = {
    'village_plains': ('ring', GOLD, 'plain', '#efe4bc', '#d8c890', 'diamond', '#ff3020', '#5a554e'),
    'village_desert': ('rope', COPPER, 'sun', '#f0d488', '#e0b85c', 'spear', '#2a54b0', '#8a4a20'),
    'village_savanna': ('rope', WOOD, 'sun', '#d8963c', '#b87428', 'arrow', '#f4ecd0', '#4c2a12'),
    'village_snowy': ('octagon', IRON, 'stars', '#dcf0f8', '#7cb0d8', 'arrow', '#1c5aa8', '#46525e'),
    'village_taiga': ('petals', WOOD, 'leaves', '#24584a', '#3c7c66', 'leaf', '#f0d080', '#d8d4c0'),
    'desert_pyramid': ('square', GOLD, 'checker', '#e0982c', '#c87820', 'sword', '#f4f8ff', '#3060b0'),
    'jungle_pyramid': ('petals', STONE, 'leaves', '#2c6a30', '#54a43c', 'leaf', '#ffe05a', '#e8e4d0'),
    'swamp_hut': ('cog', WOOD, 'waves', '#44523a', '#66744c', 'bone', '#e8e4c8', '#b0a884'),
    'igloo': ('ring', IRON, 'bricks', '#e8f6fc', '#aad0e8', 'spear', '#2c6cb8', '#5c6a78'),
    'ocean_ruin_cold': ('cog', SEA, 'waves', '#1c4c78', '#4c84b0', 'trident', '#d8f0f4', '#8cb0b8'),
    'ocean_ruin_warm': ('cog', COPPER, 'waves', '#1c94a0', '#70d8d0', 'trident', '#ffd880', '#f0e0c0'),
    'trail_ruins': ('octagon', COPPER, 'bricks', '#b87858', '#8c5438', 'arrow', '#f4e4c0', '#4c2a1c'),
    'ruined_portal': ('spikes', PURPLE, 'bricks', '#2c1c3c', '#54306c', 'diamond', '#e070f0', '#6c5080'),
    'monument': ('spikes', SEA, 'waves', '#1c6c88', '#6cc8d8', 'trident', '#ffa050', '#f0e0c0'),
    'shipwreck': ('rope', WOOD, 'waves', '#2c6488', '#5c94b4', 'spear', '#f0e8d0', '#8c6c4c'),
    'buried_treasure': ('square', WOOD, 'sun', '#e8d498', '#d0b870', 'bone', '#c02818', '#6c1c10'),
    'ancient_city': ('ring', SCULK, 'stars', '#0a1c24', '#2ad8d0', 'bone', '#d8f4ec', '#7ab0b0'),
    'stronghold': ('octagon', STONE, 'rings', '#1c4c40', '#2c7c60', 'sword', '#c8ffa8', '#70808a'),
    'trial_chambers': ('cog', COPPER, 'checker', '#4c6c60', '#3c5850', 'sword', '#ffd860', '#c87840'),
    'mineshaft': ('square', STONE, 'bricks', '#6c5438', '#4c3824', 'arrow', '#e8e8e8', '#8c8c8c'),
    'mansion': ('square', WOOD, 'checker', '#4c2c6c', '#62408a', 'arrow', '#f0e0ff', '#a890c0'),
    'pillager_outpost': ('cog', IRON, 'bricks', '#b8a478', '#8c7850', 'arrow', '#c02818', '#3c3428'),
    'fortress': ('cog', STONE, 'bricks', '#6c1c14', '#340c0c', 'sword', '#ffc840', '#c85420'),
    'bastion_remnant': ('octagon', GOLD, 'bricks', '#3c3438', '#262024', 'sword', '#ffe070', '#a87c20'),
    'nether_fossil': ('spikes', STONE, 'plain', '#5c3c30', '#4c3028', 'bone', '#f0ecd8', '#c0b898'),
    'end_city': ('spikes', PURPLE, 'stars', '#e0e0a4', '#8c54b0', 'spear', '#8a2ab0', '#40104a'),
}
LOOKS['default'] = LOOKS['village_plains']


def shape(kind, dx, dy):
    """Whether a pixel is inside the case."""
    d = math.hypot(dx, dy)
    a = math.atan2(dy, dx)
    if kind == 'square':
        return max(abs(dx), abs(dy)) <= 15.2
    if kind == 'octagon':
        return max(abs(dx), abs(dy), (abs(dx) + abs(dy)) * .707) <= 15.4
    if kind == 'cog':
        return d <= (16 if int((a + math.pi) / (math.pi / 8) + .5) % 2 == 0 else 14)
    if kind == 'spikes':
        return d <= 13.6 + 2.6 * max(0, math.cos(a * 8)) ** 6
    if kind == 'petals':
        return d <= 14.2 + 1.8 * abs(math.cos(a * 3))
    return d <= 15.6


def blank():
    return [[(0, 0, 0, 0)] * 32 for _ in range(32)]


def case_layer(kind, metal):
    o, hi, mid, lo = [hx(c) for c in metal]
    img = blank()
    body = {(x, y) for y in range(32) for x in range(32) if shape(kind, x - 15.5, y - 15.5)}
    for x, y in body:
        dx, dy = x - 15.5, y - 15.5
        d, a = math.hypot(dx, dy), math.atan2(dy, dx)
        if d <= 11:
            continue
        lit = -(dx + dy) / (d or 1)
        c = o
        if d > 12:
            c = hi if lit > .55 else mid if lit > -.6 else lo
            if kind == 'rope' and int((a + math.pi) * 9 / math.pi + (d > 14)) % 2:
                c = lo if lit < .55 else mid
            if kind == 'ring' and 13.4 < d < 14.2:
                c = lo if lit > 0 else hi
            if kind == 'square' and abs(abs(dx) - 12) < 1.6 and abs(abs(dy) - 12) < 1.6:
                c = hi
            if kind == 'octagon' and int(a * 4 / math.pi + 8.5) % 2 == 0 and 13 < d < 14.5:
                c = lo
        if any((x + i, y + j) not in body for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1))):
            c = o
        img[y][x] = c
    return img


def dial_layer(pattern, first, second):
    a_colour, b_colour = hx(first), hx(second)
    img = blank()
    for y in range(32):
        for x in range(32):
            dx, dy = x - 15.5, y - 15.5
            d = math.hypot(dx, dy)
            if d > 11:
                continue
            a = math.atan2(dy, dx)
            alt = {
                'plain': False,
                'waves': int(y + 2 * math.sin(x * .8)) % 5 == 0,
                'bricks': y % 5 == 0 or (x + (y // 5) * 4) % 8 == 0,
                'stars': (x * 13 + y * 7) % 29 == 0,
                'rings': int(d) % 4 == 0,
                'sun': int((a + math.pi) * 8 / math.pi) % 2 == 0,
                'checker': (x // 4 + y // 4) % 2 == 0,
                'leaves': (x + y) % 7 == 0 or ((x - y) % 9 == 0 and d > 4),
            }[pattern]
            c = b_colour if alt else a_colour
            if d > 9.6 and dx + dy < -4:
                c = tuple(v * 3 // 4 for v in c[:3]) + (255,)
            img[y][x] = c
    return img


def needle_layer(kind, north, south, hub):
    """The needle pointing up, with its hub."""
    reach = 10.3
    pixels = {}
    for y in range(32):
        for x in range(32):
            t, q = 15.5 - y, x - 15.5
            aq = abs(q)
            if abs(t) > reach + .4:
                continue
            if kind == 'diamond':
                hit = aq <= 3 * (1 - abs(t) / (reach + 1)) + .2
            elif kind == 'arrow':
                hit = aq <= .8 or (t > reach - 6 and aq <= (reach - t) * .75 + .3) or (
                    t < -reach + 5 and (t + reach) * .5 - .4 <= aq <= 2.8)
            elif kind == 'spear':
                hit = aq <= .8 or (t > 2 and aq <= 2.8 * math.sin(math.pi * min(1, (t - 2) / (reach - 2))) + .4)
            elif kind == 'trident':
                hit = aq <= .8 or (reach - 7 < t < reach - 5 and aq <= 4.4) or (t >= reach - 6 and abs(aq - 3.6) <= .8)
            elif kind == 'sword':
                hit = (t > -3 and aq <= 1.7 * min(1, (reach - t) / 4) + .2) or (-4.5 < t < -2.5 and aq <= 4.4) or (
                    t <= -4 and aq <= .9) or math.hypot(t + reach - 1, q) <= 1.6
            elif kind == 'leaf':
                hit = aq <= 3.4 * math.sin(max(0, math.pi * (t + reach) / (2 * reach))) + .2
            else:
                hit = aq <= 1 or any(math.hypot(t - s * (reach - 1.3), q - k * 1.6) <= 1.7
                                     for s in (1, -1) for k in (1, -1))
            if hit:
                pixels[x, y] = (hx(north if t > 0 else south), q > 0)
    img = blank()
    for x, y in pixels:
        for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if (x + i, y + j) not in pixels:
                img[y + j][x + i] = hx('#14100c')
    for (x, y), (c, side) in pixels.items():
        img[y][x] = c if side else tuple(v * 3 // 5 for v in c[:3]) + (255,)
    for y in range(14, 18):
        for x in range(14, 18):
            if (x, y) not in ((14, 14), (17, 14), (14, 17), (17, 17)):
                img[y][x] = hx(hub)
    return img


def save(path, img):
    height, width = len(img), len(img[0])
    def chunk(kind, data):
        return struct.pack('>I', len(data)) + kind + data + struct.pack('>I', zlib.crc32(kind + data))

    raw = b''.join(b'\0' + b''.join(bytes(p) for p in row) for row in img)
    with open(path, 'wb') as out:
        out.write(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0))
                  + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))


for look, (case, metal, pattern, first, second, needle, north, south) in LOOKS.items():
    folder = os.path.join(OUT, look)
    os.makedirs(folder, exist_ok=True)
    save(os.path.join(folder, 'case.png'), case_layer(case, metal))
    save(os.path.join(folder, 'dial.png'), dial_layer(pattern, first, second))
    save(os.path.join(folder, 'needle.png'), needle_layer(needle, north, south, metal[1]))
print(len(LOOKS), 'looks written')

SPRITES = os.path.join(OUT, '..', '..', 'gui', 'sprites', 'compass')


def panel(size, fill, edge, top=None):
    """A square with a one pixel edge, and a lighter line under its top edge."""
    img = [[hx(fill)] * size for _ in range(size)]
    for i in range(size):
        img[0][i] = img[size - 1][i] = img[i][0] = img[i][size - 1] = hx(edge)
        if top and 0 < i < size - 1:
            img[1][i] = hx(top)
    return img


def ribbon():
    """A white cloth with a notch in its end, tinted by the game."""
    img = [[hx('#ffffff')] * 20 for _ in range(20)]
    for y in range(20):
        for x in range(max(0, 5 - abs(y - 10))):
            img[y][x] = (0, 0, 0, 0)
    return img


os.makedirs(SPRITES, exist_ok=True)
for name, image, border in (
        ('board', panel(16, '#2e1d10', '#c9a03c'), 2),
        ('search', panel(8, '#1c1109', '#5a4020'), 1),
        ('plank', panel(8, '#5a3a1c', '#24150a', '#6e4a26'), 2),
        ('plank_owned', panel(8, '#8a5a2a', '#24150a', '#a87238'), 2),
        ('drawer', panel(8, '#503018', '#5a4020'), 1),
        ('drawer_open', panel(8, '#503018', '#c9a03c'), 1),
        ('ribbon', ribbon(), 0)):
    save(os.path.join(SPRITES, name + '.png'), image)
    if border:
        with open(os.path.join(SPRITES, name + '.png.mcmeta'), 'w', newline='\n') as meta:
            meta.write('{"gui":{"scaling":{"type":"nine_slice","width":%d,"height":%d,"border":%d}}}\n'
                       % (len(image[0]), len(image), border))
print('sprites written')
