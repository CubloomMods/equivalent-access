"""Generates the mod's 16x16 item and block textures (original pixel art). Run: python make_textures.py"""
from PIL import Image
import os
out = os.path.join(os.path.dirname(__file__), '..', 'src/main/resources/assets/equivalent_access/textures/item')
def draw(rows, pal):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c in pal: im.putpixel((x, y), pal[c])
    return im
H = lambda s: tuple(int(s[i:i+2], 16) for i in (1, 3, 5)) + (255,)
pal = {'o': H('#382808'), 'p': H('#D8C898'), 'q': H('#C8B088'), 'g': H('#E8C060'), 'G': H('#B88830'), 'c': H('#5CC8E8'), 'C': H('#3A98C0')}
voucher = [
 "................", "................", "..oooooooooooo..", ".oppppppppppppo.", ".opGGGGGGGGGGpo.",
 ".opGppppppppGpo.", ".opGpppccpppGpo.", ".opGppcCCcppGpo.", ".opGppcCCcppGpo.", ".opGpppccpppGpo.",
 ".opGppppppppGpo.", ".opGGGGGGGGGGpo.", ".oqqqqqqqqqqqqo.", "..oooooooooooo..", "................", "................"]
scroll = [
 "................", "...oooooooooo...", "..ogppppppppgo..", "..ogpqqqqqqpgo..", "...oppppppppo...",
 "...opqcqqqcpo...", "...oppqcqcppo...", "...opqqcqqpo....".ljust(16, '.'), "...oppqcqcppo...", "...opqcqqqcpo...",
 "...oppppppppo...", "..ogpqqqqqqpgo..", "..ogppppppppgo..", "...oooooooooo...", "................", "................"]
contract = [
 "................", "..oooooooooo....", ".ogppppppppoo...", ".ogpGGGGGGpogo..", ".ogppppppppoopo.",
 ".ogpGGGGppppoo..".ljust(16,'.'), ".ogppppppppo....", ".ogpGGGGGpppo...".ljust(16,'.'), ".ogppppppppo....", ".ogpppcCcpppo...".ljust(16,'.'),
 ".ogppcCCCcppo...".ljust(16,'.'), ".ogpppcCcpppo...".ljust(16,'.'), ".ogppppppppoo...", "..ooooooooooo...", "................", "................"]
V = H('#8A6CD8'); v = H('#5A3CA8')
pal2 = dict(pal, V=V, v=v)
sigil = [
 "................", ".....oooooo.....", "...oovVVVVvoo...", "..ovVvvVVvvVvo..", ".ovVvooVVoovVvo.", ".ovVoVVVVVVoVvo.",
 ".ovVoVVccVVoVvo.", ".ovVoVVccVVoVvo.".replace('cc','CC'), ".ovVoVVVVVVoVvo.", ".ovVvooVVoovVvo.", "..ovVvvVVvvVvo..", "...oovVVVVvoo...",
 ".....oooooo.....", "................", "................", "................"]
compass = [
 "................", ".....oooooo.....", "...ooggGGggoo...", "..ogGppppppGgo..", ".ogGpppqppppGgo.", ".ogpppcqqpppGgo.",
 ".ogpppcCqqppGgo.", ".ogppqqCCcppGgo.", ".ogpqqCcpppGgo..".ljust(16,'.'), ".ogGpqpppppGgo..".ljust(16,'.'), "..ogGppppppGgo..", "...ooggGGggoo...",
 ".....oooooo.....", "................", "................", "................"]
os.makedirs(out, exist_ok=True)
draw(sigil, pal2).save(os.path.join(out, 'summon_sigil.png'))
draw(compass, pal2).save(os.path.join(out, 'surveyor_compass.png'))
draw(contract, pal).save(os.path.join(out, 'generator_deed.png'))
TIER = {'bronze': ('#B87333', '#8A5522', '#E8D0A8'), 'silver': ('#C8D0D8', '#8892A0', '#E8ECF0'),
        'gold': ('#E8C060', '#B88830', '#F4E4A8'), 'platinum': ('#8AD8D0', '#4A9890', '#D8F4F0'), 'diamond': ('#5CC8E8', '#2A88B0', '#D0F0FF')}
for t, (edge, dark, paper) in TIER.items():
    tp = dict(pal, G=H(edge), o=H(dark), p=H(paper), q=H(edge))
    draw(voucher, tp).save(os.path.join(out, 'coin_voucher_%s.png' % t))
draw(scroll, pal).save(os.path.join(out, 'knowledge_scroll.png'))
print('textures written')

import random
block_out = os.path.join(os.path.dirname(__file__), '..', 'src/main/resources/assets/equivalent_access/textures/block')
os.makedirs(block_out, exist_ok=True)

def grain(colour, noise, seed, planks=False):
    """A 16x16 tile of one colour with a little speckle, and plank seams for wood."""
    rng = random.Random(seed)
    im = Image.new('RGBA', (16, 16))
    base = H(colour)
    for y in range(16):
        row = rng.randint(-noise, noise)
        for x in range(16):
            n = rng.randint(-noise, noise) // 2 + (row if planks else 0)
            if planks and y % 4 == 3:
                n -= 14
            im.putpixel((x, y), tuple(max(0, min(255, c + n)) for c in base[:3]) + (255,))
    return im

TABLE = {'wood': grain('#4A3018', 10, 1, True), 'shelf': grain('#6B4A28', 10, 2, True),
         'leather': grain('#7A2E24', 7, 3), 'cover': grain('#382808', 5, 4), 'iron': grain('#C4C4C8', 14, 5),
         'gold': grain('#E8C060', 14, 6), 'pages': grain('#E8DCB0', 4, 7)}
for y in (6, 8, 10):
    for x in (5, 6, 9, 10):
        TABLE['pages'].putpixel((x, y), H('#6A5030'))
TABLE['top'] = TABLE['wood'].copy()
TABLE['top'].paste(TABLE['leather'].crop((2, 2, 14, 14)), (2, 2))
for name, image in TABLE.items():
    image.save(os.path.join(block_out, 'codex_table_%s.png' % name))

tablet_icon = [
    "................", "..oooooooooooo..", ".oGGggggggggGGo.", ".oGgwwwwwwwwgGo.",
    ".ogwIppppppIwgo.", ".ogwpiiiiiipwgo.", ".ogwpppeepppwgo.", ".ogwppeccEppwgo.",
    ".ogwppecCeppwgo.", ".ogwpppeepppwgo.", ".ogwpiiiiiipwgo.", ".ogwIppppppIwgo.",
    ".oGgwwwwwwwwgGo.", ".oGGggggggggGGo.", "..ooooooorrooo..", ".........rr....."]
tablet_pal = {'o': H('#24160A'), 'w': H('#4A3018'), 'G': H('#E8C060'), 'g': H('#B88830'), 'p': H('#E8DCB0'),
              'i': H('#6A5030'), 'I': H('#C4C4C8'), 'e': H('#14584C'), 'c': H('#2CCDB1'), 'C': H('#1A8A74'),
              'E': H('#A8F8E8'), 'r': H('#7A2E24')}
draw(tablet_icon, tablet_pal).save(os.path.join(out, 'codex_tablet.png'))

# the face of the held model covers x 2..14 and y 1..15 of its texture
face = grain('#4A3018', 8, 8)
face.paste(grain('#E8DCB0', 4, 9).crop((0, 0, 8, 10)), (4, 3))
for y, left, right in ((4, 6, 10), (12, 5, 11)):
    for x in range(left, right):
        face.putpixel((x, y), H('#6A5030'))
face.save(os.path.join(out, 'codex_tablet_face.png'))
gem = grain('#1F9C86', 16, 10)
gem.paste(H('#A8F8E8'), (7, 6, 8, 8))
gem.save(os.path.join(out, 'codex_tablet_gem.png'))
