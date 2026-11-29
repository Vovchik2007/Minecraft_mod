"""
Объёмные (3D) модели предметов из кубоидов + текстуры-палитры, новые блоки, текстуры эффектов
(собственные процедурные иероглифы для колец, трубка кольца, серп удара, луч, сфера), кости на теле, броня.
"""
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
        json.dump(obj, f, ensure_ascii=False, indent=1)

def save(img, rel):
    p = os.path.join(A, "textures", rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    img.save(p)

def clamp(v): return max(0, min(255, int(v)))
def shade(c, f): return tuple(clamp(x * f) for x in c[:3]) + ((c[3],) if len(c) > 3 else (255,))
def hexc(h): return ((h >> 16) & 255, (h >> 8) & 255, h & 255, 255)

# ================================================================ палитры 3D-предметов
def palette_tex(name, cells, seed=1):
    """cells: список 16 цветов (сетка 4x4 ячейки по 4x4 px) с лёгким шумом и бликом."""
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    for i, c in enumerate(cells):
        cx, cy = (i % 4) * 4, (i // 4) * 4
        for y in range(4):
            for x in range(4):
                f = 1.08 - y * 0.05 + rnd.uniform(-0.05, 0.05)
                if x == 0 and y == 0: f += 0.12
                img.putpixel((cx + x, cy + y), shade(c, f))
    save(img, f"item/3d/{name}.png")
    return f"{MOD}:item/3d/{name}"

def cell_uv(i):
    cx, cy = (i % 4) * 4, (i // 4) * 4
    return [cx + 0.5, cy + 0.5, cx + 3.5, cy + 3.5]

def box(fr, to, cell, rot=None, faces_cell=None, shade_=True):
    faces = {}
    for f in ["north", "south", "east", "west", "up", "down"]:
        c = faces_cell.get(f, cell) if faces_cell else cell
        faces[f] = {"texture": "#t", "uv": cell_uv(c)}
    e = {"from": fr, "to": to, "faces": faces}
    if rot: e["rotation"] = {"origin": rot[0], "axis": rot[1], "angle": rot[2]}
    if not shade_: e["shade"] = False
    return e

DISPLAY_ITEM = {
    "thirdperson_righthand": {"rotation": [0, 0, 0], "translation": [0, 3, 1], "scale": [0.55, 0.55, 0.55]},
    "thirdperson_lefthand": {"rotation": [0, 0, 0], "translation": [0, 3, 1], "scale": [0.55, 0.55, 0.55]},
    "firstperson_righthand": {"rotation": [0, -45, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "firstperson_lefthand": {"rotation": [0, -45, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "ground": {"translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
    "gui": {"rotation": [25, -35, 0], "translation": [0, 0, 0], "scale": [0.85, 0.85, 0.85]},
    "fixed": {"rotation": [0, 0, 0], "scale": [1, 1, 1]},
    "head": {"translation": [0, 13, 7], "scale": [1, 1, 1]},
}
DISPLAY_TOOL = {
    "thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85]},
    "thirdperson_lefthand": {"rotation": [0, 90, -55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85]},
    "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "ground": {"translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
    "gui": {"rotation": [30, -40, 45], "translation": [0, 0, 0], "scale": [0.72, 0.72, 0.72]},
    "fixed": {"rotation": [0, 90, 0], "scale": [1, 1, 1]},
}

def model3d(name, tex, elements, display=DISPLAY_ITEM):
    wjson(os.path.join(A, f"models/item/{name}.json"), {"credit": "Soul Continent", "texture_size": [16, 16],
          "textures": {"t": tex, "particle": tex}, "elements": elements, "display": display})

# ---------------------------------------------------------------- кости души (кость + золото + камень)
BONE_CELLS = [(245, 236, 210), (225, 212, 180), (200, 186, 150), (255, 248, 230),
              (230, 180, 60), (255, 215, 90), (190, 140, 40), (255, 240, 160),
              (255, 90, 40), (150, 80, 255), (90, 210, 255), (255, 60, 80),
              (120, 100, 80), (80, 60, 50), (255, 255, 255), (30, 20, 30)]
bt = palette_tex("bone", BONE_CELLS, 3)
def bone_shaft(x0, y0, x1, y1, z=7.5, w=2):
    return box([x0, y0, z - w / 2], [x1, y1, z + w / 2], 0)
# Череп
model3d("soul_bone_head", bt, [
    box([4, 4, 4], [12, 11, 12], 0), box([5, 11, 5], [11, 13, 11], 3), box([5, 2, 4.5], [11, 4, 10], 1),
    box([5, 7, 3.5], [7, 9, 4.2], 15), box([9, 7, 3.5], [11, 9, 4.2], 15),
    box([7.2, 9.5, 3.4], [8.8, 11, 4.0], 9, shade_=False),
    box([4, 10, 4], [12, 11, 12], 4), box([3.5, 10.5, 7], [4.2, 13.5, 9], 5), box([11.8, 10.5, 7], [12.5, 13.5, 9], 5),
])
# Торс: позвоночник + рёбра
els = [box([7, 1, 7], [9, 15, 9], 1)]
for i in range(4):
    y = 3 + i * 3
    els += [box([2, y, 6], [7, y + 1, 7], 0), box([9, y, 6], [14, y + 1, 7], 0), box([2, y, 7], [3, y + 1, 10], 2), box([13, y, 7], [14, y + 1, 10], 2)]
els += [box([6.5, 7, 5.5], [9.5, 10, 6.5], 10, shade_=False), box([6, 13, 6], [10, 15, 10], 4)]
model3d("soul_bone_torso", bt, els)
# Руки: длинная кость под углом + коготь
def arm(mirror):
    s = -1 if mirror else 1
    ang = 45 * s
    return [box([7, 1, 7], [9, 14, 9], 0, rot=([8, 8, 8], "z", ang)),
            box([6, 0, 6], [10, 3, 10], 3, rot=([8, 8, 8], "z", ang)), box([6, 12, 6], [10, 15, 10], 3, rot=([8, 8, 8], "z", ang)),
            box([7.5, 6, 6.6], [8.5, 9, 7], 11 if mirror else 8, rot=([8, 8, 8], "z", ang)),
            box([6.5, 14.5, 7], [9.5, 16, 9], 5, rot=([8, 8, 8], "z", ang))]
model3d("soul_bone_left_arm", bt, arm(False))
model3d("soul_bone_right_arm", bt, arm(True))
def leg(mirror):
    o = 1 if mirror else 0
    return [box([7 + o, 2, 7], [9 + o, 13, 9], 0), box([5.5 + o, 12, 6], [10.5 + o, 15, 10], 3), box([6 + o, 0, 6.5], [10 + o, 2.5, 9.5], 1),
            box([6.5 + o, 7, 6.5], [9.5 + o, 8, 9.5], 4), box([7.5 + o, 7.5, 6.2], [8.5 + o, 8.5, 6.5], 10, shade_=False)]
model3d("soul_bone_left_leg", bt, leg(False))
model3d("soul_bone_right_leg", bt, leg(True))
# Внешняя кость: веер из шести костяных лучей-крыльев
els = [box([6.5, 2, 6.5], [9.5, 6, 9.5], 4)]
for i, a in enumerate([-45, -22.5, 0, 22.5, 45]):
    els.append(box([7.4, 4, 7.4], [8.6, 15, 8.6], 0 if i % 2 else 3, rot=([8, 4, 8], "z", a)))
els.append(box([7, 3, 6.4], [9, 5, 6.6], 9, shade_=False))
model3d("soul_bone_external", bt, els)

# ---------------------------------------------------------------- сфера измерения души
ot = palette_tex("orb", [(170, 120, 255), (200, 160, 255), (230, 210, 255), (255, 255, 255),
                          (210, 170, 70), (240, 200, 90), (160, 120, 40), (255, 230, 140),
                          (120, 80, 220), (90, 60, 180), (255, 200, 255), (60, 40, 120),
                          (80, 60, 40), (50, 36, 24), (255, 255, 255), (20, 10, 30)], 5)
model3d("soul_orb", ot, [
    box([4, 5, 4], [12, 13, 12], 0), box([3, 6.5, 6.5], [13, 11.5, 9.5], 1), box([6.5, 6.5, 3], [9.5, 11.5, 13], 1),
    box([5, 4, 5], [11, 14, 11], 2), box([6.5, 10, 4.2], [8, 11.5, 4.5], 3, shade_=False),
    box([4, 2, 4], [12, 4, 12], 4), box([3, 0, 3], [13, 2, 13], 6), box([6, 3, 3.6], [10, 4, 4], 7),
])

# ---------------------------------------------------------------- монеты душ (круглые, с квадратным отверстием)
def coin(name, base, dark, light, seed):
    t = palette_tex(name, [base, light, dark, shade(base, 1.2)] + [base] * 12, seed)
    els = [box([3, 7.5, 5], [13, 8.5, 11], 0), box([5, 7.5, 3], [11, 8.5, 13], 0), box([4, 7.5, 4], [12, 8.5, 12], 1)]
    # «отверстие» — тёмный квадрат и рельеф по кругу
    els += [box([7, 7.4, 7], [9, 8.6, 9], 2), box([3.5, 8.5, 7], [4.5, 8.8, 9], 3), box([11.5, 8.5, 7], [12.5, 8.8, 9], 3),
            box([7, 8.5, 3.5], [9, 8.8, 4.5], 3), box([7, 8.5, 11.5], [9, 8.8, 12.5], 3)]
    model3d(name, t, els, {**DISPLAY_ITEM, "gui": {"rotation": [70, 0, 0], "scale": [0.9, 0.9, 0.9]}})
coin("copper_soul_coin", (190, 110, 60, 255), (110, 60, 30, 255), (230, 160, 100, 255), 11)
coin("silver_soul_coin", (200, 205, 215, 255), (110, 115, 125, 255), (240, 245, 255, 255), 12)
coin("gold_soul_coin", (235, 190, 60, 255), (150, 110, 20, 255), (255, 235, 140, 255), 13)

# ---------------------------------------------------------------- ядра зверей (огранённые кристаллы)
for i, (nm, c) in enumerate([("white", 0xF2F2F2), ("yellow", 0xFFCC2E), ("purple", 0x9B3BFF), ("black", 0x2A1838), ("red", 0xFF2424)]):
    col = hexc(c)
    t = palette_tex(f"core_{nm}", [col, shade(col, 1.25), shade(col, 0.75), (255, 255, 255, 255)] + [col] * 12, 20 + i)
    model3d(f"beast_core_{nm}", t, [
        box([5, 5, 5], [11, 11, 11], 0, rot=([8, 8, 8], "y", 45)),
        box([5.5, 4, 5.5], [10.5, 12, 10.5], 1, rot=([8, 8, 8], "x", 45)),
        box([6, 6, 6], [10, 10, 10], 2, rot=([8, 8, 8], "z", 45)),
        box([7, 9, 5], [8, 10, 5.3], 3, shade_=False),
    ])

# ---------------------------------------------------------------- пилюли (шарик на нефритовом блюдце)
for nm, c in [("soul_power_pill", 0x6FC8FF), ("meridian_pill", 0xFFD040), ("recovery_pill", 0x7CF09A)]:
    col = hexc(c)
    t = palette_tex(nm, [col, shade(col, 1.2), shade(col, 0.8), (255, 255, 255, 255), (80, 170, 130, 255), (60, 140, 100, 255)] + [col] * 10, 31)
    model3d(nm, t, [
        box([6, 6, 6], [10, 10, 10], 0), box([5.5, 6.5, 6.5], [10.5, 9.5, 9.5], 1), box([6.5, 6.5, 5.5], [9.5, 9.5, 10.5], 1),
        box([6.5, 5.5, 6.5], [9.5, 10.5, 9.5], 2), box([7, 9, 6.6], [8, 10, 6.8], 3, shade_=False),
        box([4, 4, 4], [12, 5, 12], 4), box([5, 3, 5], [11, 4, 11], 5),
    ])

# ---------------------------------------------------------------- Свиток Судьбы
st = palette_tex("scroll", [(240, 228, 196), (220, 200, 160), (150, 40, 40), (200, 60, 50),
                             (230, 190, 70), (120, 70, 30), (90, 50, 20), (40, 20, 50),
                             (180, 120, 255), (255, 255, 255)] + [(240, 228, 196)] * 6, 41)
model3d("soul_scroll", st, [
    box([2, 5, 7], [14, 11, 7.6], 0), box([3, 6, 6.9], [13, 10, 7.0], 1),
    box([1, 3.5, 6], [15, 5, 8.5], 2), box([1, 11, 6], [15, 12.5, 8.5], 2),
    box([0, 3.8, 6.3], [1, 4.7, 8.2], 4), box([15, 3.8, 6.3], [16, 4.7, 8.2], 4),
    box([0, 11.3, 6.3], [1, 12.2, 8.2], 4), box([15, 11.3, 6.3], [16, 12.2, 8.2], 4),
    box([7, 7, 6.8], [9, 9, 6.9], 8, shade_=False), box([5, 8, 6.85], [6, 9, 6.95], 7), box([10, 7, 6.85], [11, 8, 6.95], 7),
])

# ---------------------------------------------------------------- проекции орудийных душ и оружие
ht = palette_tex("hammer", [(255, 180, 70), (255, 220, 140), (200, 120, 40), (255, 250, 220),
                             (120, 80, 50), (90, 60, 40), (60, 40, 30), (255, 120, 40)] + [(255, 180, 70)] * 8, 51)
model3d("soul_hammer", ht, [
    box([7.2, 0, 7.2], [8.8, 12, 8.8], 4), box([6.8, 0, 6.8], [9.2, 1.5, 9.2], 6), box([6.9, 5, 6.9], [9.1, 6, 9.1], 5),
    box([3, 11, 5.5], [13, 16, 10.5], 0), box([2, 11.5, 6], [3, 15.5, 10], 1), box([13, 11.5, 6], [14, 15.5, 10], 1),
    box([6, 12, 5.3], [10, 15, 5.6], 7, shade_=False), box([6, 12, 10.4], [10, 15, 10.7], 7, shade_=False),
], DISPLAY_TOOL)
bt2 = palette_tex("blade", [(200, 150, 255), (240, 220, 255), (120, 70, 200), (255, 255, 255),
                             (60, 40, 80), (40, 24, 56), (230, 190, 80), (170, 100, 255)] + [(200, 150, 255)] * 8, 52)
model3d("soul_blade", bt2, [
    box([7.4, 0, 7.4], [8.6, 4, 8.6], 4), box([7, 0, 7], [9, 0.8, 9], 6), box([5, 4, 7], [11, 5, 9], 6),
    box([7.2, 5, 7.6], [8.8, 15, 8.4], 0), box([7.6, 5, 7.5], [8.4, 16, 8.5], 1), box([7.5, 6, 7.4], [8.5, 14, 7.6], 7, shade_=False),
], DISPLAY_TOOL)
model3d("spirit_blade", palette_tex("spirit_blade", [(190, 220, 240), (235, 250, 255), (120, 150, 180), (255, 255, 255),
        (60, 40, 30), (40, 26, 20), (220, 170, 60), (100, 220, 255)] + [(190, 220, 240)] * 8, 53), [
    box([7.4, 0, 7.4], [8.6, 4, 8.6], 4), box([7.1, 0, 7.1], [8.9, 0.6, 8.9], 6), box([5.5, 4, 7.2], [10.5, 5, 8.8], 6),
    box([7.0, 5, 7.6], [9.0, 15, 8.4], 0), box([7.5, 15, 7.7], [8.5, 16.5, 8.3], 1), box([7.7, 5, 7.5], [8.3, 15, 7.6], 7, shade_=False),
], DISPLAY_TOOL)
mt = palette_tex("mirror", [(255, 250, 220), (255, 255, 255), (220, 210, 170), (200, 230, 255),
                             (230, 190, 80), (200, 150, 50), (150, 100, 30), (255, 240, 160)] + [(255, 250, 220)] * 8, 54)
model3d("soul_mirror", mt, [
    box([4, 5, 7.5], [12, 13, 8.5], 0), box([5, 4, 7.5], [11, 14, 8.5], 0), box([3, 6, 7.5], [13, 12, 8.5], 0),
    box([3, 5, 8.5], [13, 13, 9], 4), box([5, 6, 7.3], [11, 12, 7.5], 3, shade_=False),
    box([7, 0, 7], [9, 4, 9], 5), box([6, 2, 6.5], [10, 3, 9.5], 7),
])
lt = palette_tex("lily", [(190, 240, 255), (240, 255, 255), (130, 200, 230), (255, 255, 255),
                           (90, 180, 160), (60, 140, 120), (255, 240, 160), (150, 230, 255)] + [(190, 240, 255)] * 8, 55)
els = [box([7.5, 0, 7.5], [8.5, 8, 8.5], 4), box([6.5, 7, 6.5], [9.5, 9, 9.5], 6)]
for a in [0, 45, -45, 22.5, -22.5]:
    els.append(box([7, 8, 4], [9, 9, 12], 0, rot=([8, 8.5, 8], "y", a)))
for a in [0, 45, -45]:
    els.append(box([7.2, 8.5, 7.2], [8.8, 14, 8.8], 1, rot=([8, 8.5, 8], "z", a)))
model3d("soul_lily", lt, els)
vt = palette_tex("vine", [(90, 220, 120), (160, 255, 170), (50, 150, 80), (230, 255, 230)] + [(90, 220, 120)] * 12, 56)
els = []
for i in range(7):
    y = i * 2
    x = 8 + math.sin(i * 0.9) * 3
    els.append(box([x - 0.8, y, 7.2], [x + 0.8, y + 2.4, 8.8], 0))
    if i % 2 == 0: els.append(box([x + 0.5, y + 1, 7.5], [x + 3, y + 1.6, 8.5], 1))
model3d("soul_vine", vt, els, DISPLAY_TOOL)
hoe = palette_tex("hoe", [(160, 130, 95), (110, 80, 55), (150, 120, 110), (90, 70, 60)] + [(160, 130, 95)] * 12, 57)
model3d("soul_hoe", hoe, [box([7.4, 0, 7.4], [8.6, 14, 8.6], 0), box([4, 13, 7], [9, 15, 9], 2), box([4, 11, 7], [5.5, 13, 9], 3)], DISPLAY_TOOL)
model3d("throwing_needles", palette_tex("needles", [(220, 230, 240), (255, 255, 255), (140, 150, 160), (200, 40, 60)] + [(220, 230, 240)] * 12, 58), [
    box([7.6, 1, 6.6], [8.2, 15, 7.2], 0, rot=([8, 8, 8], "z", -22.5)), box([7.7, 1, 7.7], [8.3, 15, 8.3], 0),
    box([7.8, 1, 8.8], [8.4, 15, 9.4], 0, rot=([8, 8, 8], "z", 22.5)), box([7, 2, 7], [9, 4, 9.6], 3)], DISPLAY_TOOL)
model3d("soul_crystal", palette_tex("crystal", [(120, 190, 255), (200, 235, 255), (80, 130, 220), (255, 255, 255)] + [(120, 190, 255)] * 12, 59), [
    box([6, 0, 6], [10, 11, 10], 0), box([6.5, 10, 6.5], [9.5, 13, 9.5], 1),
    box([3, 0, 7], [6, 7, 10], 2, rot=([5, 0, 8], "z", 22.5)), box([10, 0, 6], [13, 8, 9], 1, rot=([11, 0, 8], "z", -22.5)),
    box([7, 7, 5.8], [8, 9, 6], 3, shade_=False)])

# ---------------------------------------------------------------- травы 3D (предмет)
def flower3d(name, petal, center, stem):
    t = palette_tex(f"herb_{name}", [petal, shade(petal, 1.2), shade(petal, 0.8), center, stem, shade(stem, 0.8)] + [petal] * 10, hash(name) & 255)
    els = [box([7.5, 0, 7.5], [8.5, 9, 8.5], 4), box([8.5, 3, 7.5], [11, 4, 8.5], 5, rot=([8.5, 3.5, 8], "z", 22.5)),
           box([5, 5, 7.5], [7.5, 6, 8.5], 5, rot=([7.5, 5.5, 8], "z", -22.5))]
    for a in [0, 45, -45, 22.5, -22.5, 90]:
        els.append(box([7, 9, 4.5], [9, 10, 11.5], 0 if a % 45 == 0 else 1, rot=([8, 9.5, 8], "y", a if a != 90 else 0)))
    els += [box([6.5, 9.5, 6.5], [9.5, 11, 9.5], 2), box([7.2, 10.5, 7.2], [8.8, 12, 8.8], 3)]
    model3d(name, t, els)
for nm, p_, c_, s_ in [("moon_orchid", (190, 215, 255, 255), (255, 255, 255, 255), (60, 140, 70, 255)),
                       ("blood_ginseng", (220, 30, 50, 255), (255, 160, 160, 255), (60, 140, 70, 255)),
                       ("ice_lotus", (200, 245, 255, 255), (120, 220, 255, 255), (80, 170, 190, 255)),
                       ("flame_lily", (255, 120, 30, 255), (255, 230, 80, 255), (120, 90, 40, 255)),
                       ("sky_peony", (255, 170, 220, 255), (255, 240, 120, 255), (70, 150, 90, 255)),
                       ("ghost_mushroom", (150, 110, 255, 255), (230, 220, 255, 255), (200, 200, 220, 255)),
                       ("snow_chrysanthemum", (245, 250, 255, 255), (200, 230, 255, 255), (90, 140, 120, 255)),
                       ("sun_grass", (255, 220, 70, 255), (255, 250, 200, 255), (110, 170, 60, 255))]:
    flower3d(nm, p_, c_, s_)

# ---------------------------------------------------------------- блоки: травы (cross), духовное дерево, листва
def flower_block(name, petal, center, stem, shape):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.line([(8, 15), (8, 8)], fill=stem)
    d.line([(8, 12), (5, 10)], fill=stem)
    d.line([(8, 13), (11, 11)], fill=stem)
    if shape == "peony":
        d.ellipse([4, 2, 12, 9], fill=petal)
        d.ellipse([6, 3, 10, 7], fill=shade(petal, 1.15))
        d.point([(8, 5)], fill=center)
    elif shape == "mushroom":
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(img)
        d.rectangle([7, 8, 8, 15], fill=stem)
        d.pieslice([2, 2, 13, 13], 180, 360, fill=petal)
        for p in [(5, 5), (9, 4), (7, 6), (11, 6)]: d.point([p], fill=center)
    elif shape == "chrys":
        for a in range(12):
            ang = a / 12 * math.tau
            d.line([(8, 5), (8 + math.cos(ang) * 4, 5 + math.sin(ang) * 4)], fill=petal)
        d.point([(8, 5)], fill=center)
    else:
        for i in range(5):
            x = 5 + i * 1.5
            d.line([(x, 15), (x + (i - 2) * 0.8, 6 + abs(i - 2))], fill=petal)
            d.point([(x + (i - 2) * 0.8, 5 + abs(i - 2))], fill=center)
    save(img, f"block/{name}.png")
flower_block("sky_peony", (255, 170, 220, 255), (255, 240, 120, 255), (70, 150, 90, 255), "peony")
flower_block("ghost_mushroom", (150, 110, 255, 255), (230, 220, 255, 255), (220, 220, 235, 255), "mushroom")
flower_block("snow_chrysanthemum", (245, 250, 255, 255), (200, 230, 255, 255), (90, 140, 120, 255), "chrys")
flower_block("sun_grass", (255, 220, 70, 255), (255, 250, 200, 255), (110, 170, 60, 255), "grass")
for h in ["sky_peony", "ghost_mushroom", "snow_chrysanthemum", "sun_grass"]:
    wjson(os.path.join(A, f"models/block/{h}.json"), {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": f"{MOD}:block/{h}"}})
    wjson(os.path.join(A, f"blockstates/{h}.json"), {"variants": {"": {"model": f"{MOD}:block/{h}"}}})

rnd = random.Random(77)
# Кора духовного дерева: тёмно-синяя со светящимися прожилками
side = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        f = 1 + rnd.uniform(-0.1, 0.1) - (0.15 if x % 4 == 0 else 0)
        side.putpixel((x, y), shade((54, 60, 92, 255), f))
d = ImageDraw.Draw(side)
for x0 in (2, 9, 13):
    pts = [(x0 + math.sin(y * 0.6 + x0) * 1.2, y) for y in range(16)]
    d.line(pts, fill=(120, 220, 255, 255))
save(side, "block/spirit_log.png")
top = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        r_ = math.hypot(x - 7.5, y - 7.5)
        c = (90, 110, 160) if int(r_) % 3 else (60, 70, 110)
        if r_ > 7: c = (54, 60, 92)
        top.putpixel((x, y), shade(c + (255,), 1 + rnd.uniform(-0.06, 0.06)))
top.putpixel((7, 7), (150, 230, 255, 255)); top.putpixel((8, 8), (150, 230, 255, 255))
save(top, "block/spirit_log_top.png")
pl = Image.new("RGBA", (16, 16))
for y in range(16):
    for x in range(16):
        f = 1 + rnd.uniform(-0.06, 0.06) - (0.18 if y % 4 == 3 else 0) - (0.1 if (x + (y // 4) * 5) % 8 == 0 else 0)
        pl.putpixel((x, y), shade((96, 132, 176, 255), f))
save(pl, "block/spirit_planks.png")
for nm, c in [("azure", (90, 200, 255)), ("violet", (170, 110, 255)), ("gold", (255, 200, 70)), ("crimson", (230, 60, 80))]:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            v = rnd.random()
            if v < 0.82:
                img.putpixel((x, y), shade(c + (255,), 0.65 + rnd.random() * 0.5))
    for _ in range(5):
        img.putpixel((rnd.randrange(16), rnd.randrange(16)), (255, 255, 240, 255))
    save(img, f"block/spirit_leaves_{nm}.png")
    wjson(os.path.join(A, f"models/block/spirit_leaves_{nm}.json"), {"parent": "minecraft:block/cube_all", "render_type": "minecraft:cutout_mipped", "textures": {"all": f"{MOD}:block/spirit_leaves_{nm}"}})
    wjson(os.path.join(A, f"blockstates/spirit_leaves_{nm}.json"), {"variants": {"": {"model": f"{MOD}:block/spirit_leaves_{nm}"}}})
    wjson(os.path.join(A, f"models/item/spirit_leaves_{nm}.json"), {"parent": f"{MOD}:block/spirit_leaves_{nm}"})
    wjson(os.path.join(D, f"loot_tables/blocks/spirit_leaves_{nm}.json"), {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [
        {"type": "minecraft:item", "name": f"{MOD}:spirit_leaves_{nm}", "conditions": [{"condition": "minecraft:match_tool", "predicate": {"items": ["minecraft:shears"]}}]}]}]})
wjson(os.path.join(A, "models/block/spirit_log.json"), {"parent": "minecraft:block/cube_column", "textures": {"end": f"{MOD}:block/spirit_log_top", "side": f"{MOD}:block/spirit_log"}})
wjson(os.path.join(A, "models/block/spirit_log_horizontal.json"), {"parent": "minecraft:block/cube_column_horizontal", "textures": {"end": f"{MOD}:block/spirit_log_top", "side": f"{MOD}:block/spirit_log"}})
wjson(os.path.join(A, "blockstates/spirit_log.json"), {"variants": {
    "axis=y": {"model": f"{MOD}:block/spirit_log"}, "axis=z": {"model": f"{MOD}:block/spirit_log_horizontal", "x": 90},
    "axis=x": {"model": f"{MOD}:block/spirit_log_horizontal", "x": 90, "y": 90}}})
wjson(os.path.join(A, "models/item/spirit_log.json"), {"parent": f"{MOD}:block/spirit_log"})
wjson(os.path.join(A, "models/block/spirit_planks.json"), {"parent": "minecraft:block/cube_all", "textures": {"all": f"{MOD}:block/spirit_planks"}})
wjson(os.path.join(A, "blockstates/spirit_planks.json"), {"variants": {"": {"model": f"{MOD}:block/spirit_planks"}}})
wjson(os.path.join(A, "models/item/spirit_planks.json"), {"parent": f"{MOD}:block/spirit_planks"})
# Духовная трава
g = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
d = ImageDraw.Draw(g)
for i in range(6):
    x = 2 + i * 2.4
    top_ = 3 + (i * 7) % 5
    d.line([(x, 15), (x + (i % 3 - 1), top_)], fill=(70, 160, 140, 255))
    d.point([(x + (i % 3 - 1), top_)], fill=(160, 250, 255, 255))
save(g, "block/spirit_grass.png")
wjson(os.path.join(A, "models/block/spirit_grass.json"), {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": f"{MOD}:block/spirit_grass"}})
wjson(os.path.join(A, "blockstates/spirit_grass.json"), {"variants": {"": {"model": f"{MOD}:block/spirit_grass"}}})
wjson(os.path.join(A, "models/item/spirit_grass.json"), {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:block/spirit_grass"}})
wjson(os.path.join(D, "loot_tables/blocks/spirit_grass.json"), {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [
    {"type": "minecraft:item", "name": f"{MOD}:spirit_grass", "conditions": [{"condition": "minecraft:match_tool", "predicate": {"items": ["minecraft:shears"]}}]}]}]})

# ---------------------------------------------------------------- алтарь пробуждения 3D
alt = palette_tex("altar", [(80, 66, 120), (60, 50, 90), (110, 90, 160), (40, 32, 60),
                             (220, 180, 80), (180, 140, 50), (255, 220, 120), (140, 100, 30),
                             (242, 242, 242), (255, 204, 46), (155, 59, 255), (26, 16, 32),
                             (255, 36, 36), (200, 170, 255), (255, 255, 255), (120, 200, 255)], 61)
alt_els = [box([0, 0, 0], [16, 3, 16], 1), box([1, 3, 1], [15, 4, 15], 4), box([3, 4, 3], [13, 9, 13], 0),
           box([2, 9, 2], [14, 11, 14], 2), box([1.5, 11, 1.5], [14.5, 12, 14.5], 5),
           box([2.5, 5, 2.8], [3.5, 8, 3.2], 8, shade_=False), box([4.5, 5, 2.8], [5.5, 8, 3.2], 9, shade_=False),
           box([6.5, 5, 2.8], [7.5, 8, 3.2], 10, shade_=False), box([8.5, 5, 2.8], [9.5, 8, 3.2], 11),
           box([10.5, 5, 2.8], [11.5, 8, 3.2], 12, shade_=False),
           box([6, 12, 6], [10, 13, 10], 6), box([6.5, 13, 6.5], [9.5, 16, 9.5], 13, rot=([8, 14.5, 8], "y", 45), shade_=False)]
for (x, z) in [(0.5, 0.5), (13.5, 0.5), (0.5, 13.5), (13.5, 13.5)]:
    alt_els.append(box([x, 3, z], [x + 2, 10, z + 2], 3))
    alt_els.append(box([x + 0.5, 10, z + 0.5], [x + 1.5, 11.5, z + 1.5], 15, shade_=False))
wjson(os.path.join(A, "models/block/awakening_altar.json"), {"parent": "minecraft:block/block", "render_type": "minecraft:cutout",
      "textures": {"t": alt, "particle": alt}, "elements": alt_els})

# ---------------------------------------------------------------- текстуры эффектов
# Собственные «иероглифы»: процедурные знаки из штрихов (не реальная письменность)
def glyph(seed, size=32):
    r = random.Random(seed)
    img = Image.new("L", (size, size), 0)
    d = ImageDraw.Draw(img)
    w = 3
    m = 5
    grid = [m, size // 2, size - m]
    strokes = r.randint(4, 7)
    for _ in range(strokes):
        kind = r.random()
        if kind < 0.35:
            y = r.choice(grid) + r.randint(-3, 3)
            d.line([(r.choice(grid[:2]), y), (r.choice(grid[1:]), y)], fill=255, width=w)
        elif kind < 0.7:
            x = r.choice(grid) + r.randint(-3, 3)
            d.line([(x, r.choice(grid[:2])), (x, r.choice(grid[1:]))], fill=255, width=w)
        elif kind < 0.85:
            d.line([(r.choice(grid), r.choice(grid)), (r.choice(grid), r.choice(grid))], fill=255, width=w)
        else:
            c = r.choice(grid)
            d.arc([c - 6, c - 6, c + 6, c + 6], r.randint(0, 180), r.randint(200, 360), fill=255, width=w)
    if r.random() < 0.5:
        d.rectangle([m, m, size - m, size - m], outline=255, width=2)
    return img.filter(ImageFilter.GaussianBlur(0.6))
strip = Image.new("RGBA", (16 * 32, 32), (0, 0, 0, 0))
for i in range(16):
    gl = glyph(1000 + i * 17)
    glow = gl.filter(ImageFilter.GaussianBlur(2.5))
    tile = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    px = tile.load()
    gp, glp = gl.load(), glow.load()
    for y in range(32):
        for x in range(32):
            v = max(gp[x, y], int(glp[x, y] * 0.8))
            px[x, y] = (v, v, v, 255)
    strip.paste(tile, (i * 32, 0))
save(strip, "effect/glyphs.png")
# Трубка кольца: яркие края, узор волной
tube = Image.new("RGBA", (64, 16))
for y in range(16):
    for x in range(64):
        t = math.sin(y / 15 * math.pi)
        wave = 0.8 + 0.2 * math.sin(x / 64 * math.tau * 4 + y * 0.6)
        v = clamp(255 * (0.55 + 0.45 * t) * wave)
        tube.putpixel((x, y), (v, v, v, clamp(200 + 55 * t)))
save(tube, "effect/ring_tube.png")
# Серп удара
sl = Image.new("RGBA", (32, 16), (0, 0, 0, 255))
for y in range(16):
    for x in range(32):
        edge = 1 - y / 15
        v = clamp(255 * edge ** 1.5 * (0.7 + 0.3 * math.sin(x * 0.7)))
        sl.putpixel((x, y), (v, v, v, 255))
save(sl, "effect/slash.png")
# Луч
bm = Image.new("RGBA", (16, 32), (0, 0, 0, 255))
for y in range(32):
    for x in range(16):
        v = clamp(255 * (0.6 + 0.4 * math.sin(y / 32 * math.tau * 2 + x * 0.4)) * (1 - abs(x - 7.5) / 9))
        bm.putpixel((x, y), (v, v, v, 255))
save(bm, "effect/beam.png")
# Сфера: соты-руны
sp = Image.new("RGBA", (64, 32), (0, 0, 0, 255))
d = ImageDraw.Draw(sp)
for i in range(0, 64, 8):
    for j in range(0, 32, 8):
        d.polygon([(i + 4, j), (i + 8, j + 2), (i + 8, j + 6), (i + 4, j + 8), (i, j + 6), (i, j + 2)], outline=(170, 170, 170, 255))
sp = sp.filter(ImageFilter.GaussianBlur(0.4))
save(sp, "effect/sphere.png")

# ---------------------------------------------------------------- кости на теле
bones = Image.new("RGBA", (64, 64))
glow = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
for y in range(64):
    for x in range(64):
        f = 0.9 + rnd.random() * 0.15
        bones.putpixel((x, y), shade((240, 232, 210, 255), f))
d = ImageDraw.Draw(glow)
db = ImageDraw.Draw(bones)
for _ in range(40):
    x0, y0 = rnd.randrange(64), rnd.randrange(64)
    x1, y1 = x0 + rnd.randint(-6, 6), y0 + rnd.randint(-6, 6)
    d.line([(x0, y0), (x1, y1)], fill=(255, 255, 255, 255))
    db.line([(x0, y0), (x1, y1)], fill=(230, 190, 90, 255))
save(bones, "entity/soul_bones.png")
save(glow, "entity/soul_bones_glow.png")

# ---------------------------------------------------------------- броня из шкуры зверя духа
def armor_layer(name, legs=False):
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    for y in range(32):
        for x in range(64):
            f = 0.85 + rnd.random() * 0.25
            c = (130, 96, 70) if (x // 4 + y // 4) % 5 else (90, 64, 46)
            if y % 8 == 0: c = (200, 170, 90)
            img.putpixel((x, y), shade(c + (255,), f))
    # прозрачные области вне развёртки не нужны — броня ванильной раскладки
    save(img, f"models/armor/{name}.png")
armor_layer("beast_hide_layer_1")
armor_layer("beast_hide_layer_2", True)
for piece, rows in [("helmet", ["................", "................", "....########....", "...##########...", "..###aaaaaa###..", "..##a......a##..",
                                "..##........##..", "..##........##..", "...#........#...", "................"] + ["................"] * 6),
                    ("chestplate", ["................", "...###....###...", "..####....####..", "..############..", "..#####aa#####..", "...####aa####...",
                                    "...##########...", "...###a##a###...", "...##########...", "...##########...", "....########....", "................"] + ["................"] * 4),
                    ("leggings", ["................", "...##########...", "...##########...", "...####aa####...", "...####..####...", "...###....###...",
                                  "...###....###...", "...###....###...", "...###....###...", "...###....###...", "...aaa....aaa...", "................"] + ["................"] * 4),
                    ("boots", ["................"] * 7 + ["...###....###...", "...###....###...", "...###....###...", "..####....####..", "..aaaa....aaaa..", "................"] + ["................"] * 3)]:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch == "#": img.putpixel((x, y), shade((140, 104, 76, 255), 0.9 + rnd.random() * 0.2))
            elif ch == "a": img.putpixel((x, y), (220, 180, 90, 255))
    save(img, f"item/beast_hide_{piece}.png")
    wjson(os.path.join(A, f"models/item/beast_hide_{piece}.json"), {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/beast_hide_{piece}"}})

# ---------------------------------------------------------------- рецепты и лут
def shaped(name, pattern, key, result, count=1):
    wjson(os.path.join(D, f"recipes/{name}.json"), {"type": "minecraft:crafting_shaped", "pattern": pattern,
          "key": {k: ({"item": v} if not v.startswith("#") else {"tag": v[1:]}) for k, v in key.items()}, "result": {"item": result, "count": count}})
def shapeless(name, items, result, count=1):
    wjson(os.path.join(D, f"recipes/{name}.json"), {"type": "minecraft:crafting_shapeless",
          "ingredients": [{"item": i} for i in items], "result": {"item": result, "count": count}})
M = MOD + ":"
shapeless("spirit_planks", [M + "spirit_log"], M + "spirit_planks", 4)
shaped("spirit_blade", [" C ", " C ", " S "], {"C": M + "soul_crystal", "S": M + "spirit_log"}, M + "spirit_blade")
shaped("throwing_needles", ["  I", " I ", "C  "], {"I": "minecraft:iron_nugget", "C": M + "soul_crystal"}, M + "throwing_needles", 8)
shaped("beast_hide_helmet", ["HHH", "H H"], {"H": M + "beast_hide"}, M + "beast_hide_helmet")
shaped("beast_hide_chestplate", ["H H", "HHH", "HHH"], {"H": M + "beast_hide"}, M + "beast_hide_chestplate")
shaped("beast_hide_leggings", ["HHH", "H H", "H H"], {"H": M + "beast_hide"}, M + "beast_hide_leggings")
shaped("beast_hide_boots", ["H H", "H H"], {"H": M + "beast_hide"}, M + "beast_hide_boots")
shapeless("silver_from_copper", [M + "copper_soul_coin"] * 9, M + "silver_soul_coin")
shapeless("gold_from_silver", [M + "silver_soul_coin"] * 9, M + "gold_soul_coin")
shapeless("copper_from_silver", [M + "silver_soul_coin"], M + "copper_soul_coin", 9)
shapeless("silver_from_gold", [M + "gold_soul_coin"], M + "silver_soul_coin", 9)
def chest_loot(name, entries):
    wjson(os.path.join(D, f"loot_tables/chests/{name}.json"), {"type": "minecraft:chest", "pools": [{"rolls": {"min": 3, "max": 7}, "entries": [
        {"type": "minecraft:item", "name": n, "weight": w, **({"functions": [{"function": "minecraft:set_count", "count": {"min": c[0], "max": c[1]}}]} if c else {})}
        for n, w, c in entries]}]})
chest_loot("city_house", [(M + "copper_soul_coin", 20, (3, 12)), (M + "silver_soul_coin", 10, (1, 5)), (M + "gold_soul_coin", 2, (1, 2)),
                          (M + "sun_grass", 10, (1, 3)), (M + "moon_orchid", 4, (1, 2)), (M + "throwing_needles", 4, (1, 3)),
                          ("minecraft:bread", 14, (2, 6)), ("minecraft:apple", 10, (1, 4)), ("minecraft:iron_ingot", 6, (1, 3)),
                          (M + "beast_core_white", 4, None), (M + "soul_orb", 1, None)])
chest_loot("temple", [(M + "moon_orchid", 10, (1, 3)), (M + "blood_ginseng", 8, None), (M + "ice_lotus", 2, None), (M + "soul_crystal", 10, (1, 4)),
                      (M + "soul_orb", 4, None), (M + "gold_soul_coin", 6, (1, 4)), (M + "meridian_pill", 1, None), (M + "soul_power_pill", 4, None),
                      (M + "beast_core_purple", 3, None), ("minecraft:golden_apple", 4, None), ("minecraft:diamond", 2, None)])
print("3d ok")
