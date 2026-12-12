#!/usr/bin/env python3
"""Generate Wandering Traveler title artwork using only the Python standard library."""
import os, struct, zlib, random

OUT = os.environ.get('OUTPUT_DIR', 'build/generated/wanderingtraveler')
W, H = 512, 128
FONT = {
'A':['01110','10001','10001','11111','10001','10001','10001'], 'B':['11110','10001','10001','11110','10001','10001','11110'],
'C':['01111','10000','10000','10000','10000','10000','01111'], 'D':['11110','10001','10001','10001','10001','10001','11110'],
'E':['11111','10000','10000','11110','10000','10000','11111'], 'F':['11111','10000','10000','11110','10000','10000','10000'],
'G':['01111','10000','10000','10111','10001','10001','01111'], 'H':['10001','10001','10001','11111','10001','10001','10001'],
'I':['11111','00100','00100','00100','00100','00100','11111'], 'J':['00111','00010','00010','00010','10010','10010','01100'],
'K':['10001','10010','10100','11000','10100','10010','10001'], 'L':['10000','10000','10000','10000','10000','10000','11111'],
'M':['10001','11011','10101','10101','10001','10001','10001'], 'N':['10001','11001','10101','10011','10001','10001','10001'],
'O':['01110','10001','10001','10001','10001','10001','01110'], 'P':['11110','10001','10001','11110','10000','10000','10000'],
'Q':['01110','10001','10001','10001','10101','10010','01101'], 'R':['11110','10001','10001','11110','10100','10010','10001'],
'S':['01111','10000','10000','01110','00001','00001','11110'], 'T':['11111','00100','00100','00100','00100','00100','00100'],
'U':['10001','10001','10001','10001','10001','10001','01110'], 'V':['10001','10001','10001','10001','10001','01010','00100'],
'W':['10001','10001','10001','10101','10101','10101','01010'], 'X':['10001','10001','01010','00100','01010','10001','10001'],
'Y':['10001','10001','01010','00100','00100','00100','00100'], 'Z':['11111','00001','00010','00100','01000','10000','11111'],
' ':['00000']*7,
}
TITLES = {
'jumble':('JUMBLE','#3399FF','#15345F','#B7E8FF'),
'blossomlands':('BLOSSOMLANDS','#FF80C8','#7A245A','#FFE7F5'),
'wonderland':('WONDERLAND','#55DD66','#174D28','#D8FFD6'),
'limbo':('LIMBO','#FFFFFF','#777777','#D9D9D9'),
'lust':('LUST','#FFE0E0','#9E2948','#FF9DAF'),
'gluttony':('GLUTTONY','#FFB8B8','#8A3D18','#FFD17D'),
'greed':('GREED','#FF8A8A','#8A6512','#FFE36A'),
'wrath':('WRATH','#F05A5A','#711414','#FFAA4D'),
'heresy':('HERESY','#D93636','#4B1010','#FF7777'),
'violence':('VIOLENCE','#B82020','#3E0808','#FF6666'),
'fraud':('FRAUD','#861313','#260707','#E6A34A'),
'treachery':('TREACHERY','#3B0000','#080808','#9BB8FF'),
'blossom_meadow':('BLOSSOM MEADOW','#FF80C8','#7A245A','#FFE7F5'),
'rosewood_grove':('ROSEWOOD GROVE','#D85A9D','#52203F','#FFC2E0'),
'petal_fields':('PETAL FIELDS','#FFB0D9','#9B4774','#FFF0F8'),
'chaos_fields':('CHAOS FIELDS','#3399FF','#102D66','#B8F4FF'),
'glitch_marsh':('GLITCH MARSH','#4C78FF','#17204E','#9BF5F0'),
'static_wastes':('STATIC WASTES','#72BFFF','#233B62','#F2F6FF'),
}

def rgb(h):
    return tuple(int(h[i:i+2], 16) for i in (1, 3, 5))

def write_png(path, pixels):
    raw = b''.join(b'\x00' + b''.join(bytes(px) for px in row) for row in pixels)
    def chunk(kind, data):
        return struct.pack('>I', len(data)) + kind + data + struct.pack('>I', zlib.crc32(kind + data) & 0xffffffff)
    data = (b'\x89PNG\r\n\x1a\n' +
            chunk(b'IHDR', struct.pack('>2I5B', W, H, 8, 6, 0, 0, 0)) +
            chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as f:
        f.write(data)

def make(title, main, edge, shine, seed):
    pixels = [[(0, 0, 0, 0) for _ in range(W)] for _ in range(H)]
    def rect(x, y, w, h, color):
        for yy in range(max(0, y), min(H, y + h)):
            for xx in range(max(0, x), min(W, x + w)):
                pixels[yy][xx] = color
    glyphs = [FONT[c] for c in title]
    scale = max(4, min(10, 450 // (6 * len(title))))
    cell_w, glyph_h = 6 * scale, 7 * scale
    x0, y0 = (W - (len(glyphs) * cell_w - scale)) // 2, (H - glyph_h) // 2 - 4
    mainc, edgec, shinec = rgb(main), rgb(edge), rgb(shine)
    mask = set()
    for i, glyph in enumerate(glyphs):
        for gy, row in enumerate(glyph):
            for gx, value in enumerate(row):
                if value == '1':
                    for py in range(scale):
                        for px in range(scale):
                            mask.add((x0 + i * cell_w + gx * scale + px, y0 + gy * scale + py))
    for x, y in mask:
        rect(x + 3, y + 5, 1, 1, (*edgec, 255))
    for x, y in mask:
        for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1)):
            if (x + dx, y + dy) not in mask:
                rect(x + dx, y + dy, 1, 1, (*edgec, 255))
    for x, y in mask:
        rect(x, y, 1, 1, (*mainc, 255))
        if (x + y) % (scale * 3) < scale:
            rect(x, y, 1, 1, (*shinec, 255))
    rng = random.Random(seed)
    for side in (0, 1):
        for _ in range(30):
            xx = rng.randrange(18, 95) if side == 0 else rng.randrange(W - 95, W - 18)
            yy, size = rng.randrange(18, H - 18), rng.choice((2, 3, 4))
            rect(xx, yy, size, size, (*shinec, 210))
    rect(75, H - 17, W - 150, 2, (*shinec, 190))
    return pixels

for key, (label, main, edge, shine) in TITLES.items():
    path = os.path.join(OUT, 'assets', 'wanderingtraveler', 'textures', 'title', 'slopdims', key + '.png')
    write_png(path, make(label, main, edge, shine, key))
print(f'Generated {len(TITLES)} Wandering Traveler title textures in {OUT}')
