"""
Генератор моделей зверей духа: из одного описания делает
 1) Java-класс BeastLayers с LayerDefinition (кубы, UV, пивоты),
 2) текстуры с правильной UV-развёрткой + светящиеся слои (глаза, руны).
Запуск: python3 tools/gen_models.py (из корня проекта)
"""
import math, os, random
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEX = os.path.join(ROOT, "src/main/resources/assets/soulcontinent/textures/entity")
JAVA = os.path.join(ROOT, "src/main/java/com/soulcontinent/client/render/BeastLayers.java")
os.makedirs(TEX, exist_ok=True)

# part: (name, parent, pivot(x,y,z), rot(x,y,z), [cubes]) ; cube: (x,y,z,w,h,d, mat)
def P(name, parent, pivot, cubes, rot=(0, 0, 0)):
    return dict(name=name, parent=parent, pivot=pivot, rot=rot, cubes=cubes)

REQ_QUAD = ["body", "head", "jaw", "leg_fl", "leg_fr", "leg_bl", "leg_br", "tail", "tail_tip"]

def quad(bw, bh, bl, by, leg, legh, head, snout, extra, tail=(3, 3, 9), tipl=6, ears="pointy", neck_y=None):
    """Параметрическое четвероногое. Голова смотрит в -Z."""
    parts = []
    hz = -bl / 2
    parts.append(P("body", "root", (0, by, 0), [(-bw / 2, -bh / 2, -bl / 2, bw, bh, bl, "body")]))
    lx = bw / 2 - leg / 2 - 0.2
    lz = bl / 2 - leg / 2 - 1
    ly = 24 - legh
    for n, sx, sz in (("leg_fl", -1, -1), ("leg_fr", 1, -1), ("leg_bl", -1, 1), ("leg_br", 1, 1)):
        parts.append(P(n, "root", (sx * lx, ly, sz * lz), [(-leg / 2, 0, -leg / 2, leg, legh, leg, "leg")]))
    hw, hh, hd = head
    hy = by - bh / 2 + 1 if neck_y is None else neck_y
    parts.append(P("head", "root", (0, hy, hz), [(-hw / 2, -hh / 2, -hd, hw, hh, hd, "head")]))
    sw, sh, sd = snout
    parts.append(P("snout", "head", (0, 0, 0), [(-sw / 2, hh / 2 - sh - 0.5, -hd - sd, sw, sh, sd, "snout")]))
    parts.append(P("jaw", "head", (0, hh / 2 - 0.5, -hd), [(-sw / 2 + 0.5, 0, -sd + 0.5, sw - 1, 1.5, sd - 0.5, "jaw")]))
    if ears == "pointy":
        parts.append(P("ear_l", "head", (-hw / 2 + 1, -hh / 2, -hd / 2), [(-1, -3, -0.5, 2, 3, 1, "ear")]))
        parts.append(P("ear_r", "head", (hw / 2 - 1, -hh / 2, -hd / 2), [(-1, -3, -0.5, 2, 3, 1, "ear")]))
    elif ears == "round":
        parts.append(P("ear_l", "head", (-hw / 2 + 1, -hh / 2, -hd / 2), [(-1.5, -2, -0.5, 3, 2, 1, "ear")]))
        parts.append(P("ear_r", "head", (hw / 2 - 1, -hh / 2, -hd / 2), [(-1.5, -2, -0.5, 3, 2, 1, "ear")]))
    tw, th, tl = tail
    parts.append(P("tail", "root", (0, by - bh / 2 + 1.5, bl / 2 - 0.5), [(-tw / 2, -th / 2, 0, tw, th, tl, "tail")], rot=(-0.6, 0, 0)))
    parts.append(P("tail_tip", "tail", (0, 0, tl - 0.5), [(-tw / 2 + 0.5, -th / 2 + 0.5, 0, max(1, tw - 1), max(1, th - 1), tipl, "tailtip")] if tipl else []))
    parts += extra
    return parts

def spider():
    parts = [
        P("body", "root", (0, 15, 0), [(-4, -3, -4, 8, 6, 8, "body")]),
        P("abdomen", "root", (0, 14, 4), [(-6, -5, 0, 12, 9, 13, "abdomen")]),
        P("head", "root", (0, 15, -4), [(-4, -3.5, -7, 8, 7, 7, "head")]),
        P("jaw", "head", (0, 2, -7), [(-3, 0, -2, 2, 3, 2, "fang"), (1, 0, -2, 2, 3, 2, "fang")]),
    ]
    for i in range(4):
        z = -2.5 + i * 1.7
        parts.append(P(f"leg_l{i}", "root", (-4, 15, z), [(-15, -1, -1, 15, 2, 2, "leg")]))
        parts.append(P(f"leg_r{i}", "root", (4, 15, z), [(0, -1, -1, 15, 2, 2, "leg")]))
    return parts

def serpent():
    parts = [
        P("head", "root", (0, 19, -24), [(-3.5, -2.5, -8, 7, 5, 8, "head")]),
        P("jaw", "head", (0, 2.5, -1), [(-3, 0, -7, 6, 1.5, 7, "jaw")]),
        P("horn_l", "head", (-2.5, -2.5, -1), [(-0.5, -1, 0, 1, 1, 5, "horn")], rot=(0.5, -0.3, 0)),
        P("horn_r", "head", (2.5, -2.5, -1), [(-0.5, -1, 0, 1, 1, 5, "horn")], rot=(0.5, 0.3, 0)),
        P("frill", "head", (0, -1, 0), [(-5, -3, 0, 10, 5, 1, "frill")]),
    ]
    for i in range(10):
        si = int(round(max(2.5, 6 - i * 0.35)))
        parts.append(P(f"seg{i}", "root", (0, 24 - si / 2, -24 + i * 6), [(-si / 2, -si / 2, 0, si, si, 6, "body")]))
    return parts

SPECIES = {}
REQ = {}

def pal(base, dark, belly, accent, eye, horn):
    return dict(base=base, dark=dark, belly=belly, accent=accent, eye=eye, horn=horn)

# ---------------- четвероногие
SPECIES["moon_rabbit"] = dict(parts=quad(5, 5, 8, 19, 2, 4, (5, 4, 4), (3, 2, 2), [
        P("ear_long_l", "head", (-1.5, -2, -2), [(-0.5, -7, -1, 1, 7, 2, "ear")], rot=(-0.2, 0, -0.15)),
        P("ear_long_r", "head", (1.5, -2, -2), [(-0.5, -7, -1, 1, 7, 2, "ear")], rot=(-0.2, 0, 0.15)),
        P("gem", "head", (0, 0, 0), [(-0.5, -2.5, -4.5, 1, 1, 1, "glow")]),
    ], tail=(3, 3, 2), tipl=0, ears="none", neck_y=17),
    pal=pal((236, 240, 255), (170, 180, 220), (255, 255, 255), (150, 200, 255), (120, 180, 255), (255, 255, 255)), pattern="moon")
SPECIES["moon_wolf"] = dict(
    parts=quad(8, 8, 16, 13, 3, 8, (7, 7, 6), (4, 3, 4), [
        P("mane", "body", (0, 0, 0), [(-5, -5, -8.5, 10, 10, 7, "mane")]),
        P("crest", "head", (0, 0, 0), [(-1, -4.5, -5, 2, 1, 3, "glow")]),
    ], tail=(3, 3, 8), tipl=5),
    pal=pal((160, 180, 214), (52, 66, 110), (226, 234, 246), (120, 200, 255), (120, 230, 255), (230, 236, 255)), pattern="moon")
SPECIES["flame_tiger"] = dict(
    parts=quad(10, 10, 20, 11, 4, 9, (9, 8, 7), (5, 4, 3), [
        P("brow", "head", (0, 0, 0), [(-4.5, -4.5, -7.2, 9, 2, 1, "dark")]),
        P("flame", "body", (0, -5, 0), [(-1, -2, -8, 2, 2, 16, "glow")]),
    ], tail=(2, 2, 12), tipl=7, ears="round", neck_y=9),
    pal=pal((224, 120, 42), (30, 16, 8), (250, 232, 200), (255, 180, 60), (255, 230, 60), (250, 240, 220)), pattern="stripes")
SPECIES["shadow_leopard"] = dict(
    parts=quad(7, 7, 17, 13, 3, 9, (6, 6, 6), (4, 3, 3), [
        P("shadow", "body", (0, 0, 0), [(-4, -4, -9, 8, 1, 18, "glow")]),
    ], tail=(2, 2, 13), tipl=8, ears="round", neck_y=11),
    pal=pal((70, 56, 110), (20, 14, 34), (120, 100, 160), (180, 120, 255), (200, 120, 255), (200, 200, 255)), pattern="spots")
SPECIES["blaze_lion"] = dict(
    parts=quad(11, 11, 20, 11, 4, 9, (9, 9, 7), (5, 4, 3), [
        P("big_mane", "head", (0, 0, 0), [(-7, -7, -3, 14, 14, 5, "mane")]),
        P("tuft", "tail_tip", (0, 0, 0), [(-1.5, -1.5, 5, 3, 3, 3, "mane")]),
    ], tail=(2, 2, 11), tipl=6, ears="round", neck_y=9),
    pal=pal((222, 170, 80), (150, 60, 20), (250, 225, 170), (255, 120, 30), (255, 220, 80), (255, 240, 200)), pattern="lion")
fox = quad(6, 6, 13, 17, 2, 7, (6, 5, 5), (3, 2, 3), [
        P("mark", "head", (0, 0, 0), [(-1, -3, -5.2, 2, 2, 1, "glow")]),
    ], tail=(3, 3, 9), tipl=5, neck_y=15)
for i in range(1, 9):
    yaw = (-1) ** i * (0.22 * ((i + 1) // 2))
    fox.append(P(f"tail{i}", "root", (0, 15.5, 6), [(-1.5, -1.5, 0, 3, 3, 10, "tail")], rot=(-0.55, yaw, 0)))
SPECIES["spirit_fox"] = dict(parts=fox,
    pal=pal((250, 225, 236), (200, 120, 170), (255, 255, 255), (255, 120, 210), (255, 140, 220), (255, 230, 250)), pattern="fox")
deer = quad(7, 8, 15, 10, 2, 12, (5, 5, 6), (3, 3, 3), [], tail=(2, 2, 2), tipl=0, neck_y=6)
for side, sx in (("l", -1), ("r", 1)):
    deer += [P(f"antler_{side}", "head", (sx * 1.5, -2.5, -2), [(-0.5, -6, -0.5, 1, 6, 1, "horn")], rot=(-0.3, 0, sx * 0.45)),
             P(f"antler_{side}2", f"antler_{side}", (0, -3, 0), [(-0.5, -4, -0.5, 1, 4, 1, "horn")], rot=(-0.6, 0, -sx * 0.5)),
             P(f"antler_{side}3", f"antler_{side}", (0, -5.5, 0), [(-0.5, -3, -0.5, 1, 3, 1, "glow")], rot=(0.5, 0, sx * 0.3))]
SPECIES["mist_deer"] = dict(parts=deer,
    pal=pal((200, 230, 240), (120, 160, 190), (245, 250, 255), (160, 240, 255), (140, 230, 255), (230, 250, 255)), pattern="spotsl")
SPECIES["iron_boar"] = dict(parts=quad(10, 10, 16, 14, 3, 6, (8, 7, 6), (5, 4, 2), [
        P("tusk_l", "head", (-2.5, 2, -7), [(-0.5, -3, -1, 1, 3, 1, "horn")], rot=(-0.3, 0, 0)),
        P("tusk_r", "head", (2.5, 2, -7), [(-0.5, -3, -1, 1, 3, 1, "horn")], rot=(-0.3, 0, 0)),
        P("bristle", "body", (0, -5, 0), [(-1, -2, -7, 2, 2, 14, "dark")]),
    ], tail=(1, 1, 3), tipl=0, neck_y=13),
    pal=pal((120, 100, 90), (60, 50, 46), (150, 130, 110), (200, 200, 210), (255, 90, 40), (240, 230, 210)), pattern="rock")
SPECIES["rock_bull"] = dict(
    parts=quad(12, 12, 20, 11, 4, 9, (8, 8, 7), (6, 4, 2), [
        P("hump", "body", (0, 0, 0), [(-5, -9, -9, 10, 4, 9, "body")]),
        P("horn_l", "head", (-4, -3, -4), [(-5, -1, -1, 5, 2, 2, "horn")], rot=(0, 0, 0.4)),
        P("horn_r", "head", (4, -3, -4), [(0, -1, -1, 5, 2, 2, "horn")], rot=(0, 0, -0.4)),
        P("horn_lt", "horn_l", (-5, 0, 0), [(-1, -4, -1, 2, 4, 2, "horn")]),
        P("horn_rt", "horn_r", (5, 0, 0), [(-1, -4, -1, 2, 4, 2, "horn")]),
    ], tail=(2, 2, 6), tipl=3, ears="none", neck_y=10),
    pal=pal((122, 106, 90), (66, 56, 48), (170, 150, 120), (255, 150, 60), (255, 80, 40), (229, 215, 181)), pattern="rock")
SPECIES["crystal_rhino"] = dict(parts=quad(14, 13, 22, 10, 5, 9, (9, 8, 8), (6, 5, 3), [
        P("nose_horn", "head", (0, 0, -10), [(-1, -6, -1, 2, 6, 2, "crystal")], rot=(-0.4, 0, 0)),
        P("nose_horn2", "head", (0, -2, -7), [(-1, -3, -1, 2, 3, 2, "crystal")], rot=(-0.2, 0, 0)),
        P("crys1", "body", (-3, -6, -4), [(-1, -5, -1, 2, 5, 2, "crystal")], rot=(0, 0, 0.3)),
        P("crys2", "body", (3, -6, 2), [(-1, -6, -1, 2, 6, 2, "crystal")], rot=(0, 0, -0.3)),
        P("crys3", "body", (0, -6, 7), [(-1, -4, -1, 2, 4, 2, "crystal")], rot=(0.3, 0, 0)),
    ], tail=(2, 2, 4), tipl=0, ears="round", neck_y=11),
    pal=pal((110, 120, 130), (60, 66, 76), (150, 160, 170), (150, 240, 255), (150, 240, 255), (200, 250, 255)), pattern="rock")
SPECIES["thunder_bear"] = dict(
    parts=quad(12, 12, 18, 11, 5, 9, (8, 8, 7), (4, 3, 3), [
        P("spike1", "body", (0, -6, -5), [(-1, -4, -1, 2, 4, 2, "crystal")], rot=(-0.3, 0, 0)),
        P("spike2", "body", (0, -6, 0), [(-1, -5, -1, 2, 5, 2, "crystal")], rot=(-0.2, 0, 0)),
        P("spike3", "body", (0, -6, 5), [(-1, -3, -1, 2, 3, 2, "crystal")], rot=(0.2, 0, 0)),
        P("spike4", "body", (-4, -6, -2), [(-1, -3, -1, 2, 3, 2, "crystal")], rot=(0, 0, 0.4)),
        P("spike5", "body", (4, -6, -2), [(-1, -3, -1, 2, 3, 2, "crystal")], rot=(0, 0, -0.4)),
    ], tail=(3, 3, 3), tipl=0, ears="round", neck_y=9),
    pal=pal((74, 59, 44), (40, 30, 22), (120, 100, 80), (102, 217, 255), (140, 240, 255), (180, 240, 255)), pattern="bear")
turtle = quad(12, 5, 14, 19, 4, 4, (5, 4, 5), (3, 2, 2), [
        P("shell", "body", (0, 0, 0), [(-8, -8, -9, 16, 5, 18, "shell"), (-6, -11, -7, 12, 3, 14, "shell"), (-3, -13, -4, 6, 2, 8, "crystal")]),
    ], tail=(2, 2, 3), tipl=0, ears="none", neck_y=19)
SPECIES["stone_turtle"] = dict(parts=turtle,
    pal=pal((110, 140, 100), (60, 80, 56), (170, 180, 140), (120, 230, 160), (255, 200, 60), (180, 170, 150)), pattern="shell")

# ---------------- двуногий: горная обезьяна
def biped():
    return [
        P("body", "root", (0, 12, 0), [(-6, -13, -4, 12, 13, 8, "body"), (-5, -12, -4.5, 10, 9, 1, "belly")]),
        P("head", "root", (0, -1, -2), [(-4, -8, -4, 8, 8, 7, "head")]),
        P("brow", "head", (0, 0, 0), [(-4.5, -7, -4.6, 9, 2, 1, "dark")]),
        P("jaw", "head", (0, -1.5, -3), [(-3, 0, -2.5, 6, 2, 4, "jaw")]),
        P("arm_l", "root", (-7.5, 1, 0), [(-2.5, -1, -2.5, 5, 19, 5, "leg")]),
        P("arm_r", "root", (7.5, 1, 0), [(-2.5, -1, -2.5, 5, 19, 5, "leg")]),
        P("fist_l", "arm_l", (0, 17, 0), [(-3, 0, -3, 6, 4, 6, "dark")]),
        P("fist_r", "arm_r", (0, 17, 0), [(-3, 0, -3, 6, 4, 6, "dark")]),
        P("leg_l", "root", (-3, 12, 0), [(-2.5, 0, -2.5, 5, 12, 5, "leg")]),
        P("leg_r", "root", (3, 12, 0), [(-2.5, 0, -2.5, 5, 12, 5, "leg")]),
        P("rune", "body", (0, 0, 0), [(-1, -10, -5, 2, 4, 1, "glow")]),
    ]
SPECIES["mountain_ape"] = dict(parts=biped(),
    pal=pal((150, 110, 80), (70, 50, 36), (200, 170, 140), (255, 160, 60), (255, 200, 60), (230, 220, 200)), pattern="bear")
REQ["mountain_ape"] = ["body", "head", "jaw", "arm_l", "arm_r", "leg_l", "leg_r"]

# ---------------- змей и многоножка
SPECIES["jade_serpent"] = dict(parts=serpent(),
    pal=pal((63, 174, 122), (24, 92, 62), (216, 245, 196), (140, 255, 190), (255, 200, 60), (240, 210, 110)), pattern="scales")
def centipede():
    parts = [
        P("head", "root", (0, 20, -26), [(-3, -2.5, -5, 6, 5, 5, "head")]),
        P("jaw", "head", (0, 1.5, -5), [(-3, 0, -2, 2, 2, 3, "horn"), (1, 0, -2, 2, 2, 3, "horn")]),
        P("antenna_l", "head", (-2, -2.5, -4), [(-0.5, -0.5, -7, 1, 1, 7, "dark")], rot=(0.6, -0.3, 0)),
        P("antenna_r", "head", (2, -2.5, -4), [(-0.5, -0.5, -7, 1, 1, 7, "dark")], rot=(0.6, 0.3, 0)),
    ]
    for i in range(12):
        parts.append(P(f"seg{i}", "root", (0, 21, -26 + i * 4.5), [(-3, -2.5, 0, 6, 4, 5, "body")]))
        parts.append(P(f"legl{i}", f"seg{i}", (-3, 0.5, 2.5), [(-6, -0.5, -0.5, 6, 1, 1, "leg")], rot=(0, 0, -0.6)))
        parts.append(P(f"legr{i}", f"seg{i}", (3, 0.5, 2.5), [(0, -0.5, -0.5, 6, 1, 1, "leg")], rot=(0, 0, 0.6)))
    return parts
SPECIES["abyss_centipede"] = dict(parts=centipede(),
    pal=pal((90, 40, 120), (30, 12, 44), (150, 90, 180), (200, 90, 255), (255, 60, 200), (230, 200, 120)), pattern="chitin")

# ---------------- паук и скорпион
SPECIES["ghost_spider"] = dict(parts=spider(),
    pal=pal((58, 47, 79), (26, 20, 38), (90, 70, 120), (170, 120, 255), (200, 140, 255), (230, 220, 255)), pattern="ghost")
def scorpion():
    parts = [
        P("body", "root", (0, 18, 0), [(-5, -3, -6, 10, 5, 12, "body")]),
        P("head", "root", (0, 18, -6), [(-3, -2.5, -4, 6, 4, 4, "head")]),
        P("claw_l", "root", (-4, 18, -7), [(-1, -1, -7, 2, 2, 7, "leg")], rot=(0, 0.5, 0)),
        P("claw_r", "root", (4, 18, -7), [(-1, -1, -7, 2, 2, 7, "leg")], rot=(0, -0.5, 0)),
        P("pincer_l", "claw_l", (0, 0, -7), [(-2, -1.5, -5, 4, 3, 5, "dark")]),
        P("pincer_r", "claw_r", (0, 0, -7), [(-2, -1.5, -5, 4, 3, 5, "dark")]),
        P("tail0", "root", (0, 16, 6), [(-1.5, -1.5, 0, 3, 3, 4, "body")], rot=(0.6, 0, 0)),
        P("tail1", "tail0", (0, 0, 4), [(-1.5, -1.5, 0, 3, 3, 4, "body")], rot=(0.5, 0, 0)),
        P("tail2", "tail1", (0, 0, 4), [(-1.5, -1.5, 0, 3, 3, 4, "body")], rot=(0.5, 0, 0)),
        P("tail3", "tail2", (0, 0, 4), [(-1.5, -1.5, 0, 3, 3, 4, "body")], rot=(0.6, 0, 0)),
        P("stinger", "tail3", (0, 0, 4), [(-1, -1, 0, 2, 2, 4, "glow")], rot=(0.9, 0, 0)),
    ]
    for i in range(4):
        z = -3 + i * 2.5
        parts.append(P(f"leg_l{i}", "root", (-5, 18, z), [(-10, -1, -1, 10, 2, 2, "leg")]))
        parts.append(P(f"leg_r{i}", "root", (5, 18, z), [(0, -1, -1, 10, 2, 2, "leg")]))
    return parts
SPECIES["blood_scorpion"] = dict(parts=scorpion(),
    pal=pal((160, 30, 40), (60, 8, 14), (200, 80, 80), (255, 80, 60), (255, 220, 60), (240, 200, 160)), pattern="chitin")

# ---------------- птицы
def bird(bw, bh, bl, by, neck, head, beak, wing, tipw, legh, tail, extra=()):
    hw, hh, hd = head
    parts = [
        P("body", "root", (0, by, 0), [(-bw / 2, -bh / 2, -bl / 2, bw, bh, bl, "body")]),
        P("neck", "root", (0, by - bh / 2 + 1, -bl / 2 + 1), [(-1.5, -neck, -1.5, 3, neck, 3, "body")] if neck else []),
        P("head", "root", (0, by - bh / 2 - neck + 1, -bl / 2), [(-hw / 2, -hh, -hd / 2 - 1, hw, hh, hd, "head")]),
        P("beak", "head", (0, -hh / 2, -hd / 2 - 1), [(-1, -1, -beak, 2, 2, beak, "horn")]),
        P("jaw", "head", (0, -hh / 2 + 1, -hd / 2 - 1), [(-0.5, 0, -beak + 1, 1, 1, beak - 1, "horn")]),
        P("wing_l", "root", (-bw / 2, by - bh / 2 + 1, -2), [(-wing[0], 0, -2, wing[0], 1, wing[1], "feather")]),
        P("wing_l_tip", "wing_l", (-wing[0], 0, 0), [(-tipw[0], 0, -1, tipw[0], 1, tipw[1], "feather")]),
        P("wing_r", "root", (bw / 2, by - bh / 2 + 1, -2), [(0, 0, -2, wing[0], 1, wing[1], "feather")]),
        P("wing_r_tip", "wing_r", (wing[0], 0, 0), [(0, 0, -1, tipw[0], 1, tipw[1], "feather")]),
        P("tail", "root", (0, by - 1, bl / 2 - 1), [(-tail[0] / 2, 0, 0, tail[0], 1, tail[1], "feather")], rot=(-0.2, 0, 0)),
        P("leg_l", "root", (-1.5, 24 - legh, 1), [(-0.5, 0, -0.5, 1, legh, 1, "horn"), (-1.5, legh - 1, -2, 3, 1, 3, "horn")]),
        P("leg_r", "root", (1.5, 24 - legh, 1), [(-0.5, 0, -0.5, 1, legh, 1, "horn"), (-1.5, legh - 1, -2, 3, 1, 3, "horn")]),
    ]
    return parts + list(extra)
BIRD_REQ = ["body", "neck", "head", "jaw", "wing_l", "wing_r", "wing_l_tip", "wing_r_tip", "tail", "leg_l", "leg_r"]
SPECIES["flame_crane"] = dict(parts=bird(6, 6, 10, 11, 8, (4, 4, 5), 6, (11, 8), (10, 7), 10, (7, 8), [
        P("crest", "head", (0, -4, 0), [(-0.5, -3, -1, 1, 3, 4, "glow")], rot=(0.6, 0, 0))]),
    pal=pal((245, 240, 235), (40, 30, 30), (255, 255, 255), (255, 90, 40), (255, 200, 60), (230, 120, 60)), pattern="feather_fire")
SPECIES["storm_eagle"] = dict(parts=bird(7, 7, 11, 15, 0, (5, 5, 6), 3, (14, 9), (12, 8), 5, (8, 8), [
        P("crown", "head", (0, -5, 0), [(-2, -1, -2, 4, 1, 4, "glow")])]),
    pal=pal((90, 100, 140), (30, 34, 60), (220, 225, 240), (120, 200, 255), (255, 230, 80), (255, 210, 60)), pattern="feather_storm")
SPECIES["frost_owl"] = dict(parts=bird(8, 9, 8, 16, 0, (8, 7, 7), 2, (10, 8), (8, 6), 3, (6, 5), [
        P("tuft_l", "head", (-3, -7, 0), [(-0.5, -2, -0.5, 1, 2, 1, "feather")], rot=(0, 0, -0.3)),
        P("tuft_r", "head", (3, -7, 0), [(-0.5, -2, -0.5, 1, 2, 1, "feather")], rot=(0, 0, 0.3))]),
    pal=pal((235, 245, 255), (150, 180, 210), (255, 255, 255), (180, 240, 255), (255, 210, 60), (230, 210, 150)), pattern="feather_frost")
for b_ in ("flame_crane", "storm_eagle", "frost_owl"):
    REQ[b_] = BIRD_REQ

# ---------------------------------------------------------------- UV упаковка

def cube_dims(c):
    x, y, z, w, h, d, mat = c
    W, H, D = int(math.floor(w)), int(math.floor(h)), int(math.floor(d))
    return max(W, 0), max(H, 0), max(D, 0)

def pack(parts, texw=128):
    cubes = []
    for p in parts:
        for i, c in enumerate(p["cubes"]):
            W, H, D = cube_dims(c)
            cubes.append([p["name"], i, 2 * (D + W), D + H, None])
    order = sorted(range(len(cubes)), key=lambda k: -cubes[k][3])
    x = y = rowh = 0
    for k in order:
        fw, fh = cubes[k][2], cubes[k][3]
        if x + fw > texw:
            x = 0
            y += rowh
            rowh = 0
        cubes[k][4] = (x, y)
        x += fw
        rowh = max(rowh, fh)
    total = y + rowh
    texh = 32
    while texh < total:
        texh *= 2
    uv = {(c[0], c[1]): c[4] for c in cubes}
    return uv, texw, texh

# ---------------------------------------------------------------- текстуры

def clamp(v):
    return max(0, min(255, int(v)))

def shade(col, f):
    return tuple(clamp(c * f) for c in col)

def mixc(a, b, t):
    return tuple(clamp(a[i] * (1 - t) + b[i] * t) for i in range(3))

def paint(name, spec):
    rnd = random.Random(hash(name) & 0xffff)
    parts = spec["parts"]
    pal = spec["pal"]
    uv, tw, th = spec["uv"], spec["tw"], spec["th"]
    img = Image.new("RGBA", (tw, th), (0, 0, 0, 0))
    glow = Image.new("RGBA", (tw, th), (0, 0, 0, 0))
    px = img.load()
    gp = glow.load()
    pat = spec["pattern"]

    def matcol(mat):
        return {
            "body": pal["base"], "mane": shade(pal["base"], 1.12), "head": pal["base"], "snout": mixc(pal["base"], pal["belly"], 0.5),
            "jaw": pal["belly"], "ear": shade(pal["base"], 0.85), "leg": shade(pal["base"], 0.9), "tail": pal["base"],
            "tailtip": mixc(pal["base"], pal["belly"], 0.6) if pat != "stripes" else pal["dark"], "glow": pal["accent"],
            "dark": pal["dark"], "horn": pal["horn"], "crystal": pal["accent"], "abdomen": pal["base"], "fang": pal["horn"],
            "frill": pal["accent"], "shell": shade(pal["dark"], 1.3), "feather": pal["base"], "belly": pal["belly"],
        }.get(mat, pal["base"])

    for p in parts:
        for i, c in enumerate(p["cubes"]):
            W, H, D = cube_dims(c)
            mat = c[6]
            u, v = uv[(p["name"], i)]
            base = matcol(mat)
            faces = {
                "top": (u + D, v, W, D), "bottom": (u + D + W, v, W, D),
                "right": (u, v + D, D, H), "front": (u + D, v + D, W, H),
                "left": (u + D + W, v + D, D, H), "back": (u + 2 * D + W, v + D, W, H),
            }
            for fname, (fx, fy, fw, fh) in faces.items():
                for yy in range(fh):
                    for xx in range(fw):
                        col = base
                        n = rnd.random()
                        f = 1.0 + (n - 0.5) * 0.16
                        if fname == "top": f *= 1.08
                        if fname == "bottom": col = mixc(col, pal["belly"], 0.7 if mat in ("body", "abdomen", "seg") else 0.2); f *= 0.85
                        if fname in ("left", "right", "front", "back") and fh > 2:
                            t = yy / max(1, fh - 1)
                            if mat in ("body", "abdomen", "head", "mane"):
                                col = mixc(col, pal["belly"], max(0, t - 0.55) * 1.2)
                            f *= 1.05 - t * 0.12
                        # Узоры видов
                        if pat == "stripes" and mat in ("body", "head", "tail", "leg"):
                            k = xx if fname in ("left", "right") else (yy if fname == "top" else xx)
                            if (k + (yy // 3 if fname != "top" else xx // 3)) % 5 == 0 and rnd.random() < 0.85:
                                col = pal["dark"]
                        if pat == "moon" and mat in ("body", "mane") and fname == "top" and abs(xx - fw / 2 + 0.5) < 1.2:
                            col = pal["dark"]
                        if pat == "rock" and mat in ("body", "head", "leg") and rnd.random() < 0.08:
                            col = shade(pal["dark"], 0.8)
                        if pat == "bear" and mat == "body" and fname == "top" and rnd.random() < 0.05:
                            col = shade(pal["accent"], 0.7)
                        if pat == "ghost" and mat == "abdomen" and fname in ("top", "back"):
                            cx, cy = fw / 2, fh / 2
                            r = math.hypot((xx - cx) / max(1, fw) * 2, (yy - cy) / max(1, fh) * 2)
                            if 0.45 < r < 0.62 or (abs(xx - cx) < 0.8 and yy < fh * 0.7):
                                col = pal["accent"]
                                gp[fx + xx, fy + yy] = pal["accent"] + (200,)
                        if pat in ("spots", "spotsl") and mat in ("body", "head", "tail", "leg") and rnd.random() < 0.12:
                            col = pal["dark"] if pat == "spots" else shade(pal["belly"], 1.05)
                        if pat == "lion" and mat == "mane":
                            col = mixc(pal["accent"], pal["dark"], rnd.random() * 0.6)
                        if pat == "fox" and mat in ("tail", "tailtip") and fname != "bottom":
                            col = mixc(pal["base"], pal["accent"], (xx + yy) / max(1, fw + fh) * 0.7)
                        if pat == "shell" and mat == "shell":
                            if xx % 4 == 0 or yy % 4 == 0: col = shade(pal["dark"], 0.7)
                            elif rnd.random() < 0.05: col = pal["accent"]
                        if pat == "chitin" and mat in ("body", "head", "leg"):
                            if (yy % 3 == 0) or (xx % 4 == 0 and fname in ("left", "right")): col = shade(pal["dark"], 1.2)
                        if pat.startswith("feather") and mat in ("feather", "body", "head"):
                            t_ = xx / max(1, fw - 1)
                            if mat == "feather":
                                col = mixc(pal["base"], pal["accent"] if pat != "feather_storm" else pal["dark"], t_ * 0.9)
                                if yy % 2 == 0 and xx % 2 == 0: col = shade(col, 0.85)
                            if pat == "feather_fire" and mat == "head" and fname == "top": col = (220, 30, 30)
                        if pat == "ghost" and mat == "leg" and (xx // 3) % 2 == 0:
                            col = pal["dark"]
                        if pat == "scales" and mat in ("body", "head"):
                            if (xx + (yy % 2) * 1) % 2 == 0 and yy % 2 == 0:
                                col = shade(col, 0.78)
                            if fname == "bottom":
                                col = pal["belly"] if yy % 2 else shade(pal["belly"], 0.85)
                        if mat in ("glow", "crystal", "frill"):
                            gp[fx + xx, fy + yy] = pal["accent"] + (230 if mat != "frill" else 150,)
                            f = 1.15 if (xx + yy) % 2 else 1.0
                        if mat == "horn":
                            col = mixc(pal["horn"], pal["dark"], yy / max(1, fh) * 0.3)
                        if fx + xx < tw and fy + yy < th:
                            px[fx + xx, fy + yy] = shade(col, f) + (255,)
            # Глаза на передней грани головы
            if p["name"] == "head" and i == 0:
                fx, fy, fw, fh = faces["front"]
                ey = fy + max(1, fh // 3)
                eyes = [(fx + 1, ey), (fx + fw - 3, ey)]
                if pat == "ghost":
                    eyes += [(fx + 2, ey - 1), (fx + fw - 4, ey - 1), (fx + 3, ey + 2), (fx + fw - 5, ey + 2)]
                for ex, eyy in eyes:
                    for ddx in range(2):
                        if 0 <= ex + ddx < tw and 0 <= eyy < th:
                            px[ex + ddx, eyy] = pal["eye"] + (255,)
                            gp[ex + ddx, eyy] = pal["eye"] + (255,)
                    if 0 <= eyy + 1 < th:
                        px[ex, eyy + 1] = shade(pal["dark"], 0.6) + (255,)
                # Боковые глаза (видны сбоку)
                for side in ("left", "right"):
                    sx, sy, sw, sh = faces[side]
                    exx = sx + (1 if side == "left" else sw - 2)
                    if sw > 2 and 0 <= exx < tw:
                        px[exx, sy + max(1, sh // 3)] = pal["eye"] + (255,)
                        gp[exx, sy + max(1, sh // 3)] = pal["eye"] + (255,)
            if p["name"] == "jaw":
                # Зубы
                fx, fy, fw, fh = faces["front"]
                for xx in range(0, fw, 2):
                    if fy - 1 >= 0:
                        px[fx + xx, fy] = (245, 245, 235, 255)
    img.save(os.path.join(TEX, f"{name}.png"))
    glow.save(os.path.join(TEX, f"{name}_glow.png"))

# ---------------------------------------------------------------- Java

def f(v):
    s = ("%.3f" % v).rstrip("0").rstrip(".")
    if s == "-0": s = "0"
    return s + "F"

def java_for(name, spec, required):
    lines = []
    m = "".join(w.capitalize() for w in name.split("_"))
    lines.append(f"    public static LayerDefinition create{m}() {{")
    lines.append("        MeshDefinition mesh = new MeshDefinition();")
    lines.append("        PartDefinition root = mesh.getRoot();")
    lines.append("        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();")
    lines.append("        p.put(\"root\", root);")
    names = {pp["name"] for pp in spec["parts"]}
    for pp in spec["parts"]:
        cb = "CubeListBuilder.create()"
        for i, c in enumerate(pp["cubes"]):
            u, v = spec["uv"][(pp["name"], i)]
            x, y, z, w, h, d, mat = c
            W, H, D = cube_dims(c)
            cb += f".texOffs({u}, {v}).addBox({f(x)}, {f(y)}, {f(z)}, {f(W)}, {f(H)}, {f(D)})"
        px_, py_, pz_ = pp["pivot"]
        rx, ry, rz = pp["rot"]
        lines.append(f"        p.put(\"{pp['name']}\", p.get(\"{pp['parent']}\").addOrReplaceChild(\"{pp['name']}\", {cb}, "
                     f"PartPose.offsetAndRotation({f(px_)}, {f(py_)}, {f(pz_)}, {f(rx)}, {f(ry)}, {f(rz)})));")
    for r in required:
        if r not in names:
            lines.append(f"        root.addOrReplaceChild(\"{r}\", CubeListBuilder.create(), PartPose.ZERO);")
    lines.append(f"        return LayerDefinition.create(mesh, {spec['tw']}, {spec['th']});")
    lines.append("    }")
    return "\n".join(lines)

out = ["package com.soulcontinent.client.render;", "",
       "import net.minecraft.client.model.geom.PartPose;",
       "import net.minecraft.client.model.geom.builders.*;", "",
       "/** СГЕНЕРИРОВАНО tools/gen_models.py — не редактировать вручную. */",
       "public final class BeastLayers {", "    private BeastLayers() {}", ""]
for name, spec in SPECIES.items():
    uv, tw, th = pack(spec["parts"], 128)
    spec["uv"], spec["tw"], spec["th"] = uv, tw, th
    if name in REQ: req = REQ[name]
    elif name in ("ghost_spider", "jade_serpent", "abyss_centipede", "blood_scorpion"): req = []
    else: req = REQ_QUAD
    out.append(java_for(name, spec, req))
    out.append("")
    paint(name, spec)
    print(name, tw, th)
out.append("    /** Диспетчер по id вида. */")
out.append("    public static LayerDefinition create(String id) {")
out.append("        return switch (id) {")
for name in SPECIES:
    m = "".join(w.capitalize() for w in name.split("_"))
    out.append(f'            case "{name}" -> create{m}();')
out.append("            default -> createMoonWolf();")
out.append("        };")
out.append("    }")
out.append("}")
os.makedirs(os.path.dirname(JAVA), exist_ok=True)
open(JAVA, "w").write("\n".join(out) + "\n")
print("ok")
