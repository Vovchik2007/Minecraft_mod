"""
Генератор Континента Душ: карта (регионы/высоты/ярусы), биомы, noise settings, измерение,
пресет мира, фичи, модификаторы биомов Forge, красивая карта для GUI и метаданные для Java.
"""
import math
import json, math, os, random
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src/main/resources")
DATA = os.path.join(RES, "data/soulcontinent")
ASSETS = os.path.join(RES, "assets/soulcontinent")
JAVA = os.path.join(ROOT, "src/main/java/com/soulcontinent")
MOD = "soulcontinent"

def wjson(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)

REGIONS = ["abyssal_sea", "eastern_sea", "coast", "river",
           "imperial_plains", "eastern_plains", "sunset_woods",
           "starbeast_forest_outer", "starbeast_forest_inner", "starbeast_forest_core", "life_lake",
           "thunder_peaks", "frozen_north", "ash_valley", "holy_plateau", "poison_marsh",
           "sea_temple_isle", "golden_sands", "jade_hills", "soul_city",
           "sunset_depths", "mist_forest", "mist_depths", "scarlet_forest", "scarlet_depths"]
R = {n: i for i, n in enumerate(REGIONS)}

# ---------------------------------------------------------------- города и леса (пиксели карты; 1 px = 32 блока)
# (ключ, x, y, радиус стены в блоках, стиль, высота земли)
CITIES = [
    ("village_start", 122, 132, 72, "wood", 72),
    ("capital_west", 62, 150, 168, "imperial", 72),
    ("border_town", 164, 141, 92, "border", 73),
    ("capital_east", 252, 100, 168, "jade", 74),
    ("holy_city", 156, 174, 150, "holy", 105),
    ("ash_city", 78, 176, 110, "ash", 67),
    ("port_city", 276, 146, 112, "port", 66),
]
# (ключ, x, y, радиус в px, log10(макс. возраст), вкус)
FORESTS = [
    ("great_forest", 164, 90, 44, 5.45, "great"),
    ("sunset_forest", 94, 124, 14, 3.9, "sunset"),
    ("mist_forest", 222, 64, 17, 4.5, "mist"),
    ("scarlet_forest", 124, 177, 10, 3.6, "scarlet"),
]

W, H = 320, 224
rng = np.random.default_rng(7)

def gblur(a, sigma):
    r = int(sigma * 3) + 1
    k = np.exp(-(np.arange(-r, r + 1) ** 2) / (2 * sigma * sigma)); k /= k.sum()
    p = np.pad(a, r, mode="edge")
    p = np.apply_along_axis(lambda v: np.convolve(v, k, mode="valid"), 1, p)
    p = np.apply_along_axis(lambda v: np.convolve(v, k, mode="valid"), 0, p)
    return p

# ---------------------------------------------------------------- шум
def value_noise(w, h, cell, seed):
    r = np.random.default_rng(seed)
    gw, gh = w // cell + 3, h // cell + 3
    g = r.random((gh, gw))
    ys, xs = np.mgrid[0:h, 0:w]
    fx, fy = xs / cell, ys / cell
    x0, y0 = fx.astype(int), fy.astype(int)
    tx, ty = fx - x0, fy - y0
    tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
    a, b = g[y0, x0], g[y0, x0 + 1]
    c, d = g[y0 + 1, x0], g[y0 + 1, x0 + 1]
    return (a * (1 - tx) + b * tx) * (1 - ty) + (c * (1 - tx) + d * tx) * ty

def fractal(w, h, base, seed, oct=4):
    v = np.zeros((h, w)); amp = 1; tot = 0
    for o in range(oct):
        v += value_noise(w, h, max(2, base >> o), seed + o) * amp
        tot += amp; amp *= 0.5
    return v / tot

N1 = fractal(W, H, 48, 11)
N2 = fractal(W, H, 24, 23)
WX = (fractal(W, H, 32, 31) - 0.5) * 22
WY = (fractal(W, H, 32, 37) - 0.5) * 22
ys, xs = np.mgrid[0:H, 0:W].astype(float)
X, Y = xs + WX, ys + WY  # искажённые координаты для природных границ

def ell(cx, cy, rx, ry, xx=None, yy=None):
    xx = X if xx is None else xx
    yy = Y if yy is None else yy
    return ((xx - cx) / rx) ** 2 + ((yy - cy) / ry) ** 2

# ---------------------------------------------------------------- суша
land = ell(152, 110, 132, 90) + (N1 - 0.5) * 0.9 < 1.0
# Залив на юге и полуостров на северо-востоке
land &= ~(ell(185, 214, 26, 22) < 1)
land |= ell(250, 40, 40, 22) + (N2 - 0.5) * 0.6 < 1
island = ell(292, 150, 11, 9) + (N2 - 0.5) * 0.5 < 1
reg = np.full((H, W), R["eastern_sea"], dtype=np.uint8)
reg[land | island] = R["imperial_plains"]

# Регионы (порядок: позже — поверх)
def paint(mask, name):
    reg[mask & (land | island)] = R[name]

paint(X > 200, "eastern_plains")
paint(ell(218, 182, 30, 20) < 1, "golden_sands")
paint(ell(240, 52, 34, 22) < 1, "jade_hills")
paint(Y < 34 + (N2 - 0.5) * 14, "frozen_north")
# Громовые пики — хребет с северо-запада на юго-запад
ridge = np.zeros((H, W), bool)
for t in np.linspace(0, 1, 40):
    cx, cy = 52 + t * 48, 40 + t * 46
    ridge |= ell(cx, cy, 13, 11) < 1
paint(ridge, "thunder_peaks")
paint(ell(78, 172, 19, 13) < 1, "ash_valley")
paint(ell(156, 170, 19, 13) < 1, "holy_plateau")
paint(ell(206, 128, 15, 11) < 1, "poison_marsh")
FC = (164, 90)
FLAVOR_BIOMES = {"great": ["starbeast_forest_outer", "starbeast_forest_inner", "starbeast_forest_core"],
                 "sunset": ["sunset_woods", "sunset_depths", "sunset_depths"],
                 "mist": ["mist_forest", "mist_depths", "mist_depths"],
                 "scarlet": ["scarlet_forest", "scarlet_depths", "scarlet_depths"]}
forest_t = np.zeros((H, W))
for key, fx, fy, fr, L, flav in FORESTS:
    dd = np.sqrt((X - fx) ** 2 + (Y - fy) ** 2) / fr
    t = np.clip(1 - dd, 0, 1)
    forest_t = np.maximum(forest_t, t)
    b = FLAVOR_BIOMES[flav]
    paint(t > 0.0, b[0])
    paint(t > 0.4, b[1])
    paint(t > 0.72, b[2])
paint(ell(FC[0], FC[1], 5, 4, xs, ys) < 1, "life_lake")
for key, cxp, cyp, rad, style, base in CITIES:
    rp = rad / 32 + 1.5
    reg[((xs - cxp) ** 2 + (ys - cyp) ** 2) < rp * rp] = R["soul_city"]
reg[island] = R["sea_temple_isle"]

# Глубокое море вдали от суши
dist_land = np.array(Image.fromarray(((land | island) * 255).astype(np.uint8)).filter(ImageFilter.MaxFilter(15))) > 0
reg[(reg == R["eastern_sea"]) & ~dist_land] = R["abyssal_sea"]

# ---------------------------------------------------------------- высоты
BASE = {"abyssal_sea": 24, "eastern_sea": 46, "coast": 64, "river": 55, "imperial_plains": 71, "eastern_plains": 73,
        "sunset_woods": 73, "starbeast_forest_outer": 75, "starbeast_forest_inner": 79, "starbeast_forest_core": 84,
        "life_lake": 56, "thunder_peaks": 150, "frozen_north": 92, "ash_valley": 66, "holy_plateau": 104,
        "poison_marsh": 62, "sea_temple_isle": 72, "golden_sands": 69, "jade_hills": 92, "soul_city": 72,
        "sunset_depths": 76, "mist_forest": 82, "mist_depths": 90, "scarlet_forest": 72, "scarlet_depths": 75}
hmap = np.zeros((H, W))
for n, i in R.items():
    hmap[reg == i] = BASE[n]
# Горы выше в центре хребта
hmap += ((reg == R["thunder_peaks"]) * (N2 - 0.4) * 60)
hmap += (N1 - 0.5) * 6
hmap = gblur(np.clip(hmap, 0, 255), 2.2)
# Побережье: суша не ниже 64 на 1-2 пикселя от воды, плато крутое
water = (reg == R["eastern_sea"]) | (reg == R["abyssal_sea"])
hmap[water] = np.minimum(hmap[water], 50)
hmap[reg == R["abyssal_sea"]] = np.minimum(hmap[reg == R["abyssal_sea"]], 30)
plat = reg == R["holy_plateau"]
hmap[plat] = np.maximum(hmap[plat], 100)
hmap[(land | island) & ~water] = np.maximum(hmap[(land | island) & ~water], 64.5)
hmap[reg == R["life_lake"]] = 54
hmap[reg == R["poison_marsh"]] = np.clip(hmap[reg == R["poison_marsh"]], 61, 64)
# Города: ровная площадка + мягкий склон вокруг
for key, cxp, cyp, rad, style, base in CITIES:
    dd = np.sqrt((xs - cxp) ** 2 + (ys - cyp) ** 2) * 32
    inner = dd < rad + 24
    blend = np.clip((dd - rad - 24) / 90.0, 0, 1)
    blend = blend * blend * (3 - 2 * blend)
    hmap = np.where(dd < rad + 114, base * (1 - blend) + hmap * blend, hmap)
    hmap[inner] = base

# ---------------------------------------------------------------- реки
def river(points, width=1.3):
    img = Image.new("L", (W, H), 0)
    d = ImageDraw.Draw(img)
    pts = []
    rr = random.Random(len(points))
    for a, b in zip(points, points[1:]):
        for t in np.linspace(0, 1, 12):
            pts.append((a[0] + (b[0] - a[0]) * t + rr.uniform(-1.2, 1.2), a[1] + (b[1] - a[1]) * t + rr.uniform(-1.2, 1.2)))
    d.line(pts, fill=255, width=int(width * 2))
    return np.array(img) > 0
rivers = river([(78, 70), (84, 100), (100, 140), (112, 170), (120, 205)])
rivers |= river([(FC[0] + 5, FC[1] + 2), (190, 104), (216, 110), (246, 118), (276, 124)])
rivers |= river([(140, 40), (150, 60), (FC[0] - 4, FC[1] - 3)])
rmask = rivers & (land) & (reg != R["thunder_peaks"]) & (reg != R["life_lake"]) & (reg != R["holy_plateau"]) & (reg != R["soul_city"])
for key, cxp, cyp, rad, style, base in CITIES:
    rmask &= ((xs - cxp) ** 2 + (ys - cyp) ** 2) * 1024 > (rad + 140) ** 2
reg[rmask] = R["river"]
hmap[rmask] = np.minimum(hmap[rmask], 56)
# Сгладить берега рек
soft = gblur(hmap, 0.8)
near_r = np.array(Image.fromarray((rmask * 255).astype(np.uint8)).filter(ImageFilter.MaxFilter(3))) > 0
hmap[near_r & ~rmask] = np.minimum(hmap[near_r & ~rmask], soft[near_r & ~rmask])

# ---------------------------------------------------------------- базовый возраст зверей вне лесов (log10)
BASELOG = {"thunder_peaks": 3.5, "frozen_north": 3.7, "ash_valley": 3.6, "poison_marsh": 3.3, "sea_temple_isle": 4.4,
           "golden_sands": 2.9, "jade_hills": 2.8, "imperial_plains": 1.4, "eastern_plains": 1.5, "holy_plateau": 1.3,
           "coast": 1.4, "river": 1.6}
tier = np.full((H, W), 1.2)
for n, t in BASELOG.items():
    tier[reg == R[n]] = t
tier[(reg == R["frozen_north"]) & (Y < 18)] = 4.3

# ---------------------------------------------------------------- запись карты данных
origin = (CITIES[0][1], CITIES[0][2])  # (0,0) мира = центр Города Истоков
enc = np.zeros((H, W, 3), np.uint8)
enc[..., 0] = reg
enc[..., 1] = np.clip(np.round(hmap), 0, 255).astype(np.uint8)
enc[..., 2] = np.clip(np.round(tier * 40), 0, 255).astype(np.uint8)
os.makedirs(os.path.join(DATA, "continent"), exist_ok=True)
Image.fromarray(enc, "RGB").save(os.path.join(DATA, "continent/map.png"))

with open(os.path.join(JAVA, "world/ContinentMapMeta.java"), "w") as f:
    f.write(f"""package com.soulcontinent.world;

/** СГЕНЕРИРОВАНО tools/gen_world.py: пиксель карты, соответствующий блоку (0, 0). */
public final class ContinentMapMeta {{
    private ContinentMapMeta() {{}}
    public static final int ORIGIN_X = {origin[0]};
    public static final int ORIGIN_Z = {origin[1]};
    public static final int WIDTH = {W};
    public static final int HEIGHT = {H};
}}
""")

def bx(px): return int((px - origin[0]) * 32 + 16)
def bz(py): return int((py - origin[1]) * 32 + 16)
with open(os.path.join(JAVA, "world/ContinentLayoutData.java"), "w") as f:
    f.write("package com.soulcontinent.world;\n\n/** СГЕНЕРИРОВАНО tools/gen_world.py: города и леса зверей духа (в блоках). */\n")
    f.write("public final class ContinentLayoutData {\n    private ContinentLayoutData() {}\n\n")
    f.write("    public static final ContinentLayout.City[] CITIES = {\n")
    for i, (key, cxp, cyp, rad, style, base) in enumerate(CITIES):
        f.write(f'            new ContinentLayout.City({i}, "{key}", {bx(cxp)}, {bz(cyp)}, {rad}, ContinentLayout.Style.{style.upper()}, {base}),\n')
    f.write("    };\n\n    public static final ContinentLayout.Forest[] FORESTS = {\n")
    for key, fx, fy, fr, L, flav in FORESTS:
        f.write(f'            new ContinentLayout.Forest("{key}", {bx(fx)}, {bz(fy)}, {fr * 32}, {L}, "{flav}"),\n')
    f.write("    };\n\n")
    # Остров Бога Моря: центр масс острова
    iy, ix = np.nonzero(reg == R["sea_temple_isle"])
    icx, icy = float(ix.mean()), float(iy.mean())
    irad = int(math.sqrt(len(ix) / math.pi) * 32)
    f.write(f"    /** Остров Бога Моря: центр и радиус (блоки). */\n    public static final int SEA_ISLE_X = {bx(icx)}, SEA_ISLE_Z = {bz(icy)}, SEA_ISLE_R = {irad};\n\n")
    # Гробницы богов: по одной в глубине шести регионов
    f.write("    /** Гробницы богов: id бога, x, z. */\n    public static final String[] TOMB_GODS = {")
    tombs = []
    for gid, rname in (("sky_thunder", "thunder_peaks"), ("ice_empress", "frozen_north"), ("asura", "ash_valley"),
                       ("sun_king", "golden_sands"), ("poison_lord", "poison_marsh"), ("jade_sage", "jade_hills")):
        yy, xx = np.nonzero(reg == R[rname])
        if len(xx) == 0: continue
        mx, my = xx.mean(), yy.mean()
        k = int(np.argmin((xx - mx) ** 2 + (yy - my) ** 2))
        tombs.append((gid, bx(xx[k]), bz(yy[k])))
    f.write(", ".join(f'"{g}"' for g, _, _ in tombs) + "};\n")
    f.write("    public static final int[][] TOMB_POS = {" + ", ".join(f"{{{x}, {z}}}" for _, x, z in tombs) + "};\n}\n")

# ---------------------------------------------------------------- красивая карта для GUI
COL = {"abyssal_sea": (22, 44, 92), "eastern_sea": (40, 86, 150), "coast": (226, 210, 160), "river": (70, 130, 200),
       "imperial_plains": (130, 176, 84), "eastern_plains": (156, 186, 92), "sunset_woods": (196, 120, 60),
       "starbeast_forest_outer": (52, 120, 60), "starbeast_forest_inner": (34, 92, 54), "starbeast_forest_core": (40, 60, 90),
       "life_lake": (90, 220, 230), "thunder_peaks": (140, 136, 150), "frozen_north": (232, 240, 248), "ash_valley": (92, 72, 70),
       "holy_plateau": (236, 226, 200), "poison_marsh": (96, 110, 60), "sea_temple_isle": (110, 200, 120),
       "golden_sands": (226, 196, 110), "jade_hills": (90, 170, 130), "soul_city": (200, 180, 150),
       "sunset_depths": (170, 80, 40), "mist_forest": (70, 150, 140), "mist_depths": (40, 110, 110),
       "scarlet_forest": (170, 60, 60), "scarlet_depths": (120, 30, 40)}
S = 3
pretty = np.zeros((H, W, 3), np.float32)
for n, i in R.items():
    pretty[reg == i] = COL[n]
# Рельеф: освещение по градиенту высоты
gy, gx = np.gradient(hmap)
light = np.clip(1.0 - (gx * 0.025 + gy * 0.025), 0.7, 1.25)
landmask = ~((reg == R["eastern_sea"]) | (reg == R["abyssal_sea"]))
pretty[landmask] *= light[landmask][:, None]
pretty *= (0.92 + N2[..., None] * 0.16)
coast_line = landmask & ~(np.array(Image.fromarray((landmask * 255).astype(np.uint8)).filter(ImageFilter.MinFilter(3))) > 0)
pretty[coast_line] = pretty[coast_line] * 0.55
img = Image.fromarray(np.clip(pretty, 0, 255).astype(np.uint8), "RGB").resize((W * S, H * S), Image.BICUBIC)
d = ImageDraw.Draw(img, "RGBA")
rr = random.Random(5)
# Значки: деревья в лесах, горы на хребтах
for _ in range(2600):
    x, y = rr.randrange(W), rr.randrange(H)
    n = REGIONS[reg[y, x]]
    px_, py_ = x * S + 1, y * S + 1
    if n.startswith("starbeast") or n.startswith("sunset") or n.startswith("mist") or n.startswith("scarlet"):
        c = (20, 60, 30, 170) if n != "starbeast_forest_core" else (60, 40, 120, 190)
        if n.startswith("sunset"): c = (110, 50, 15, 180)
        if n.startswith("mist"): c = (20, 70, 70, 180)
        if n.startswith("scarlet"): c = (80, 10, 20, 180)
        d.polygon([(px_, py_ - 4), (px_ - 3, py_ + 2), (px_ + 3, py_ + 2)], fill=c)
    elif n == "thunder_peaks" and rr.random() < 0.5:
        d.polygon([(px_, py_ - 6), (px_ - 5, py_ + 3), (px_ + 5, py_ + 3)], fill=(90, 86, 100, 200))
        d.polygon([(px_, py_ - 6), (px_ - 2, py_ - 2), (px_ + 2, py_ - 2)], fill=(250, 250, 255, 220))
    elif n == "jade_hills" and rr.random() < 0.3:
        d.arc([px_ - 4, py_ - 3, px_ + 4, py_ + 3], 180, 360, fill=(40, 110, 80, 200), width=1)
# Города: стены-кольца и башни
cities = {c[0]: (c[1], c[2]) for c in CITIES}
for key, cxp, cyp, rad, style, base in CITIES:
    x, y = cxp * S, cyp * S
    rr_ = max(5, rad / 32 * S)
    d.ellipse([x - rr_, y - rr_, x + rr_, y + rr_], fill=(150, 120, 90, 255), outline=(70, 40, 20, 255), width=2)
    d.line([(x - rr_, y), (x + rr_, y)], fill=(220, 200, 160, 255), width=1)
    d.line([(x, y - rr_), (x, y + rr_)], fill=(220, 200, 160, 255), width=1)
    d.rectangle([x - 3, y - 3, x + 3, y + 3], fill=(190, 30, 30, 255), outline=(255, 230, 200, 255))
img = img.filter(ImageFilter.SMOOTH)
os.makedirs(os.path.join(ASSETS, "textures/gui"), exist_ok=True)
gui_w, gui_h = 512, int(512 * H / W)
img_gui = img.resize((gui_w, gui_h), Image.LANCZOS)
canvas = Image.new("RGB", (512, 512), (0, 0, 0))
canvas.paste(img_gui, (0, 0))
canvas.save(os.path.join(ASSETS, "textures/gui/continent_map.png"))
img.save(os.path.join(ROOT, "continent_map_preview.png"))

# Подписи для экрана карты (в пикселях текстуры 512)
def centroid(name):
    m = reg == R[name]
    yy, xx = np.nonzero(m)
    return float(xx.mean()), float(yy.mean())
labels = []
k = gui_w / W
for n, big in [("imperial_plains", True), ("eastern_plains", True), ("thunder_peaks", False), ("frozen_north", True),
               ("ash_valley", False), ("poison_marsh", False), ("sea_temple_isle", False), ("golden_sands", False),
               ("jade_hills", False), ("eastern_sea", True), ("life_lake", False)]:
    cx, cy = centroid(n)
    if n == "eastern_sea": cx, cy = 300, 60
    if n == "life_lake": cy += 7
    if n == "imperial_plains": cy -= 20
    labels.append((n, cx * k, cy * k, big))
for key, fx, fy, fr, L, flav in FORESTS:
    labels.append((key, fx * k, (fy - fr * 0.55) * k, key == "great_forest"))
for key, (cx, cy) in cities.items():
    labels.append((key, cx * k, cy * k - 12, False))
with open(os.path.join(JAVA, "client/MapLabels.java"), "w") as f:
    f.write("package com.soulcontinent.client;\n\n/** СГЕНЕРИРОВАНО tools/gen_world.py. */\npublic final class MapLabels {\n")
    f.write("    private MapLabels() {}\n    public record Label(String key, float x, float y, boolean big) {}\n")
    f.write(f"    public static final int WIDTH = {gui_w};\n    public static final int HEIGHT = {gui_h};\n")
    f.write("    public static final Label[] LABELS = {\n")
    for n, x, y, b in labels:
        f.write(f"            new Label(\"{n}\", {x:.1f}F, {y:.1f}F, {str(b).lower()}),\n")
    f.write("    };\n}\n")

# ---------------------------------------------------------------- биомы
STEPS = 11
GLOBAL = {
    1: ["minecraft:lake_lava_underground", "minecraft:lake_lava_surface"],
    2: ["minecraft:amethyst_geode", "minecraft:forest_rock"],
    3: ["minecraft:monster_room", "minecraft:monster_room_deep"],
    4: [f"{MOD}:city", f"{MOD}:temple_ruin", "minecraft:ice_spike", "minecraft:ice_patch"],
    6: ["minecraft:ore_dirt", "minecraft:ore_gravel", "minecraft:ore_granite_upper", "minecraft:ore_granite_lower",
        "minecraft:ore_diorite_upper", "minecraft:ore_diorite_lower", "minecraft:ore_andesite_upper", "minecraft:ore_andesite_lower",
        "minecraft:ore_tuff", "minecraft:ore_coal_upper", "minecraft:ore_coal_lower", "minecraft:ore_iron_upper",
        "minecraft:ore_iron_middle", "minecraft:ore_iron_small", "minecraft:ore_gold", "minecraft:ore_gold_lower",
        "minecraft:ore_redstone", "minecraft:ore_redstone_lower", "minecraft:ore_diamond", "minecraft:ore_diamond_large",
        "minecraft:ore_diamond_buried", "minecraft:ore_lapis", "minecraft:ore_lapis_buried", "minecraft:ore_copper",
        "minecraft:ore_emerald", "minecraft:disk_sand", "minecraft:disk_clay", "minecraft:disk_gravel"],
    7: ["minecraft:glow_lichen"],
    8: ["minecraft:spring_water", "minecraft:spring_lava"],
    9: ["minecraft:trees_plains", "minecraft:trees_birch_and_oak", "minecraft:dark_forest_vegetation", "minecraft:trees_jungle",
        "minecraft:trees_old_growth_spruce_taiga", "minecraft:trees_taiga", "minecraft:trees_snowy", "minecraft:trees_grove",
        "minecraft:trees_cherry", "minecraft:trees_savanna", "minecraft:trees_swamp", "minecraft:trees_mangrove",
        "minecraft:trees_meadow", "minecraft:bamboo", "minecraft:bamboo_vegetation",
        "minecraft:flower_plains", "minecraft:flower_default", "minecraft:flower_forest_flowers", "minecraft:flower_cherry",
        "minecraft:flower_meadow", "minecraft:forest_flowers",
        "minecraft:patch_grass_plain", "minecraft:patch_grass_forest", "minecraft:patch_grass_jungle", "minecraft:patch_tall_grass",
        "minecraft:patch_tall_grass_2", "minecraft:patch_large_fern", "minecraft:patch_dead_bush", "minecraft:patch_dead_bush_2",
        "minecraft:patch_cactus_desert", "minecraft:patch_sugar_cane", "minecraft:patch_sugar_cane_swamp", "minecraft:patch_pumpkin",
        "minecraft:patch_berry_common", "minecraft:patch_melon", "minecraft:patch_waterlily", "minecraft:vines",
        "minecraft:brown_mushroom_normal", "minecraft:red_mushroom_normal", "minecraft:brown_mushroom_swamp",
        "minecraft:seagrass_normal", "minecraft:seagrass_deep", "minecraft:seagrass_swamp", "minecraft:kelp_cold",
        "minecraft:kelp_warm", "minecraft:warm_ocean_vegetation", "minecraft:sea_pickle",
        f"{MOD}:herbs_moon_orchid", f"{MOD}:herbs_blood_ginseng", f"{MOD}:herbs_ice_lotus", f"{MOD}:herbs_flame_lily",
        f"{MOD}:herbs_moon_orchid_rare", f"{MOD}:herbs_sky_peony", f"{MOD}:herbs_ghost_mushroom", f"{MOD}:herbs_snow_chrysanthemum",
        f"{MOD}:herbs_sun_grass", f"{MOD}:spirit_tree_azure", f"{MOD}:spirit_tree_violet", f"{MOD}:spirit_tree_gold",
        f"{MOD}:spirit_tree_crimson", f"{MOD}:spirit_tree_giant", f"{MOD}:spirit_grass_patch"],
    10: ["minecraft:freeze_top_layer"],
}
COMMON_UNDER = {1: GLOBAL[1], 2: ["minecraft:amethyst_geode"], 3: GLOBAL[3], 4: [f"{MOD}:city"],
                6: [f for f in GLOBAL[6] if f not in ("minecraft:ore_emerald",)], 7: GLOBAL[7], 8: GLOBAL[8], 10: GLOBAL[10]}

def feats(extra):
    """extra: {step: [features]} поверх общих подземных."""
    out = []
    for s in range(STEPS):
        want = set(COMMON_UNDER.get(s, [])) | set(extra.get(s, []))
        out.append([f for f in GLOBAL.get(s, []) if f in want])
        for f in want:
            assert f in GLOBAL.get(s, []), (s, f)
    return out

def spawn(t, w, mn=1, mx=2):
    return {"type": t if ":" in t else f"{MOD}:{t}", "weight": w, "minCount": mn, "maxCount": mx}

PASSIVE_PLAINS = [spawn("minecraft:sheep", 12, 2, 4), spawn("minecraft:pig", 10, 2, 4), spawn("minecraft:chicken", 10, 2, 4),
                  spawn("minecraft:cow", 8, 2, 4), spawn("minecraft:horse", 5, 2, 4)]
PASSIVE_FOREST = [spawn("minecraft:rabbit", 6, 2, 3), spawn("minecraft:fox", 4, 1, 2)]

def biome(name, temp, down, sky, fog, water, water_fog, grass=None, foliage=None, precip=True, extra=None,
          monsters=(), creatures=(), water_creatures=(), ambient=(), particle=None, carvers=True, music=None):
    eff = {"sky_color": sky, "fog_color": fog, "water_color": water, "water_fog_color": water_fog,
           "mood_sound": {"sound": "minecraft:ambient.cave", "tick_delay": 6000, "block_search_extent": 8, "offset": 2.0}}
    if grass is not None: eff["grass_color"] = grass
    if foliage is not None: eff["foliage_color"] = foliage
    if particle: eff["particle"] = particle
    b = {"has_precipitation": precip, "temperature": temp, "downfall": down, "effects": eff,
         "spawners": {"monster": list(monsters), "creature": list(creatures), "ambient": list(ambient),
                      "underground_water_creature": [], "water_creature": list(water_creatures),
                      "water_ambient": [], "misc": [], "axolotls": []},
         "spawn_costs": {},
         "carvers": {"air": ["minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon"] if carvers else []},
         "features": feats(extra or {})}
    wjson(os.path.join(DATA, f"worldgen/biome/{name}.json"), b)

FISH = [spawn("minecraft:cod", 10, 3, 6), spawn("minecraft:squid", 4, 1, 3)]
BAT = [spawn("minecraft:bat", 10, 8, 8)]
def B(*pairs):  # звери духа: ("вид", вес, мин, макс)
    return [spawn(p[0], p[1], p[2] if len(p) > 2 else 1, p[3] if len(p) > 3 else 2) for p in pairs]
SPORES = lambda pr: {"options": {"type": "minecraft:spore_blossom_air"}, "probability": pr}

biome("abyssal_sea", 0.5, 0.5, 0x6080C8, 0x9AB0D8, 0x1E4AA8, 0x0A1E44, extra={9: ["minecraft:seagrass_deep", "minecraft:kelp_cold"]},
      water_creatures=FISH + [spawn("minecraft:dolphin", 2, 1, 2)],
      monsters=B(("deep_whale", 3, 1, 1), ("kraken", 3, 1, 1), ("blood_shark", 8, 1, 3), ("abyss_ray", 5, 1, 2), ("lantern_jelly", 6, 2, 4)))
biome("eastern_sea", 0.7, 0.5, 0x70A0E0, 0xB0C8E8, 0x3D7FD6, 0x123A6A, extra={9: ["minecraft:seagrass_normal", "minecraft:kelp_warm", "minecraft:sea_pickle"]},
      water_creatures=FISH + [spawn("minecraft:tropical_fish", 8, 4, 8), spawn("minecraft:dolphin", 2, 1, 2)],
      monsters=B(("blood_shark", 6, 1, 2), ("spirit_seahorse", 8, 2, 4), ("lantern_jelly", 6, 2, 4), ("abyss_ray", 4, 1, 2), ("sea_crab", 3, 1, 1), ("golden_koi", 4, 2, 3)))
biome("coast", 0.8, 0.4, 0x78A8FF, 0xC0D8FF, 0x44AFF5, 0x062A55, extra={9: ["minecraft:patch_sugar_cane"]},
      creatures=[spawn("minecraft:turtle", 4, 2, 4)], monsters=B(("stone_turtle", 3, 1, 1), ("sea_crab", 3, 1, 1), ("armored_pangolin", 2, 1, 1)))
biome("river", 0.6, 0.5, 0x78A8FF, 0xC0D8FF, 0x3F76E4, 0x050533, extra={9: ["minecraft:seagrass_normal", "minecraft:patch_sugar_cane"]},
      water_creatures=[spawn("minecraft:salmon", 5, 1, 5), spawn("minecraft:squid", 2, 1, 4)],
      monsters=B(("golden_koi", 8, 2, 4), ("spirit_seahorse", 3, 1, 2)))
biome("imperial_plains", 0.8, 0.4, 0x78A8FF, 0xC0D8FF, 0x3F76E4, 0x050533, grass=0x8DC860, foliage=0x77AB2F,
      extra={9: ["minecraft:trees_plains", "minecraft:flower_plains", "minecraft:patch_grass_plain", "minecraft:patch_tall_grass_2", "minecraft:patch_pumpkin", "minecraft:patch_sugar_cane", f"{MOD}:herbs_sun_grass"]},
      monsters=B(("moon_rabbit", 6, 1, 3), ("moon_wolf", 1, 1, 2), ("wind_hawk", 2, 1, 2), ("armored_pangolin", 1, 1, 1)), creatures=PASSIVE_PLAINS, ambient=BAT)
biome("eastern_plains", 0.9, 0.5, 0x7AB0FF, 0xC8DCFF, 0x3F86E4, 0x050533, grass=0x9ED16A, foliage=0x7FB838,
      extra={9: ["minecraft:trees_meadow", "minecraft:trees_cherry", "minecraft:flower_meadow", "minecraft:flower_cherry", "minecraft:patch_grass_plain", "minecraft:patch_tall_grass_2", "minecraft:patch_melon", f"{MOD}:herbs_sun_grass"]},
      monsters=B(("moon_rabbit", 6, 1, 3), ("iron_boar", 1, 1, 1), ("wind_hawk", 2, 1, 2)), creatures=PASSIVE_PLAINS, ambient=BAT)
biome("soul_city", 0.8, 0.4, 0x7EB0FF, 0xC8DCFF, 0x3F76E4, 0x050533, grass=0x8DC860, foliage=0x77AB2F, extra={}, carvers=False)

def forest(name, sky, fog, water, grass, foliage, depth, beasts, trees, herbs, particle=None, temp=0.75):
    veg = list(trees) + list(herbs) + [f"{MOD}:spirit_grass_patch", "minecraft:patch_grass_forest", "minecraft:patch_large_fern",
                                       "minecraft:brown_mushroom_normal"]
    if depth >= 1: veg += ["minecraft:vines"]
    biome(name, temp, 0.85, sky, fog, water, 0x05203A, grass=grass, foliage=foliage, extra={9: veg, 2: ["minecraft:forest_rock"]},
          monsters=beasts, creatures=PASSIVE_FOREST if depth == 0 else [], ambient=BAT, particle=particle)

GREAT_EDGE = B(("moon_rabbit", 8, 2, 3), ("moon_wolf", 10, 2, 3), ("mist_deer", 6, 1, 2), ("iron_boar", 6, 1, 2), ("jade_serpent", 5), ("ghost_spider", 4), ("nether_cat", 3, 1, 1), ("ghost_bat", 4, 2, 3), ("armored_pangolin", 3))
GREAT_MID = B(("moon_wolf", 8, 2, 3), ("flame_tiger", 6, 1, 1), ("shadow_leopard", 5, 1, 1), ("spirit_fox", 5, 1, 1), ("jade_serpent", 6),
              ("ghost_spider", 5), ("thunder_bear", 5, 1, 1), ("rock_bull", 4), ("mountain_ape", 4, 1, 1), ("abyss_centipede", 3, 1, 1), ("storm_eagle", 3, 1, 1),
              ("white_tiger", 4, 1, 1), ("nether_cat", 4, 1, 1), ("mandala_serpent", 4, 1, 1), ("face_spider", 3, 1, 1), ("crystal_unicorn", 2, 1, 1), ("terror_bear", 3, 1, 1))
GREAT_CORE = B(("flame_tiger", 6, 1, 1), ("thunder_bear", 6, 1, 1), ("blaze_lion", 5, 1, 1), ("crystal_rhino", 5, 1, 1), ("mountain_ape", 6, 1, 1),
               ("spirit_fox", 5, 1, 1), ("jade_serpent", 5, 1, 1), ("abyss_centipede", 4, 1, 1), ("storm_eagle", 4, 1, 1), ("flame_crane", 3, 1, 1),
               ("titan_ape", 3, 1, 1), ("sky_python", 3, 1, 1), ("azure_dragon", 3, 1, 1), ("golden_dragon", 1, 1, 1), ("silver_dragon", 1, 1, 1),
               ("bone_dragon", 2, 1, 1), ("white_tiger", 4, 1, 1), ("terror_bear", 4, 1, 1), ("crystal_unicorn", 3, 1, 1), ("dark_phoenix", 1, 1, 1))
forest("starbeast_forest_outer", 0x6C9CE8, 0xA8C0E0, 0x3A70D0, 0x5DA845, 0x4A9A30, 0, GREAT_EDGE,
       ["minecraft:trees_birch_and_oak", "minecraft:dark_forest_vegetation", f"{MOD}:spirit_tree_azure"], [f"{MOD}:herbs_moon_orchid_rare", f"{MOD}:herbs_sky_peony"])
forest("starbeast_forest_inner", 0x5A84D0, 0x8FA8D0, 0x3366C8, 0x3F8F48, 0x2F7F38, 1, GREAT_MID,
       ["minecraft:dark_forest_vegetation", "minecraft:trees_old_growth_spruce_taiga", f"{MOD}:spirit_tree_azure", f"{MOD}:spirit_tree_violet"],
       [f"{MOD}:herbs_moon_orchid", f"{MOD}:herbs_blood_ginseng", f"{MOD}:herbs_ghost_mushroom"], SPORES(0.006))
forest("starbeast_forest_core", 0x4A5CB8, 0x6E70B8, 0x40C8D0, 0x2E8070, 0x2A6A78, 2, GREAT_CORE,
       ["minecraft:trees_jungle", f"{MOD}:spirit_tree_giant", f"{MOD}:spirit_tree_violet"],
       [f"{MOD}:herbs_moon_orchid", f"{MOD}:herbs_blood_ginseng", f"{MOD}:herbs_ice_lotus", f"{MOD}:herbs_ghost_mushroom"], SPORES(0.02))
biome("life_lake", 0.8, 0.95, 0x4A5CB8, 0x6E70B8, 0x5CF0E8, 0x1A6A70, grass=0x2E8070, foliage=0x2A6A78,
      extra={9: ["minecraft:patch_waterlily", "minecraft:seagrass_normal", f"{MOD}:herbs_ice_lotus"]},
      monsters=B(("jade_serpent", 4, 1, 1), ("golden_koi", 8, 2, 4), ("sky_python", 1, 1, 1)), water_creatures=[spawn("minecraft:glow_squid", 8, 2, 4)],
      particle={"options": {"type": "minecraft:glow"}, "probability": 0.01})
SUNSET = B(("moon_rabbit", 8, 2, 4), ("moon_wolf", 10, 2, 3), ("iron_boar", 6, 1, 2), ("ghost_spider", 4, 1, 1), ("jade_serpent", 4), ("mist_deer", 4))
forest("sunset_woods", 0xFFB080, 0xFFC8A0, 0x3F76E4, 0xC0A040, 0xD87828, 0, SUNSET,
       ["minecraft:trees_birch_and_oak", f"{MOD}:spirit_tree_gold"], [f"{MOD}:herbs_moon_orchid_rare", f"{MOD}:herbs_sun_grass"])
forest("sunset_depths", 0xF09060, 0xE8A880, 0x3F76E4, 0xB08030, 0xC86020, 1,
       SUNSET + B(("flame_tiger", 4, 1, 1), ("shadow_leopard", 3, 1, 1), ("thunder_bear", 3, 1, 1), ("white_tiger", 2, 1, 1), ("mandala_serpent", 3, 1, 1)),
       ["minecraft:dark_forest_vegetation", f"{MOD}:spirit_tree_gold"], [f"{MOD}:herbs_moon_orchid", f"{MOD}:herbs_flame_lily"], SPORES(0.004))
MIST = B(("mist_deer", 10, 1, 3), ("spirit_fox", 6, 1, 1), ("jade_serpent", 6), ("moon_wolf", 5, 2, 3), ("storm_eagle", 3, 1, 1), ("moon_rabbit", 6, 2, 3))
forest("mist_forest", 0x8CC8D0, 0xC0E0E0, 0x40A0B0, 0x6CC890, 0x58B070, 0, MIST,
       ["minecraft:bamboo", "minecraft:trees_cherry", f"{MOD}:spirit_tree_azure"], [f"{MOD}:herbs_sky_peony", f"{MOD}:herbs_moon_orchid_rare"],
       {"options": {"type": "minecraft:white_ash"}, "probability": 0.01})
forest("mist_depths", 0x6AA8B8, 0xA0C8D0, 0x3090A0, 0x4CB080, 0x3C9860, 1,
       MIST + B(("crystal_rhino", 3, 1, 1), ("abyss_centipede", 3, 1, 1), ("mountain_ape", 3, 1, 1), ("crystal_unicorn", 3, 1, 1), ("azure_dragon", 1, 1, 1)),
       ["minecraft:bamboo", f"{MOD}:spirit_tree_azure", f"{MOD}:spirit_tree_violet"], [f"{MOD}:herbs_sky_peony", f"{MOD}:herbs_blood_ginseng"],
       {"options": {"type": "minecraft:white_ash"}, "probability": 0.03})
SCARLET = B(("blood_scorpion", 6, 1, 1), ("ghost_spider", 6, 1, 2), ("shadow_leopard", 4, 1, 1), ("moon_rabbit", 4, 1, 2), ("iron_boar", 5))
forest("scarlet_forest", 0xD08080, 0xE0A0A0, 0x6A70D0, 0xA05040, 0xB03030, 0, SCARLET,
       [f"{MOD}:spirit_tree_crimson", "minecraft:trees_birch_and_oak"], [f"{MOD}:herbs_flame_lily"])
forest("scarlet_depths", 0xA04050, 0xB86070, 0x5050A0, 0x803030, 0x902020, 1, SCARLET + B(("blaze_lion", 3, 1, 1), ("flame_crane", 3, 1, 1), ("face_spider", 4, 1, 1), ("lava_lizard", 4, 1, 2), ("fire_phoenix", 1, 1, 1), ("bone_dragon", 1, 1, 1)),
       [f"{MOD}:spirit_tree_crimson"], [f"{MOD}:herbs_flame_lily", f"{MOD}:herbs_blood_ginseng"], {"options": {"type": "minecraft:crimson_spore"}, "probability": 0.02})
biome("thunder_peaks", 0.2, 0.4, 0x8AA0C8, 0xB8C4D8, 0x3F76E4, 0x050533, grass=0x7AA060, foliage=0x5E8E40,
      extra={6: ["minecraft:ore_emerald"], 9: ["minecraft:trees_grove", "minecraft:patch_grass_plain", f"{MOD}:herbs_snow_chrysanthemum"], 4: ["minecraft:ice_spike"]},
      monsters=B(("rock_bull", 8, 1, 2), ("thunder_bear", 5, 1, 1), ("mountain_ape", 5, 1, 1), ("storm_eagle", 5, 1, 1), ("crystal_rhino", 3, 1, 1), ("azure_dragon", 1, 1, 1), ("wind_hawk", 4, 1, 2)),
      creatures=[spawn("minecraft:goat", 6, 1, 3)])
biome("frozen_north", -0.5, 0.5, 0x9AB4E0, 0xD8E4F4, 0x3938C9, 0x050533,
      extra={9: ["minecraft:trees_snowy", "minecraft:trees_taiga", f"{MOD}:herbs_snow_chrysanthemum", f"{MOD}:herbs_ice_lotus"], 4: ["minecraft:ice_spike", "minecraft:ice_patch"]},
      monsters=B(("moon_wolf", 8, 2, 4), ("thunder_bear", 6, 1, 1), ("frost_owl", 6, 1, 1), ("crystal_rhino", 3, 1, 1), ("ice_bear", 6, 1, 1), ("ice_scorpion", 4, 1, 1), ("ice_phoenix", 1, 1, 1)),
      creatures=[spawn("minecraft:polar_bear", 2, 1, 2), spawn("minecraft:rabbit", 4, 2, 3)])
biome("ash_valley", 1.2, 0.0, 0x8A6A60, 0x9A7A70, 0x6A5A50, 0x201810, grass=0x7A6A40, foliage=0x5A4A2A, precip=False,
      extra={9: ["minecraft:trees_savanna", "minecraft:patch_dead_bush_2", f"{MOD}:herbs_flame_lily"], 2: ["minecraft:forest_rock"]},
      monsters=B(("ghost_spider", 8, 1, 2), ("blood_scorpion", 7, 1, 1), ("blaze_lion", 4, 1, 1), ("abyss_centipede", 4, 1, 1), ("lava_lizard", 6, 1, 2), ("golden_centipede", 3, 1, 1), ("fire_phoenix", 1, 1, 1), ("ghost_bat", 4, 2, 3)),
      particle={"options": {"type": "minecraft:white_ash"}, "probability": 0.06})
biome("holy_plateau", 0.7, 0.3, 0x88B8FF, 0xF0F0FF, 0x5EA0F0, 0x102050, grass=0xA8D878, foliage=0x90C060,
      extra={4: [f"{MOD}:temple_ruin"], 9: ["minecraft:flower_meadow", "minecraft:patch_grass_plain", "minecraft:trees_cherry", f"{MOD}:herbs_sky_peony"]},
      creatures=PASSIVE_PLAINS[:3], ambient=BAT, monsters=B(("moon_rabbit", 5, 1, 2), ("mist_deer", 3, 1, 2), ("crystal_unicorn", 1, 1, 1)))
biome("poison_marsh", 0.8, 0.9, 0x6A8A60, 0x7A9A70, 0x5A8030, 0x203010, grass=0x6A7A30, foliage=0x5A6A20,
      extra={9: ["minecraft:trees_mangrove", "minecraft:trees_swamp", "minecraft:patch_waterlily", "minecraft:seagrass_swamp", "minecraft:patch_sugar_cane_swamp", "minecraft:brown_mushroom_swamp", "minecraft:vines", f"{MOD}:herbs_blood_ginseng", f"{MOD}:herbs_ghost_mushroom"]},
      monsters=B(("jade_serpent", 10, 1, 2), ("abyss_centipede", 6, 1, 1), ("ghost_spider", 5, 1, 2), ("stone_turtle", 3, 1, 1), ("mandala_serpent", 5, 1, 1), ("golden_centipede", 3, 1, 1), ("ghost_bat", 4, 2, 3)), creatures=[spawn("minecraft:frog", 8, 2, 5)])
biome("sea_temple_isle", 0.95, 0.9, 0x60C0FF, 0xB0E8FF, 0x30C8E0, 0x0A4060, grass=0x50D060, foliage=0x40C040,
      extra={4: [f"{MOD}:temple_ruin"], 9: ["minecraft:trees_jungle", "minecraft:bamboo_vegetation", "minecraft:patch_grass_jungle", "minecraft:patch_melon", f"{MOD}:herbs_ice_lotus", f"{MOD}:spirit_tree_azure"]},
      monsters=B(("jade_serpent", 6, 1, 2), ("stone_turtle", 5, 1, 1), ("flame_crane", 3, 1, 1), ("sea_crab", 4, 1, 1), ("spirit_seahorse", 4, 2, 3), ("golden_koi", 4, 2, 3)), creatures=[spawn("minecraft:parrot", 6, 1, 2)])
biome("golden_sands", 1.6, 0.0, 0xF0D090, 0xF8E8C0, 0x40B0C0, 0x103040, grass=0xBFB755, foliage=0xAEA42A, precip=False,
      extra={9: ["minecraft:patch_cactus_desert", "minecraft:patch_dead_bush_2", f"{MOD}:herbs_flame_lily", f"{MOD}:herbs_sun_grass"]},
      monsters=B(("blood_scorpion", 7, 1, 1), ("flame_tiger", 4, 1, 1), ("blaze_lion", 3, 1, 1), ("lava_lizard", 4, 1, 2), ("golden_centipede", 3, 1, 1), ("armored_pangolin", 3, 1, 1)), creatures=[spawn("minecraft:camel", 2, 1, 1)])
biome("jade_hills", 0.75, 0.8, 0x78B8E8, 0xC0E0F0, 0x40A0B0, 0x0A3040, grass=0x6CC890, foliage=0x58B070,
      extra={9: ["minecraft:bamboo", "minecraft:trees_cherry", "minecraft:flower_cherry", "minecraft:patch_grass_jungle", f"{MOD}:herbs_moon_orchid_rare", f"{MOD}:herbs_sky_peony"], 6: ["minecraft:ore_emerald"]},
      monsters=B(("mist_deer", 5, 1, 2), ("rock_bull", 5, 1, 2), ("spirit_fox", 3, 1, 1), ("moon_rabbit", 5, 2, 3), ("crystal_unicorn", 2, 1, 1), ("wind_hawk", 3, 1, 2)), creatures=[spawn("minecraft:panda", 3, 1, 2)])

# ---------------------------------------------------------------- фичи
def placed(name, feature, placement):
    wjson(os.path.join(DATA, f"worldgen/placed_feature/{name}.json"), {"feature": feature, "placement": placement})

def configured(name, obj):
    wjson(os.path.join(DATA, f"worldgen/configured_feature/{name}.json"), obj)

configured("awakening_shrine", {"type": f"{MOD}:awakening_shrine", "config": {}})
configured("temple_ruin", {"type": f"{MOD}:temple_ruin", "config": {}})
SURF = [{"type": "minecraft:in_square"}, {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}, {"type": "minecraft:biome"}]
placed("awakening_shrine", f"{MOD}:awakening_shrine", [{"type": "minecraft:rarity_filter", "chance": 70}] + SURF)
placed("temple_ruin", f"{MOD}:temple_ruin", [{"type": "minecraft:rarity_filter", "chance": 160}] + SURF)
configured("city", {"type": f"{MOD}:city", "config": {}})
placed("city", f"{MOD}:city", [])
for tree, ch in [("azure", 2), ("violet", 2), ("gold", 2), ("crimson", 2), ("giant", 1)]:
    configured(f"spirit_tree_{tree}", {"type": f"{MOD}:spirit_tree_{tree}", "config": {}})
    placed(f"spirit_tree_{tree}", f"{MOD}:spirit_tree_{tree}", [{"type": "minecraft:count", "count": ch}, {"type": "minecraft:in_square"},
        {"type": "minecraft:heightmap", "heightmap": "OCEAN_FLOOR"}, {"type": "minecraft:biome"}])
configured("spirit_grass_patch", {"type": "minecraft:random_patch", "config": {"tries": 24, "xz_spread": 7, "y_spread": 3,
    "feature": {"feature": {"type": "minecraft:simple_block", "config": {"to_place": {"type": "minecraft:simple_state_provider", "state": {"Name": f"{MOD}:spirit_grass"}}}},
                "placement": [{"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"}}]}}})
placed("spirit_grass_patch", f"{MOD}:spirit_grass_patch", [{"type": "minecraft:count", "count": 2}, {"type": "minecraft:in_square"},
    {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING"}, {"type": "minecraft:biome"}])
for herb, ground in [("moon_orchid", None), ("blood_ginseng", None), ("ice_lotus", None), ("flame_lily", None),
                     ("sky_peony", None), ("ghost_mushroom", None), ("snow_chrysanthemum", None), ("sun_grass", None)]:
    configured(f"herbs_{herb}", {"type": "minecraft:random_patch", "config": {"tries": 12, "xz_spread": 6, "y_spread": 2,
        "feature": {"feature": {"type": "minecraft:simple_block", "config": {"to_place": {"type": "minecraft:simple_state_provider", "state": {"Name": f"{MOD}:{herb}"}}}},
                    "placement": [{"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"}}]}}})
    placed(f"herbs_{herb}", f"{MOD}:herbs_{herb}", [{"type": "minecraft:rarity_filter", "chance": 6 if herb != "ice_lotus" else 14}] + [
        {"type": "minecraft:in_square"}, {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING"}, {"type": "minecraft:biome"}])
placed("herbs_moon_orchid_rare", f"{MOD}:herbs_moon_orchid", [{"type": "minecraft:rarity_filter", "chance": 24},
        {"type": "minecraft:in_square"}, {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING"}, {"type": "minecraft:biome"}])

# ---------------------------------------------------------------- noise settings + surface rules
def block(name, props=None):
    s = {"Name": name}
    if props: s["Properties"] = props
    return {"type": "minecraft:block", "result_state": s}

def cond(c, then):
    return {"type": "minecraft:condition", "if_true": c, "then_run": then}

def seq(*a):
    return {"type": "minecraft:sequence", "sequence": list(a)}

def biomes(*names):
    return {"type": "minecraft:biome", "biome_is": [f"{MOD}:{n}" for n in names]}

FLOOR = {"type": "minecraft:stone_depth", "offset": 0, "surface_type": "floor", "add_surface_depth": False, "secondary_depth_range": 0}
UNDER = {"type": "minecraft:stone_depth", "offset": 0, "surface_type": "floor", "add_surface_depth": True, "secondary_depth_range": 0}
DEEP_UNDER = {"type": "minecraft:stone_depth", "offset": 0, "surface_type": "floor", "add_surface_depth": True, "secondary_depth_range": 6}
DRY = {"type": "minecraft:water", "offset": -1, "surface_depth_multiplier": 0, "add_stone_depth": False}
def y_above(y): return {"type": "minecraft:y_above", "anchor": {"absolute": y}, "surface_depth_multiplier": 0, "add_stone_depth": False}
def noise_t(lo, hi): return {"type": "minecraft:noise_threshold", "noise": "minecraft:surface", "min_threshold": lo, "max_threshold": hi}
STEEP = {"type": "minecraft:steep"}
NOT = lambda c: {"type": "minecraft:not", "invert": c}

GRASS = block("minecraft:grass_block", {"snowy": "false"})
DIRT = block("minecraft:dirt")
SAND = block("minecraft:sand")
SANDSTONE = block("minecraft:sandstone")
STONE = block("minecraft:stone")

def grassy(top=GRASS, under=DIRT, wet=DIRT):
    return seq(cond(FLOOR, seq(cond(DRY, top), wet)), cond(UNDER, under))

surface = seq(
    cond({"type": "minecraft:vertical_gradient", "random_name": "minecraft:bedrock_floor", "true_at_and_below": {"above_bottom": 0}, "false_at_and_above": {"above_bottom": 5}}, block("minecraft:bedrock")),
    cond({"type": "minecraft:above_preliminary_surface"}, seq(
        cond(biomes("abyssal_sea", "eastern_sea"), seq(cond(FLOOR, block("minecraft:gravel")), cond(UNDER, block("minecraft:gravel")))),
        cond(biomes("coast", "golden_sands"), seq(cond(FLOOR, SAND), cond(UNDER, SAND), cond(DEEP_UNDER, SANDSTONE))),
        cond(biomes("river", "life_lake"), seq(cond(FLOOR, seq(cond(DRY, GRASS), block("minecraft:clay") if False else SAND)), cond(UNDER, DIRT))),
        cond(biomes("frozen_north"), seq(cond(FLOOR, seq(cond(STEEP, block("minecraft:packed_ice")), cond(DRY, block("minecraft:snow_block")), block("minecraft:gravel"))), cond(UNDER, DIRT))),
        cond(biomes("thunder_peaks"), seq(
            cond(FLOOR, seq(cond(y_above(178), block("minecraft:snow_block")), cond(STEEP, STONE),
                            cond(y_above(140), seq(cond(noise_t(-0.2, 0.3), block("minecraft:gravel")), STONE)),
                            cond(DRY, GRASS), DIRT)),
            cond(UNDER, seq(cond(y_above(140), STONE), DIRT)))),
        cond(biomes("jade_hills"), seq(cond(FLOOR, seq(cond(STEEP, block("minecraft:mossy_cobblestone")), cond(DRY, GRASS), DIRT)), cond(UNDER, DIRT))),
        cond(biomes("holy_plateau"), seq(cond(FLOOR, seq(cond(STEEP, block("minecraft:calcite")), cond(DRY, GRASS), DIRT)), cond(UNDER, seq(cond(STEEP, block("minecraft:calcite")), DIRT)))),
        cond(biomes("ash_valley"), seq(cond(FLOOR, seq(cond(noise_t(0.15, 2.0), block("minecraft:coarse_dirt")), cond(noise_t(-0.4, -0.1), block("minecraft:tuff")), cond(DRY, block("minecraft:podzol", {"snowy": "false"})), DIRT)), cond(UNDER, DIRT))),
        cond(biomes("poison_marsh"), seq(cond(FLOOR, seq(cond(noise_t(0.0, 2.0), block("minecraft:mud")), cond(DRY, GRASS), block("minecraft:mud"))), cond(UNDER, block("minecraft:mud")))),
        cond(biomes("starbeast_forest_core", "starbeast_forest_inner"), seq(cond(FLOOR, seq(cond(noise_t(0.3, 2.0), block("minecraft:moss_block")), cond(noise_t(-2.0, -0.5), block("minecraft:podzol", {"snowy": "false"})), cond(DRY, GRASS), DIRT)), cond(UNDER, DIRT))),
        cond(biomes("soul_city"), seq(cond(FLOOR, seq(cond(DRY, GRASS), DIRT)), cond(UNDER, DIRT))),
        cond(biomes("mist_forest", "mist_depths"), seq(cond(FLOOR, seq(cond(STEEP, block("minecraft:mossy_cobblestone")), cond(noise_t(0.4, 2.0), block("minecraft:moss_block")), cond(DRY, GRASS), DIRT)), cond(UNDER, DIRT))),
        cond(biomes("scarlet_forest", "scarlet_depths"), seq(cond(FLOOR, seq(cond(noise_t(0.3, 2.0), block("minecraft:crimson_nylium")), cond(noise_t(-2.0, -0.6), block("minecraft:podzol", {"snowy": "false"})), cond(DRY, GRASS), DIRT)), cond(UNDER, seq(cond(noise_t(0.3, 2.0), block("minecraft:netherrack")), DIRT)))),
        cond(biomes("sunset_woods", "sunset_depths", "starbeast_forest_outer"), seq(cond(FLOOR, seq(cond(noise_t(0.6, 2.0), block("minecraft:coarse_dirt")), cond(DRY, GRASS), DIRT)), cond(UNDER, DIRT))),
        grassy()
    )),
    cond({"type": "minecraft:vertical_gradient", "random_name": "minecraft:deepslate", "true_at_and_below": {"absolute": 0}, "false_at_and_above": {"absolute": 8}},
         block("minecraft:deepslate", {"axis": "y"}))
)

TERRAIN = {"type": f"{MOD}:terrain"}
noise_settings = {
    "sea_level": 63, "disable_mob_generation": False, "aquifers_enabled": False, "ore_veins_enabled": True,
    "legacy_random_source": False,
    "default_block": {"Name": "minecraft:stone"},
    "default_fluid": {"Name": "minecraft:water", "Properties": {"level": "0"}},
    "noise": {"min_y": -64, "height": 384, "size_horizontal": 1, "size_vertical": 2},
    "noise_router": {
        "barrier": 0.0, "fluid_level_floodedness": 0.0, "fluid_level_spread": 0.0, "lava": 0.0,
        "temperature": 0.0, "vegetation": 0.0, "continents": 0.0, "erosion": 0.0, "depth": 0.0, "ridges": 0.0,
        "initial_density_without_jaggedness": TERRAIN,
        "final_density": {"type": "minecraft:interpolated", "argument": TERRAIN},
        "vein_toggle": 0.0, "vein_ridged": 0.0, "vein_gap": 0.0
    },
    "spawn_target": [{"temperature": [-1.0, 1.0], "humidity": [-1.0, 1.0], "continentalness": [-1.0, 1.0], "erosion": [-1.0, 1.0],
                      "depth": 0.0, "weirdness": [-1.0, 1.0], "offset": 0.0}],
    "surface_rule": surface
}
wjson(os.path.join(DATA, "worldgen/noise_settings/continent.json"), noise_settings)

GEN = {"type": "minecraft:noise", "biome_source": {"type": f"{MOD}:continent"}, "settings": f"{MOD}:continent"}
PRESET = {"dimensions": {
    "minecraft:overworld": {"type": "minecraft:overworld", "generator": GEN},
    "minecraft:the_nether": {"type": "minecraft:the_nether", "generator": {"type": "minecraft:noise", "biome_source": {"type": "minecraft:multi_noise", "preset": "minecraft:nether"}, "settings": "minecraft:nether"}},
    "minecraft:the_end": {"type": "minecraft:the_end", "generator": {"type": "minecraft:noise", "biome_source": {"type": "minecraft:the_end"}, "settings": "minecraft:end"}}}}
# Заменяем ванильный пресет «По умолчанию»: новый мир сразу является Континентом Душ
wjson(os.path.join(RES, "data/minecraft/worldgen/world_preset/normal.json"), PRESET)
# Ванильные «большие биомы» и «увеличенные» тоже ведут на континент, чтобы не создать обычный мир случайно
wjson(os.path.join(RES, "data/minecraft/worldgen/world_preset/large_biomes.json"), PRESET)
wjson(os.path.join(RES, "data/minecraft/worldgen/world_preset/amplified.json"), PRESET)

print("world ok; land px:", int((land | island).sum()))
