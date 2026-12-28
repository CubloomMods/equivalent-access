"""Draws the mod's item and Codex Table textures for every look (original pixel art).

Run: python make_textures.py. The default look goes in the mod's assets, the rest in its resource packs.
"""
import os
import random
import struct
import zlib

RESOURCES = os.path.join(os.path.dirname(__file__), "..", "src/main/resources")


class Image:
    """A 16x16 picture of RGBA pixels."""

    def __init__(self, pixels=None):
        """Starts clear, or from rows of pixels."""
        self.pixels = pixels or [[(0, 0, 0, 0)] * 16 for _ in range(16)]

    def put(self, x, y, colour):
        """Sets one pixel."""
        self.pixels[y][x] = colour

    def save(self, path):
        """Writes the picture as an RGBA PNG."""
        raw = b"".join(b"\x00" + bytes(c for pixel in row for c in pixel) for row in self.pixels)

        def chunk(kind, data):
            """One PNG chunk with its length and checksum."""
            return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "wb") as file:
            header = struct.pack(">IIBBBBB", 16, 16, 8, 6, 0, 0, 0)
            file.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


def H(colour):
    """An opaque pixel from #rrggbb."""
    return tuple(int(colour[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def draw(rows, palette):
    """A picture from rows of letters; a letter outside the palette stays clear."""
    image = Image()
    for y, row in enumerate(rows):
        for x, letter in enumerate(row):
            if letter in palette:
                image.put(x, y, palette[letter])
    return image


def mix(first, second):
    """The pixel half way between two."""
    return tuple((a + b) // 2 for a, b in zip(first, second))


def brightness(pixel):
    """How light a pixel looks."""
    return .3 * pixel[0] + .59 * pixel[1] + .11 * pixel[2]


def tint(image, colour):
    """The picture in another colour, keeping its grain."""
    mean = sum(brightness(p) for row in image.pixels for p in row) / 256
    base = H(colour)
    return Image([[tuple(min(255, int(c * brightness(p) / mean)) for c in base[:3]) + (p[3],) for p in row]
                  for row in image.pixels])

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
sigil = [
 "................", ".....oooooo.....", "...oovVVVVvoo...", "..ovVvvVVvvVvo..", ".ovVvooVVoovVvo.", ".ovVoVVVVVVoVvo.",
 ".ovVoVVccVVoVvo.", ".ovVoVVccVVoVvo.".replace('cc','CC'), ".ovVoVVVVVVoVvo.", ".ovVvooVVoovVvo.", "..ovVvvVVvvVvo..", "...oovVVVVvoo...",
 ".....oooooo.....", "................", "................", "................"]

TIER = {'bronze': ('#B87333', '#8A5522', '#E8D0A8'), 'silver': ('#C8D0D8', '#8892A0', '#E8ECF0'),
        'gold': ('#E8C060', '#B88830', '#F4E4A8'), 'platinum': ('#8AD8D0', '#4A9890', '#D8F4F0'), 'diamond': ('#5CC8E8', '#2A88B0', '#D0F0FF')}

# per look: outline, trim, shade and paper of the written items, then the accent they share
# with the vouchers; then wood, book leather and metal of the table and tablet
LOOKS = {
    "": (("#262626", "#6a6a6a", "#a8a8a8", "#e0e0e0", "#4f9e3c"), ("#a9844f", "#7a4a2a", "#d8d8d8")),
    "archive": (("#2e1c0c", "#6b4426", "#c8b088", "#ead9b0", "#8c2f1e"), ("#6b4426", "#8c2f1e", "#c9ced3")),
    "brass": (("#2a1a0e", "#8a5c22", "#dba44c", "#ffe3a0", "#4fbfa0"), ("#7a4a26", "#2f6f62", "#d9a441")),
    "tech": (("#070a0e", "#2f4a56", "#4d8a96", "#b8eef2", "#2ff0f0"), ("#34404c", "#0f8f96", "#8fb4c4")),
}

# the tablet shows its recipe: the table's wood and book, a gold frame and an ender pearl
TABLET = [
    "................", "......pppp......", "..ooopeEEepooo..", ".oGgggpeepgggGo.",
    ".oGwwwwppwwwwGo.", ".ogwwwwwwwwwwgo.", ".ogllllllllllgo.", ".oglPPPllPPPlgo.",
    ".oglPmPllPPPlgo.", ".oglPPPllPPPlgo.", ".ogllllllllllgo.", ".ogwwwwwwwwwwgo.",
    ".oGwwwwwwwwwwGo.", ".oGGggggggggGGo.", "..oooooooooooo..", "................"]

def grain(colour, noise, seed, planks=False):
    """A 16x16 tile of one colour with a little speckle, and plank seams for wood."""
    rng = random.Random(seed)
    im = Image()
    base = H(colour)
    for y in range(16):
        row = rng.randint(-noise, noise)
        for x in range(16):
            n = rng.randint(-noise, noise) // 2 + (row if planks else 0)
            if planks and y % 4 == 3:
                n -= 14
            im.put(x, y, tuple(max(0, min(255, c + n)) for c in base[:3]) + (255,))
    return im

def table():
    """The table's textures in the dark wood they are drawn in."""
    parts = {"wood": grain("#4A3018", 10, 1, True), "shelf": grain("#6B4A28", 10, 2, True),
             "leather": grain("#7A2E24", 7, 3), "cover": grain("#382808", 5, 4), "iron": grain("#C4C4C8", 14, 5),
             "gold": grain("#E8C060", 14, 6), "pages": grain("#E8DCB0", 4, 7)}
    for y in (6, 8, 10):
        for x in (5, 6, 9, 10):
            parts["pages"].put(x, y, H("#6A5030"))
    top = Image([list(row) for row in parts["wood"].pixels])
    for y in range(2, 14):
        top.pixels[y][2:14] = parts["leather"].pixels[y][2:14]
    parts["top"] = top
    return parts


def look(name, written, materials):
    """Writes one look's items and table textures."""
    base = os.path.join(RESOURCES, "resourcepacks/" + name if name else "",
                        "assets/equivalent_access/textures")
    outline, trim, shade, paper, accent = (H(c) for c in written)
    wood, leather, metal = materials
    inks = {"o": outline, "p": paper, "q": shade, "g": trim, "G": trim, "c": accent,
            "C": mix(accent, outline), "V": mix(trim, shade), "v": trim}
    items = {"holding_deed": draw(contract, inks), "knowledge_scroll": draw(scroll, inks),
             "summon_sigil": draw(sigil, inks)}
    # a voucher keeps its metal; only the mark in its middle follows the look
    for tier, (edge, dark, face) in TIER.items():
        colours = {"o": H(dark), "p": H(face), "q": H(edge), "g": H("#E8C060"), "G": H(edge),
                   "c": accent, "C": mix(accent, outline)}
        items["coin_voucher_" + tier] = draw(voucher, colours)
    items["codex_tablet"] = draw(TABLET, {
        "o": H("#2a1a0c"), "G": H("#ffe27a"), "g": H("#d9a12c"), "w": H(wood), "l": H(leather),
        "P": H("#f0e4c4"), "m": H(metal), "p": H("#0b4d44"), "e": H("#2fc7a6"), "E": H("#a8f5e2")})
    for item, image in items.items():
        image.save(os.path.join(base, "item", item + ".png"))
    finish = {"wood": wood, "shelf": wood, "top": wood, "leather": leather, "cover": leather, "iron": metal}
    for part, image in table().items():
        # Archive is the dark wood as drawn
        if name != "archive" and part in finish:
            image = tint(image, finish[part])
        image.save(os.path.join(base, "block", "codex_table_" + part + ".png"))


def main():
    """Writes every look."""
    for name, (written, materials) in LOOKS.items():
        look(name, written, materials)
    print("textures written")


if __name__ == "__main__":
    main()
