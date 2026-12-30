"""Draws the Codex's four styles from their colour tables.

Minecraft is the mod's own look; the others are built-in resource packs. Run from the repository
root after changing a colour or a shape: python tooling/styles/make.py
"""

import json
import os
from PIL import Image, ImageDraw

RES = "src/main/resources"
OWN = RES + "/assets/equivalent_access"
PACKS = RES + "/resourcepacks"

# name: colours. Words on the window and on its sheets read on `sheet`; button words on `btn`.
STYLES = {
    "minecraft": dict(
        sheet=(198, 198, 198), edge=(85, 85, 85), text=(63, 63, 63), title=(48, 48, 48), muted=(88, 88, 88),
        disabled=(125, 125, 125), good=(32, 110, 32), bad=(160, 36, 28), accent=(138, 46, 30), line=(130, 130, 130),
        card=(218, 218, 218), cardoff=(178, 178, 178), track=(55, 55, 55), fill=(90, 175, 70), full=(232, 176, 40),
        next=(66, 126, 196), silver=(228, 232, 240), copper=(190, 110, 56), slot=(139, 139, 139), slotdark=(55, 55, 55),
        slotlight=(255, 255, 255), btn=(108, 108, 108), btnedge=(0, 0, 0), btntext=(255, 255, 255), btnoff=(160, 160, 160),
        field=(232, 232, 232), fieldedge=(85, 85, 85), tab=(198, 198, 198), taboff=(110, 110, 110), shown=(236, 236, 236),
        showntext=(48, 48, 48), mine=(232, 214, 160), focus=(20, 20, 20)),
    "archive": dict(
        sheet=(233, 217, 176), edge=(150, 120, 80), text=(56, 40, 8), title=(56, 40, 8), muted=(118, 94, 70),
        disabled=(156, 134, 104), good=(62, 110, 40), bad=(150, 50, 34), accent=(138, 46, 30), line=(150, 124, 90),
        card=(216, 196, 148), cardoff=(204, 188, 150), track=(56, 40, 8), fill=(120, 170, 80), full=(226, 178, 66),
        next=(90, 140, 190), silver=(236, 238, 244), copper=(184, 106, 52), slot=(79, 47, 27), slotdark=(30, 18, 10),
        slotlight=(160, 120, 60), btn=(80, 48, 26), btnedge=(30, 18, 10), btntext=(240, 224, 184), btnoff=(200, 184, 146),
        field=(244, 232, 200), fieldedge=(128, 104, 80), tab=(233, 217, 176), taboff=(80, 48, 26), shown=(244, 232, 200),
        showntext=(56, 40, 8), mine=(244, 228, 180), focus=(138, 46, 30)),
    "brass": dict(
        sheet=(58, 40, 28), edge=(112, 70, 28), text=(255, 240, 205), title=(255, 212, 120), muted=(196, 166, 116),
        disabled=(146, 120, 84), good=(130, 210, 140), bad=(255, 140, 110), accent=(255, 160, 100), line=(160, 112, 58),
        card=(104, 72, 48), cardoff=(78, 55, 38), track=(30, 20, 14), fill=(96, 190, 160), full=(255, 200, 80),
        next=(100, 160, 220), silver=(222, 226, 236), copper=(214, 126, 62), slot=(88, 62, 42), slotdark=(34, 22, 14),
        slotlight=(176, 124, 62), btn=(214, 162, 78), btnedge=(112, 70, 28), btntext=(62, 36, 14), btnoff=(120, 92, 62),
        field=(240, 224, 184), fieldedge=(214, 162, 78), tab=(214, 162, 78), taboff=(150, 104, 48), shown=(240, 224, 184),
        showntext=(62, 36, 14), mine=(232, 206, 140), focus=(255, 240, 205)),
    "tech": dict(
        sheet=(16, 22, 28), edge=(60, 110, 120), text=(225, 240, 245), title=(90, 230, 230), muted=(120, 170, 180),
        disabled=(84, 108, 118), good=(120, 230, 150), bad=(255, 120, 100), accent=(255, 160, 90), line=(60, 110, 120),
        card=(30, 42, 52), cardoff=(22, 30, 38), track=(6, 10, 14), fill=(90, 230, 230), full=(255, 190, 70),
        next=(90, 150, 255), silver=(226, 232, 244), copper=(224, 128, 66), slot=(28, 38, 46), slotdark=(52, 76, 88),
        slotlight=(52, 76, 88), btn=(20, 66, 74), btnedge=(90, 230, 230), btntext=(225, 240, 245), btnoff=(30, 42, 52),
        field=(8, 12, 16), fieldedge=(90, 230, 230), tab=(16, 22, 28), taboff=(30, 40, 48), shown=(30, 80, 88),
        showntext=(225, 240, 245), mine=(216, 200, 152), focus=(255, 255, 255)),
}

GOLD = (214, 170, 70)


def box(size, fill, edge=None):
    im = Image.new("RGBA", size, fill + (255,))
    if edge:
        ImageDraw.Draw(im).rectangle([0, 0, size[0] - 1, size[1] - 1], outline=edge + (255,))
    return im


def bevel(size, face, dark, light):
    """A slot as the game draws it: dark above and left, light below and right."""
    im = box(size, face)
    d = ImageDraw.Draw(im)
    w, h = size
    d.line([0, 0, w - 2, 0], fill=dark)
    d.line([0, 0, 0, h - 2], fill=dark)
    d.line([1, h - 1, w - 1, h - 1], fill=light)
    d.line([w - 1, 1, w - 1, h - 1], fill=light)
    return im


def window(style, c):
    """The frame of the whole window: 32 wide, stretched with a border of 10."""
    im = box((32, 32), c["sheet"])
    d = ImageDraw.Draw(im)
    if style == "minecraft":
        d.rectangle([0, 0, 31, 31], outline=(0, 0, 0))
        d.line([1, 1, 29, 1], fill=(255, 255, 255), width=1)
        d.line([1, 1, 1, 29], fill=(255, 255, 255))
        d.line([2, 30, 30, 30], fill=(85, 85, 85))
        d.line([30, 2, 30, 30], fill=(85, 85, 85))
    elif style == "archive":
        d.rectangle([0, 0, 31, 31], outline=(62, 34, 20))
        for i in range(1, 5):
            d.rectangle([i, i, 31 - i, 31 - i], outline=(92, 52, 30))
        d.rectangle([5, 5, 26, 26], outline=c["edge"])
        for x, y in [(1, 1), (27, 1), (1, 27), (27, 27)]:
            d.rectangle([x, y, x + 3, y + 3], fill=GOLD, outline=(120, 90, 30))
    elif style == "brass":
        d.rectangle([0, 0, 31, 31], outline=(112, 70, 28))
        for i in range(1, 5):
            d.rectangle([i, i, 31 - i, 31 - i], outline=(214, 162, 78))
        d.line([1, 1, 30, 1], fill=(252, 218, 140))
        d.line([1, 1, 1, 30], fill=(252, 218, 140))
        d.rectangle([5, 5, 26, 26], outline=(112, 70, 28))
        for x, y in [(2, 2), (27, 2), (2, 27), (27, 27)]:
            d.rectangle([x, y, x + 2, y + 2], fill=(120, 74, 30))
    else:
        d.rectangle([0, 0, 31, 31], outline=c["edge"])
        cyan = (90, 230, 230)
        for x, y, dx, dy in [(0, 0, 1, 1), (31, 0, -1, 1), (0, 31, 1, -1), (31, 31, -1, -1)]:
            d.line([x, y, x + dx * 9, y], fill=cyan)
            d.line([x, y + dy, x + dx * 9, y + dy], fill=cyan)
            d.line([x, y, x, y + dy * 9], fill=cyan)
            d.line([x + dx, y, x + dx, y + dy * 9], fill=cyan)
    return im


def sprites(style, c):
    """Every sprite a style draws, by its path under textures/gui/sprites, with its border."""
    # the sell slot is a slot like the others, told apart by the faded coin drawn over it
    sell = bevel((18, 18), c["slot"], c["slotdark"], c["slotlight"])
    button = box((16, 16), c["btn"], c["btnedge"])
    if style == "minecraft":
        d = ImageDraw.Draw(button)
        d.line([1, 1, 13, 1], fill=(160, 160, 160))
        d.line([1, 1, 1, 13], fill=(160, 160, 160))
        d.line([2, 14, 14, 14], fill=(72, 72, 72))
    off = box((16, 16), c["btnoff"], c["edge"])
    card = box((32, 32), c["card"], c["line"])
    tab = box((16, 16), c["taboff"], c["edge"])
    selected = box((16, 16), c["tab"], c["edge"])
    if style == "tech":
        ImageDraw.Draw(selected).line([0, 0, 15, 0], fill=c["title"])
    sheet = box((16, 16), c["sheet"], c["edge"])
    return {
        "codex/panel": (window(style, c), 10),
        "codex/paper": (sheet, 2),
        "codex/slot": (bevel((18, 18), c["slot"], c["slotdark"], c["slotlight"]), None),
        "codex/cell": (box((18, 18), c["card"], c["line"]), None),
        "codex/sell_slot": (sell, None),
        "codex/search": (box((16, 16), c["field"], c["fieldedge"]), 2),
        "codex/button": (button, 4),
        "codex/button_off": (off, 4),
        "codex/tab": (tab, 4),
        "codex/tab_selected": (selected, 4),
        "codex/scroll_track": (box((4, 8), c["cardoff"]), None),
        "codex/scroll_thumb": (box((4, 8), c["muted"]), None),
        "compass/board": (sheet.copy(), 2),
        "compass/drawer": (box((8, 8), c["card"], c["line"]), 1),
        "compass/drawer_open": (box((8, 8), c["card"], c["title"]), 1),
        "compass/plank": (box((8, 8), c["cardoff"], c["line"]), 2),
        "compass/plank_owned": (box((8, 8), c["card"], c["line"]), 2),
        "compass/search": (box((8, 8), c["field"], c["fieldedge"]), 1),
        "skills/window": (window(style, c), 10),
        "skills/button": (button.copy(), 4),
        "skills/button_off": (off.copy(), 4),
        "skills/card": (card, 10),
        "skills/middle": (box((16, 16), c["card"], c["line"]), 2),
        "skills/node_locked": (box((18, 18), c["cardoff"], c["line"]), 2),
        "skills/node_open": (box((16, 16), c["card"], c["line"]), 4),
        "skills/node_owned": (box((16, 16), c["mine"], c["title"]), 4),
        "skills/rank": (box((16, 16), c["card"], c["line"]), 4),
        "skills/rank_closed": (box((18, 18), c["cardoff"], c["line"]), 2),
        "skills/rank_shown": (box((16, 16), c["shown"], c["title"]), 4),
    }


def theme(style, c):
    """The style's codex_theme.json. Skill words lie on light nodes only through their own keys."""
    hexed = lambda v: "#%02X%02X%02X" % v
    return {
        "title": hexed(c["title"]), "text": hexed(c["text"]), "muted": hexed(c["muted"]),
        "disabled": hexed(c["disabled"]), "balance": hexed(c["text"]), "good": hexed(c["good"]),
        "bad": hexed(c["bad"]), "line": hexed(c["line"]), "selection": hexed(c["cardoff"]),
        "highlight": "#80FFFFFF", "focus": hexed(c["focus"]), "tabText": hexed(c["btntext"]),
        "selectedTabText": hexed(c["showntext"]), "tooDear": "#A0%02X%02X%02X" % c["sheet"],
        "ink": hexed(c["text"]), "inkMuted": hexed(c["muted"]), "wax": hexed(c["accent"]),
        "paperRow": hexed(c["card"]), "fade": "#A0%02X%02X%02X" % c["sheet"],
        "faint": "#99%02X%02X%02X" % c["muted"], "fadedScene": "#66FFFFFF", "inkTicks": 24,
        "stampTicks": 14, "coinTicks": 24, "coinsOfAKind": 5, "card": hexed(c["card"]),
        "cardOff": hexed(c["cardoff"]), "cardLine": hexed(c["line"]), "track": hexed(c["track"]),
        "barFill": hexed(c["fill"]), "barFull": hexed(c["full"]), "barNext": hexed(c["next"]),
        "barSilver": hexed(c["silver"]), "barCopper": hexed(c["copper"]),
        # how far the open tab reaches down to cover the window's frame
        "tabJoin": 5 if style in ("archive", "brass") else 2,
    }


def write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as out:
        out.write(text)


def main():
    for style, c in STYLES.items():
        assets = OWN if style == "minecraft" else "%s/%s/assets/equivalent_access" % (PACKS, style)
        for name, (image, border) in sprites(style, c).items():
            path = "%s/textures/gui/sprites/%s.png" % (assets, name)
            os.makedirs(os.path.dirname(path), exist_ok=True)
            image.save(path)
            if border:
                scaling = {"type": "nine_slice", "width": image.width, "height": image.height, "border": border}
                write(path + ".mcmeta", json.dumps({"gui": {"scaling": scaling}}) + "\n")
        write(assets + "/codex_theme.json", json.dumps(theme(style, c), indent=2) + "\n")
        if style != "minecraft":
            meta = {"pack": {"pack_format": 34, "description": "Equivalent Access: another look"}}
            write("%s/%s/pack.mcmeta" % (PACKS, style), json.dumps(meta, indent=2) + "\n")


if __name__ == "__main__":
    main()
