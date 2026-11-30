"""Текстуры предметов/блоков/эффектов/частиц, модели, blockstates, рецепты, лут, теги."""
import json, math, os, random
from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src/main/resources")
A = os.path.join(RES, "assets/soulcontinent")
D = os.path.join(RES, "data/soulcontinent")
MOD = "soulcontinent"

def wjson(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)

def save(img, rel):
    p = os.path.join(A, "textures", rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    img.save(p)

def clamp(v): return max(0, min(255, int(v)))
def shade(c, f): return tuple(clamp(x * f) for x in c[:3]) + ((c[3],) if len(c) > 3 else (255,))
def rgba(h, a=255): return ((h >> 16) & 255, (h >> 8) & 255, h & 255, a)

# ---------------------------------------------------------------- пиксель-арт 16x16 по маскам
def from_ascii(rows, palette):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in palette:
                img.putpixel((x, y), palette[ch])
    return img

def outline(img, col=(20, 16, 28, 255)):
    out = img.copy()
    px = img.load()
    for y in range(16):
        for x in range(16):
            if px[x, y][3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    xx, yy = x + dx, y + dy
                    if 0 <= xx < 16 and 0 <= yy < 16 and px[xx, yy][3] > 0:
                        out.putpixel((x, y), col)
                        break
    return out

# Кости души: разные силуэты
BONE = {
 "head": ["................", "................", ".....######.....", "....########....", "...##########...", "...##O####O##...",
          "...##O####O##...", "...##########...", "....########....", ".....#.##.#.....", ".....######.....", "......#..#......",
          "................", "................", "................", "................"],
 "torso": ["................", ".......##.......", "....#.####.#....", "...##########...", "..#.##.##.##.#..", "..############..",
           "...#.##.##.#....", "...##########...", "....#.####.#....", "....########....", ".....#.##.#.....", "......####......",
           ".......##.......", "................", "................", "................"],
 "left_arm": ["................", "............##..", "...........####.", "..........####..", ".........###....", "........###.....",
              ".......###......", "......###.......", ".....###........", "....###.........", "...###..........", "..####..........",
              ".####...........", "..##............", "................", "................"],
 "right_arm": ["................", "..##............", ".####...........", "..####..........", "....###.........", ".....###........",
               "......###.......", ".......###......", "........###.....", ".........###....", "..........###...", "..........####..",
               "...........####.", "............##..", "................", "................"],
 "left_leg": ["................", "......###.......", ".....#####......", "......###.......", "......###.......", "......###.......",
              "......###.......", "......###.......", "......###.......", "......###.......", "......####......", ".....######.....",
              "....########....", "................", "................", "................"],
 "right_leg": ["................", ".......###......", "......#####.....", ".......###......", ".......###......", ".......###......",
               ".......###......", ".......###......", ".......###......", ".......###......", "......####......", ".....######.....",
               "....########....", "................", "................", "................"],
 "external": ["................", "#..............#", "##............##", "###....##....###", ".###..####..###.", "..############..",
              "...##########...", "....########....", "...##########...", "..###..##..###..", ".###...##...###.", "###....##....###",
              "##............##", "#..............#", "................", "................"],
}
for k, rows in BONE.items():
    rnd = random.Random(k)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch == "#":
                t = y / 15
                base = (250, 236, 190) if (x + y) % 5 else (255, 215, 120)
                img.putpixel((x, y), shade(base + (255,), 1.05 - t * 0.3 + rnd.uniform(-0.05, 0.05)))
            elif ch == "O":
                img.putpixel((x, y), (255, 120, 40, 255))
    img = outline(img, (90, 60, 20, 255))
    save(img, f"item/soul_bone_{k}.png")

def radial(size, inner, outer, power=1.6):
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    c = (size - 1) / 2
    for y in range(size):
        for x in range(size):
            r = math.hypot(x - c, y - c) / (size / 2)
            if r <= 1:
                t = r ** power
                col = tuple(clamp(inner[i] * (1 - t) + outer[i] * t) for i in range(4))
                img.putpixel((x, y), col)
    return img

# Сфера измерения души
orb = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
d = ImageDraw.Draw(orb)
d.ellipse([2, 1, 13, 12], fill=(150, 110, 255, 255))
orb.alpha_composite(radial(12, (255, 255, 255, 255), (120, 60, 220, 0), 1.2), (2, 1))
d = ImageDraw.Draw(orb)
d.point([(5, 4), (6, 3)], fill=(255, 255, 255, 255))
d.rectangle([4, 12, 11, 13], fill=(180, 140, 60, 255))
d.rectangle([3, 14, 12, 14], fill=(130, 90, 40, 255))
save(outline(orb), "item/soul_orb.png")

def simple_item(name, rows, pal):
    save(outline(from_ascii(rows, pal)), f"item/{name}.png")

simple_item("beast_hide", ["................", "...##......##...", "..####....####..", "..############..", "...##########...", "...###aa#a###...",
    "...##a#####a#...", "...##########...", "...###a##a###...", "...##########...", "..####....####..", "..##........##..", "................", "................", "................", "................"],
    {"#": (150, 110, 80, 255), "a": (110, 76, 52, 255)})
simple_item("beast_blood", ["................", ".......##.......", "......####......", "......#..#......", ".....#rrrr#.....", "....#rrrrrr#....",
    "....#rRrrrr#....", "....#rrrrrr#....", "....#rrrrrr#....", ".....#rrrr#.....", "......####......", "................", "................", "................", "................", "................"],
    {"#": (220, 220, 240, 255), "r": (180, 20, 40, 255), "R": (255, 120, 140, 255)})
simple_item("beast_meat", ["................", "................", "....######......", "...########.....", "..##########....", "..###ww#####....",
    "..##########w...", "...#########ww..", "....########ww..", ".....#######w...", "......####......", "................", "................", "................", "................", "................"],
    {"#": (200, 60, 70, 255), "w": (245, 230, 220, 255)})
simple_item("cooked_beast_meat", ["................", "................", "....######......", "...########.....", "..##########....", "..###ww#####....",
    "..##########w...", "...#########ww..", "....########ww..", ".....#######w...", "......####......", "................", "................", "................", "................", "................"],
    {"#": (140, 80, 40, 255), "w": (240, 220, 180, 255)})
simple_item("soul_crystal", ["................", ".......#........", "......###.......", "......#w#.......", ".....##w##......", ".....#####......",
    "....###w###.....", "....#######.....", "....#######.....", ".....#####......", "......###.......", ".......#........", "................", "................", "................", "................"],
    {"#": (120, 190, 255, 255), "w": (230, 250, 255, 255)})

# Проекции орудийных душ
simple_item("soul_hammer", ["................", "......######....", ".....########...", ".....##YY####...", ".....########...", "......######....",
    ".........##.....", "........##......", ".......##.......", "......##........", ".....##.........", "....##..........", "...##...........", "..##............", "................", "................"],
    {"#": (255, 170, 60, 255), "Y": (255, 240, 170, 255)})
simple_item("soul_blade", ["................", ".............##.", "............###.", "...........###..", "..........###...", ".........###....",
    "........###.....", ".......###......", "...#..###.......", "....####........", ".....##.........", "....#..#........", "...#............", "..#.............", "................", "................"],
    {"#": (176, 102, 255, 255)})
simple_item("soul_mirror", ["................", ".....######.....", "....#WWWWWW#....", "...#WWYWWWWW#...", "...#WWWWWWWW#...", "...#WWWWWWYW#...",
    "...#WWWWWWWW#...", "....#WWWWWW#....", ".....######.....", ".......##.......", "......####......", ".......##.......", "................", "................", "................", "................"],
    {"#": (230, 200, 90, 255), "W": (255, 250, 210, 255), "Y": (255, 255, 255, 255)})
simple_item("soul_lily", ["................", "......#..#......", ".....##..##.....", "..#..##WW##..#..", "..###.#WW#.###..", "...####WW####...",
    "....###WW###....", ".....######.....", "......####......", ".......g........", ".......g........", "......gg........", "......g.........", "................", "................", "................"],
    {"#": (184, 240, 255, 255), "W": (255, 255, 255, 255), "g": (90, 180, 160, 255)})
simple_item("soul_vine", ["................", "..........g.....", ".........ggg....", "........gg.g....", ".......gg.......", "......gg..L.....",
    ".....gg..LL.....", "....gg..........", "...gg.L.........", "...g..LL........", "..gg............", "..g.............", ".gg.............", "................", "................", "................"],
    {"g": (90, 220, 120, 255), "L": (160, 255, 170, 255)})
simple_item("soul_hoe", ["................", ".......#####....", "......######....", "..........##....", ".........##.....", "........##......",
    ".......##.......", "......##........", ".....##.........", "....##..........", "...##...........", "..##............", "................", "................", "................", "................"],
    {"#": (160, 129, 92, 255)})

# Травы (блок = cross-модель + предмет)
def flower(name, petal, center, stem=(60, 140, 70, 255), shape="orchid"):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.line([(8, 15), (8, 8)], fill=stem)
    d.line([(8, 12), (5, 10)], fill=stem)
    d.line([(8, 13), (11, 11)], fill=stem)
    if shape == "orchid":
        for a in range(5):
            ang = a / 5 * math.tau - math.pi / 2
            d.ellipse([8 + math.cos(ang) * 3 - 2, 5 + math.sin(ang) * 3 - 2, 8 + math.cos(ang) * 3 + 1, 5 + math.sin(ang) * 3 + 1], fill=petal)
        d.point([(8, 5), (7, 5)], fill=center)
    elif shape == "ginseng":
        d.ellipse([5, 3, 11, 8], fill=(60, 140, 70, 255))
        for p in [(6, 4), (9, 3), (10, 6), (7, 6), (8, 5)]:
            d.point([p], fill=petal)
        d.point([(8, 4)], fill=center)
    elif shape == "lotus":
        d.polygon([(8, 2), (10, 7), (8, 9), (6, 7)], fill=petal)
        d.polygon([(4, 5), (8, 9), (5, 9)], fill=shade(petal, 0.85))
        d.polygon([(12, 5), (8, 9), (11, 9)], fill=shade(petal, 0.85))
        d.point([(8, 6)], fill=center)
    elif shape == "lily":
        d.polygon([(8, 2), (9, 6), (7, 6)], fill=petal)
        d.polygon([(4, 3), (8, 7), (6, 7)], fill=petal)
        d.polygon([(12, 3), (8, 7), (10, 7)], fill=petal)
        d.point([(8, 6), (8, 5)], fill=center)
    save(img, f"block/{name}.png")
    save(outline(img, (20, 30, 20, 160)), f"item/{name}.png")

flower("moon_orchid", (190, 215, 255, 255), (255, 255, 255, 255))
flower("blood_ginseng", (220, 30, 50, 255), (255, 160, 160, 255), shape="ginseng")
flower("ice_lotus", (200, 245, 255, 255), (120, 220, 255, 255), stem=(80, 170, 190, 255), shape="lotus")
flower("flame_lily", (255, 120, 30, 255), (255, 230, 80, 255), stem=(120, 90, 40, 255), shape="lily")

# Блоки: камень души, светящийся камень, алтарь
def stone_tex(base, accent, glow=False, seed=1):
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            f = 1 + rnd.uniform(-0.08, 0.08)
            if x in (0, 15) or y in (0, 15): f *= 0.8
            if y == 7 or (x == 7 and y < 7) or (x == 3 and y > 7) or (x == 11 and y > 7): f *= 0.75
            img.putpixel((x, y), shade(base + (255,), f))
    d = ImageDraw.Draw(img)
    if glow:
        for p in [(3, 3), (4, 3), (3, 4), (11, 11), (12, 11), (12, 12), (10, 4), (5, 11)]:
            d.point([p], fill=accent + (255,))
        d.line([(4, 4), (7, 2)], fill=accent + (255,))
        d.line([(11, 12), (8, 14)], fill=accent + (255,))
    return img
save(stone_tex((58, 52, 78), (160, 120, 255), False, 3), "block/soul_stone.png")
save(stone_tex((52, 50, 72), (130, 220, 255), True, 4), "block/soul_stone_glowing.png")
# Алтарь
side = Image.new("RGBA", (16, 16))
rnd = random.Random(9)
for y in range(16):
    for x in range(16):
        c = (60, 50, 90) if y >= 12 or y < 3 else (80, 66, 120)
        side.putpixel((x, y), shade(c + (255,), 1 + rnd.uniform(-0.07, 0.07)))
d = ImageDraw.Draw(side)
for i, col in enumerate([(242, 242, 242), (255, 204, 46), (155, 59, 255), (26, 16, 32), (255, 36, 36)]):
    d.rectangle([1 + i * 3, 6, 2 + i * 3, 8], fill=col + (255,))
d.line([(0, 3), (15, 3)], fill=(200, 170, 90, 255))
d.line([(0, 11), (15, 11)], fill=(200, 170, 90, 255))
save(side, "block/awakening_altar_side.png")
top = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        top.putpixel((x, y), shade((70, 60, 105, 255), 1 + rnd.uniform(-0.06, 0.06)))
d = ImageDraw.Draw(top)
d.ellipse([2, 2, 13, 13], outline=(200, 170, 90, 255))
d.ellipse([4, 4, 11, 11], outline=(170, 130, 255, 255))
d.ellipse([6, 6, 9, 9], fill=(230, 210, 255, 255))
save(top, "block/awakening_altar_top.png")
save(stone_tex((50, 44, 70), (0, 0, 0), False, 12), "block/awakening_altar_bottom.png")

# ---------------------------------------------------------------- эффекты
# Кольцо: полоса с рунами (u — по окружности, v — поперёк). Белое — красится цветом.
ring = Image.new("RGBA", (64, 16), (0, 0, 0, 0))
for y in range(16):
    t = abs(y - 7.5) / 7.5
    for x in range(64):
        a = 1 - t ** 2.2
        edge = 1.0 if t > 0.7 else 0.82
        v = 255 * edge
        ring.putpixel((x, y), (clamp(v), clamp(v), clamp(v), clamp(255 * a)))
d = ImageDraw.Draw(ring)
rr = random.Random(2)
for i in range(8):
    x0 = i * 8 + 2
    for _ in range(5):
        x, y = x0 + rr.randrange(5), 5 + rr.randrange(6)
        d.point([(x, y)], fill=(130, 130, 130, 255))
save(ring, "effect/ring.png")
glow = Image.new("RGBA", (64, 16), (0, 0, 0, 0))
for y in range(16):
    t = abs(y - 7.5) / 7.5
    for x in range(64):
        a = max(0, 1 - t) ** 2
        flick = 0.85 + 0.15 * math.sin(x / 64 * math.tau * 4)
        glow.putpixel((x, y), (clamp(255 * a * flick),) * 3 + (255,))
save(glow, "effect/ring_glow.png")
save(radial(32, (255, 255, 255, 255), (0, 0, 0, 0), 0.8), "effect/orb.png")
# Круг домена: концентрические кольца, руны, лучи (аддитивный — чёрный фон прозрачен)
S = 128
circ = Image.new("RGBA", (S, S), (0, 0, 0, 255))
d = ImageDraw.Draw(circ)
c = S / 2
for r, w in [(62, 2), (56, 1), (40, 2), (24, 1)]:
    d.ellipse([c - r, c - r, c + r, c + r], outline=(255, 255, 255, 255), width=w)
for i in range(12):
    a = i / 12 * math.tau
    d.line([(c + math.cos(a) * 24, c + math.sin(a) * 24), (c + math.cos(a) * 40, c + math.sin(a) * 40)], fill=(180, 180, 180, 255), width=1)
rr = random.Random(5)
for i in range(24):
    a = i / 24 * math.tau
    x, y = c + math.cos(a) * 48, c + math.sin(a) * 48
    for _ in range(4):
        d.point([(x + rr.randint(-2, 2), y + rr.randint(-2, 2))], fill=(230, 230, 230, 255))
for k in range(6):
    a = k / 6 * math.tau
    pts = [(c + math.cos(a + j * math.tau / 3) * 38, c + math.sin(a + j * math.tau / 3) * 38) for j in range(3)]
d.polygon([(c + math.cos(j * math.tau / 6) * 38, c + math.sin(j * math.tau / 6) * 38) for j in range(6)], outline=(200, 200, 200, 255))
circ = circ.filter(ImageFilter.GaussianBlur(0.5))
save(circ, "effect/domain_circle.png")
wall = Image.new("RGBA", (32, 32), (0, 0, 0, 255))
for y in range(32):
    for x in range(32):
        a = (1 - y / 31) ** 1.5
        stripe = 0.6 + 0.4 * math.sin(x / 32 * math.tau * 2)
        v = clamp(255 * (1 - (y / 31)) ** 2 * stripe)
        wall.putpixel((x, y), (v, v, v, 255))
save(wall, "effect/domain_wall.png")
# Вихрь ауры (энергетическая броня древних зверей)
sw = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
for y in range(64):
    for x in range(64):
        v = math.sin((x + y) / 64 * math.tau * 3) * 0.5 + 0.5
        v = v ** 3
        sw.putpixel((x, y), (clamp(255 * v),) * 3 + (clamp(255 * v),))
save(sw, "entity/aura_swirl.png")
# Аксессуары (белые — окрашиваются)
acc = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
rr = random.Random(3)
for y in range(64):
    for x in range(64):
        f = 0.85 + rr.random() * 0.2
        acc.putpixel((x, y), (clamp(255 * f),) * 3 + (255,))
save(acc, "entity/soul_accessory.png")

# Иконка кольца для HUD: 2 кадра 16x16 — ореол и ядро
icon = Image.new("RGBA", (32, 16), (0, 0, 0, 0))
d = ImageDraw.Draw(icon)
d.ellipse([0, 0, 15, 15], outline=(255, 255, 255, 120), width=3)
d.ellipse([1, 1, 14, 14], outline=(255, 255, 255, 200), width=1)
d.ellipse([16 + 3, 3, 16 + 12, 12], outline=(255, 255, 255, 255), width=2)
save(icon, "gui/ring_icon.png")

# Частицы: искра (4 кадра) и руна (4 кадра)
for i in range(4):
    s = 8
    img = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    r = radial(s, (255, 255, 255, 255), (255, 255, 255, 0), 1.0 + i * 0.4)
    img.alpha_composite(r)
    d = ImageDraw.Draw(img)
    if i < 2:
        d.line([(3.5, 0), (3.5, 7)], fill=(255, 255, 255, 140))
        d.line([(0, 3.5), (7, 3.5)], fill=(255, 255, 255, 140))
    save(img, f"particle/soul_flare_{i}.png")
RUNES = [["..#..", ".###.", "#.#.#", "..#..", ".#.#."], ["#...#", ".#.#.", "..#..", ".#.#.", "#...#"],
         [".###.", "#...#", "#.#.#", "#...#", ".###."], ["##.##", "..#..", "#####", "..#..", "##.##"]]
for i, r in enumerate(RUNES):
    img = Image.new("RGBA", (8, 8), (0, 0, 0, 0))
    for y, row in enumerate(r):
        for x, ch in enumerate(row):
            if ch == "#":
                img.putpixel((x + 1, y + 1), (255, 255, 255, 255))
    save(img, f"particle/soul_rune_{i}.png")
wjson(os.path.join(A, "particles/soul_flare.json"), {"textures": [f"{MOD}:soul_flare_{i}" for i in range(4)]})
wjson(os.path.join(A, "particles/soul_rune.json"), {"textures": [f"{MOD}:soul_rune_{i}" for i in range(4)]})

# ---------------------------------------------------------------- модели и blockstates
def item_model(name, parent="minecraft:item/generated", tex=None):
    wjson(os.path.join(A, f"models/item/{name}.json"), {"parent": parent, "textures": {"layer0": tex or f"{MOD}:item/{name}"}})

for n in ["beast_hide", "beast_blood", "beast_meat", "cooked_beast_meat"]:
    item_model(n)
for h in ["moon_orchid", "blood_ginseng", "ice_lotus", "flame_lily"]:
    wjson(os.path.join(A, f"models/block/{h}.json"), {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": f"{MOD}:block/{h}"}})
    wjson(os.path.join(A, f"blockstates/{h}.json"), {"variants": {"": {"model": f"{MOD}:block/{h}"}}})
for b in ["soul_stone", "soul_stone_glowing"]:
    wjson(os.path.join(A, f"models/block/{b}.json"), {"parent": "minecraft:block/cube_all", "textures": {"all": f"{MOD}:block/{b}"}})
    wjson(os.path.join(A, f"blockstates/{b}.json"), {"variants": {"": {"model": f"{MOD}:block/{b}"}}})
    wjson(os.path.join(A, f"models/item/{b}.json"), {"parent": f"{MOD}:block/{b}"})
# Алтарь: три ступени
def el(fr, to, uvside):
    faces = {}
    for f in ["north", "south", "east", "west"]:
        faces[f] = {"texture": "#side", "uv": uvside}
    faces["up"] = {"texture": "#top"}
    faces["down"] = {"texture": "#bottom"}
    return {"from": fr, "to": to, "faces": faces}
wjson(os.path.join(A, "models/block/awakening_altar.json"), {
    "parent": "minecraft:block/block", "render_type": "minecraft:cutout",
    "textures": {"particle": f"{MOD}:block/awakening_altar_side", "side": f"{MOD}:block/awakening_altar_side",
                 "top": f"{MOD}:block/awakening_altar_top", "bottom": f"{MOD}:block/awakening_altar_bottom"},
    "elements": [el([0, 0, 0], [16, 4, 16], [0, 12, 16, 16]), el([3, 4, 3], [13, 10, 13], [3, 4, 13, 10]), el([1, 10, 1], [15, 13, 15], [0, 0, 16, 3])]})
wjson(os.path.join(A, "blockstates/awakening_altar.json"), {"variants": {"": {"model": f"{MOD}:block/awakening_altar"}}})
wjson(os.path.join(A, "models/item/awakening_altar.json"), {"parent": f"{MOD}:block/awakening_altar"})
for e in ["moon_rabbit", "moon_wolf", "flame_tiger", "shadow_leopard", "blaze_lion", "spirit_fox", "mist_deer", "iron_boar", "rock_bull",
          "crystal_rhino", "thunder_bear", "stone_turtle", "mountain_ape", "jade_serpent", "abyss_centipede", "ghost_spider", "blood_scorpion",
          "flame_crane", "storm_eagle", "frost_owl",
          "white_tiger", "nether_cat", "azure_dragon", "golden_dragon", "bone_dragon", "silver_dragon", "crystal_unicorn", "titan_ape", "sky_python",
          "ice_bear", "face_spider", "ice_scorpion", "wind_hawk", "fire_phoenix", "ice_phoenix", "dark_phoenix", "ghost_bat", "mandala_serpent",
          "golden_centipede", "lava_lizard", "terror_bear", "armored_pangolin", "deep_whale", "blood_shark", "spirit_seahorse", "kraken", "abyss_ray",
          "lantern_jelly", "golden_koi", "sea_crab"]:
    wjson(os.path.join(A, f"models/item/{e}_spawn_egg.json"), {"parent": "minecraft:item/template_spawn_egg"})

# ---------------------------------------------------------------- лут, рецепты, теги
def self_drop(b):
    wjson(os.path.join(D, f"loot_tables/blocks/{b}.json"), {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{MOD}:{b}"}],
           "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
for b in ["awakening_altar", "soul_stone", "soul_stone_glowing", "moon_orchid", "blood_ginseng", "ice_lotus", "flame_lily",
          "sky_peony", "ghost_mushroom", "snow_chrysanthemum", "sun_grass", "spirit_log", "spirit_planks"]:
    self_drop(b)
wjson(os.path.join(D, "loot_tables/chests/temple.json"), {"type": "minecraft:chest", "pools": [
    {"rolls": {"min": 3, "max": 6}, "entries": [
        {"type": "minecraft:item", "name": f"{MOD}:moon_orchid", "weight": 10, "functions": [{"function": "minecraft:set_count", "count": {"min": 1, "max": 3}}]},
        {"type": "minecraft:item", "name": f"{MOD}:blood_ginseng", "weight": 8},
        {"type": "minecraft:item", "name": f"{MOD}:ice_lotus", "weight": 2},
        {"type": "minecraft:item", "name": f"{MOD}:soul_crystal", "weight": 10, "functions": [{"function": "minecraft:set_count", "count": {"min": 1, "max": 4}}]},
        {"type": "minecraft:item", "name": f"{MOD}:soul_orb", "weight": 4},
        {"type": "minecraft:item", "name": "minecraft:golden_apple", "weight": 4},
        {"type": "minecraft:item", "name": "minecraft:bread", "weight": 12, "functions": [{"function": "minecraft:set_count", "count": {"min": 2, "max": 6}}]},
        {"type": "minecraft:item", "name": "minecraft:iron_ingot", "weight": 10, "functions": [{"function": "minecraft:set_count", "count": {"min": 1, "max": 5}}]},
        {"type": "minecraft:item", "name": "minecraft:diamond", "weight": 2}]}]})

def shaped(name, pattern, key, result, count=1):
    wjson(os.path.join(D, f"recipes/{name}.json"), {"type": "minecraft:crafting_shaped", "pattern": pattern,
          "key": {k: {"item": v} for k, v in key.items()}, "result": {"item": result, "count": count}})
shaped("soul_stone", ["DD", "DD"], {"D": "minecraft:cobbled_deepslate"}, f"{MOD}:soul_stone", 4)
shaped("soul_stone_glowing", [" C ", "CSC", " C "], {"C": f"{MOD}:soul_crystal", "S": f"{MOD}:soul_stone"}, f"{MOD}:soul_stone_glowing", 1)
shaped("soul_orb", [" G ", "GCG", " I "], {"G": "minecraft:glass", "C": f"{MOD}:soul_crystal", "I": "minecraft:gold_ingot"}, f"{MOD}:soul_orb")
shaped("leather_from_hide", ["HH", "HH"], {"H": f"{MOD}:beast_hide"}, "minecraft:leather", 3)
wjson(os.path.join(D, "recipes/cooked_beast_meat.json"), {"type": "minecraft:smelting", "ingredient": {"item": f"{MOD}:beast_meat"}, "result": f"{MOD}:cooked_beast_meat", "experience": 0.35, "cookingtime": 200})
wjson(os.path.join(D, "recipes/cooked_beast_meat_smoking.json"), {"type": "minecraft:smoking", "ingredient": {"item": f"{MOD}:beast_meat"}, "result": f"{MOD}:cooked_beast_meat", "experience": 0.35, "cookingtime": 100})
wjson(os.path.join(D, "recipes/cooked_beast_meat_campfire.json"), {"type": "minecraft:campfire_cooking", "ingredient": {"item": f"{MOD}:beast_meat"}, "result": f"{MOD}:cooked_beast_meat", "experience": 0.35, "cookingtime": 600})
wjson(os.path.join(RES, "data/minecraft/tags/blocks/mineable/pickaxe.json"), {"replace": False, "values": [f"{MOD}:awakening_altar", f"{MOD}:soul_stone", f"{MOD}:soul_stone_glowing"]})
wjson(os.path.join(RES, "data/minecraft/tags/blocks/needs_iron_tool.json"), {"replace": False, "values": [f"{MOD}:awakening_altar"]})
wjson(os.path.join(RES, "data/minecraft/tags/blocks/small_flowers.json"), {"replace": False, "values": [f"{MOD}:moon_orchid", f"{MOD}:blood_ginseng", f"{MOD}:ice_lotus", f"{MOD}:flame_lily"]})
print("assets ok")
