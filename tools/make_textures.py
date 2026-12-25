"""Generates the two 16x16 item textures (original pixel art). Run: python make_textures.py"""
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
