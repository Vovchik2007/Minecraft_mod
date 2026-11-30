"""
Высококачественные текстуры эффектов (v5): мягкие градиенты, сглаживание (рендер в 4x и уменьшение),
свечение-ореол. Перезаписывает старые маленькие текстуры эффектов и частиц. Запускать последним.
"""
import math, os, random
from PIL import Image, ImageDraw, ImageFilter, ImageChops
import numpy as np

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FX = os.path.join(ROOT, "src/main/resources/assets/soulcontinent/textures/effect")
PT = os.path.join(ROOT, "src/main/resources/assets/soulcontinent/textures/particle")
rnd = random.Random(1234)

def save(arr_or_img, path):
    if isinstance(arr_or_img, np.ndarray):
        a = np.clip(arr_or_img, 0, 1)
        img = Image.fromarray((a * 255).astype(np.uint8), "RGBA")
    else:
        img = arr_or_img
    img.save(path)

def white_alpha(alpha):
    """Белая текстура с заданной альфой (цвет задаётся при рендере)."""
    h, w = alpha.shape
    out = np.ones((h, w, 4), np.float32)
    # горячее ядро чуть белее, края чуть прозрачнее — цвет даёт вершина
    out[..., 3] = np.clip(alpha, 0, 1)
    return out

def grid(w, h):
    y, x = np.mgrid[0:h, 0:w].astype(np.float32)
    return (x + 0.5) / w, (y + 0.5) / h

def noise2(w, h, scale, seed, octaves=4):
    r = np.random.RandomState(seed)
    acc = np.zeros((h, w), np.float32)
    amp, tot = 1.0, 0
    for o in range(octaves):
        gw, gh = max(2, int(w / scale * 2 ** o)), max(2, int(h / scale * 2 ** o))
        g = r.rand(gh + 1, gw + 1).astype(np.float32)
        g[:, -1] = g[:, 0]  # бесшовность по X
        g[-1, :] = g[0, :]
        img = Image.fromarray((g * 255).astype(np.uint8)).resize((w, h), Image.BICUBIC)
        acc += np.asarray(img, np.float32) / 255 * amp
        tot += amp
        amp *= 0.5
    return acc / tot

# ---------------------------------------------------------------- шар/орб: мягкая гауссиана + яркое ядро
def orb():
    x, y = grid(128, 128)
    r = np.hypot(x - 0.5, y - 0.5) * 2
    a = np.exp(-(r ** 2) * 6) * 0.8 + np.exp(-(r ** 2) * 40) * 0.6 + np.clip(1 - r, 0, 1) ** 3 * 0.2
    save(white_alpha(a), os.path.join(FX, "orb.png"))

# ---------------------------------------------------------------- луч: гауссов профиль + текущие волокна (тайлится по V)
def beam():
    w, h = 64, 256
    x, y = grid(w, h)
    prof = np.exp(-((x - 0.5) * 2) ** 2 * 5)
    core = np.exp(-((x - 0.5) * 2) ** 2 * 60)
    n = noise2(w, h, 32, 7)
    streak = 0.65 + 0.35 * np.sin((y * 6 + n * 2) * math.pi * 2)
    a = prof * 0.7 * streak + core * 0.9
    save(white_alpha(a), os.path.join(FX, "beam.png"))

# ---------------------------------------------------------------- удар-полумесяц: яркий передний край, рассеянный хвост
def slash():
    w, h = 256, 64
    x, y = grid(w, h)
    # U вдоль дуги (0..1), V поперёк (0 — внешний край)
    edge = np.exp(-(y / 0.08) ** 2)
    body = np.exp(-(y / 0.45) ** 2) * 0.55
    taper = np.sin(np.clip(x, 0, 1) * math.pi) ** 0.8
    fade = np.clip(x * 1.4, 0, 1)
    n = noise2(w, h, 24, 3)
    wisps = 0.75 + 0.25 * np.sin((x * 14 + n * 3) * math.pi)
    a = (edge + body * wisps) * taper * fade
    save(white_alpha(a), os.path.join(FX, "slash.png"))

# ---------------------------------------------------------------- полосы колец
def band(name, sharp, streaks, seed):
    w, h = 256, 32
    x, y = grid(w, h)
    prof = np.exp(-((y - 0.5) * 2) ** 2 * sharp)
    n = noise2(w, h, 20, seed)
    s = 1.0
    if streaks:
        s = 0.6 + 0.4 * (0.5 + 0.5 * np.sin((x * 12 + n * 2.5) * math.pi * 2))
    a = prof * s + np.exp(-((y - 0.5) * 2) ** 2 * sharp * 12) * 0.5
    save(white_alpha(a), os.path.join(FX, name + ".png"))

# ---------------------------------------------------------------- сфера-оболочка: яркий обод (френель) и завихрения
def sphere():
    w, h = 128, 64
    x, y = grid(w, h)
    # V: 0 полюс .. 0.5 экватор .. 1 полюс — сделаем обод по краю проекции: ярче у полюсов и экватора чуть
    n = noise2(w, h, 16, 11)
    swirl = 0.5 + 0.5 * np.sin((x * 8 + y * 3 + n * 3) * math.pi * 2)
    a = 0.18 + 0.35 * swirl * (0.6 + 0.4 * np.sin(y * math.pi))
    save(white_alpha(a), os.path.join(FX, "sphere.png"))

# ---------------------------------------------------------------- стена домена: вертикальный градиент и струи
def wall():
    w, h = 64, 128
    x, y = grid(w, h)
    n = noise2(w, h, 16, 21)
    rise = 0.55 + 0.45 * np.sin((x * 6 + n * 2 + y * 2) * math.pi * 2)
    a = (1 - y) ** 1.6 * (0.35 + 0.65 * rise) + np.exp(-((1 - y) / 0.05) ** 2) * 0.0 + np.exp(-(y / 0.06) ** 2) * 0.0
    a = np.clip(a * np.clip((1 - y) * 4, 0, 1), 0, 1)
    save(white_alpha(a[::-1]), os.path.join(FX, "domain_wall.png"))

# ---------------------------------------------------------------- магический круг высокого разрешения
def magic_circle():
    S = 2048
    img = Image.new("L", (S, S), 0)
    d = ImageDraw.Draw(img)
    c = S / 2
    def ring(r, wd):
        d.ellipse([c - r, c - r, c + r, c + r], outline=255, width=int(wd))
    ring(S * 0.49, 14); ring(S * 0.46, 6); ring(S * 0.40, 10); ring(S * 0.30, 6); ring(S * 0.22, 10); ring(S * 0.12, 6)
    # руны по кругу
    for i in range(48):
        a = i / 48 * math.tau
        r0, r1 = S * 0.41, S * 0.455
        x0, y0 = c + math.cos(a) * r0, c + math.sin(a) * r0
        x1, y1 = c + math.cos(a) * r1, c + math.sin(a) * r1
        d.line([x0, y0, x1, y1], fill=255, width=8)
        if i % 2 == 0:
            ang2 = a + 0.04
            d.line([x1, y1, c + math.cos(ang2) * (r0 + r1) / 2, c + math.sin(ang2) * (r0 + r1) / 2], fill=255, width=6)
    # две звезды-гексаграммы
    for rot in (0, math.pi / 6):
        for k in range(2):
            pts = [(c + math.cos(rot + k * math.pi / 3 + j * math.tau / 3) * S * 0.39, c + math.sin(rot + k * math.pi / 3 + j * math.tau / 3) * S * 0.39) for j in range(3)]
            d.polygon(pts, outline=255, width=7 if rot == 0 else 4)
    # спицы и малые круги
    for i in range(12):
        a = i / 12 * math.tau
        d.line([c + math.cos(a) * S * 0.12, c + math.sin(a) * S * 0.12, c + math.cos(a) * S * 0.30, c + math.sin(a) * S * 0.30], fill=200, width=4)
        px, py = c + math.cos(a) * S * 0.34, c + math.sin(a) * S * 0.34
        d.ellipse([px - 26, py - 26, px + 26, py + 26], outline=255, width=6)
    for i in range(96):
        a = i / 96 * math.tau
        r = S * 0.475
        d.ellipse([c + math.cos(a) * r - 5, c + math.sin(a) * r - 5, c + math.cos(a) * r + 5, c + math.sin(a) * r + 5], fill=255)
    d.ellipse([c - S * 0.05, c - S * 0.05, c + S * 0.05, c + S * 0.05], outline=255, width=10)
    small = img.resize((512, 512), Image.LANCZOS)
    glow = small.filter(ImageFilter.GaussianBlur(6))
    a = np.clip(np.asarray(small, np.float32) / 255 + np.asarray(glow, np.float32) / 255 * 0.9, 0, 1)
    save(white_alpha(a), os.path.join(FX, "domain_circle.png"))

# ---------------------------------------------------------------- пламя высокого разрешения с турбулентностью
def flame():
    w, h = 128, 256
    x, y = grid(w, h)
    t = y  # 0 верх .. 1 низ
    n = noise2(w, h, 18, 5) - 0.5
    dx = (x - 0.5 + n * 0.25 * (1 - t)) * 2
    width = 0.12 + 0.9 * t ** 0.7
    dd = np.abs(dx) / width
    a = np.clip(1 - dd, 0, 1) ** 1.2 * np.clip(t * 2.5, 0, 1) * np.clip((1 - t) * 6, 0, 1)
    core = np.clip(1 - dd * 1.8, 0, 1) ** 2 * np.clip((t - 0.25) * 2, 0, 1)
    a = np.clip(a * (0.75 + n * 0.8) + core * 0.6, 0, 1)
    save(white_alpha(a), os.path.join(FX, "flame.png"))

# ---------------------------------------------------------------- частицы: мягкие вспышки и руны 32×32
def particles():
    x, y = grid(32, 32)
    r = np.hypot(x - 0.5, y - 0.5) * 2
    shapes = [
        np.exp(-(r ** 2) * 5) + np.exp(-(r ** 2) * 30) * 0.5,                                        # мягкий шар
        np.exp(-(r ** 2) * 18) + np.exp(-((x - 0.5) * 2) ** 2 * 200) * np.exp(-(r ** 2) * 2) * 0.9
        + np.exp(-((y - 0.5) * 2) ** 2 * 200) * np.exp(-(r ** 2) * 2) * 0.9,                          # звезда-крест
        np.exp(-((r - 0.6) / 0.12) ** 2) * 0.9 + np.exp(-(r ** 2) * 30) * 0.3,                       # кольцо
        np.exp(-(((x - 0.5) * 2) ** 2 * 3 + ((y - 0.5) * 2) ** 2 * 40)),                              # искра-штрих
    ]
    for i, a in enumerate(shapes):
        save(white_alpha(np.clip(a, 0, 1)), os.path.join(PT, f"soul_flare_{i}.png"))
    # руны: процедурные знаки 128 px, сглаженные до 32 + свечение
    for i in range(4):
        S = 128
        img = Image.new("L", (S, S), 0)
        d = ImageDraw.Draw(img)
        rr = random.Random(100 + i)
        d.ellipse([10, 10, S - 10, S - 10], outline=255, width=6)
        for _ in range(4):
            pts = [(rr.randint(30, S - 30), rr.randint(30, S - 30)) for _ in range(3)]
            d.line(pts, fill=255, width=8)
        d.line([S / 2, 20, S / 2, S - 20], fill=255, width=7)
        small = img.resize((32, 32), Image.LANCZOS)
        glow = small.filter(ImageFilter.GaussianBlur(1.5))
        a = np.clip(np.asarray(small, np.float32) / 255 + np.asarray(glow, np.float32) / 255 * 0.8, 0, 1)
        save(white_alpha(a), os.path.join(PT, f"soul_rune_{i}.png"))

# ---------------------------------------------------------------- спиральная лента вихря (как огненный вихрь вокруг мастера)
def ribbon():
    w, h = 256, 64
    x, y = grid(w, h)
    n = noise2(w, h, 20, 33)
    prof = np.exp(-((y - 0.5) * 2) ** 2 * 4)
    streak = 0.5 + 0.5 * np.sin((x * 10 + n * 4) * math.pi * 2)
    edge = np.exp(-((y - 0.5) * 2) ** 2 * 40)
    a = np.clip(prof * (0.4 + 0.6 * streak) * np.clip(np.sin(x * math.pi) * 1.6, 0, 1) + edge * 0.6, 0, 1)
    save(white_alpha(a), os.path.join(FX, "ribbon.png"))

# ---------------------------------------------------------------- дымка/облако для каменного острова и ударов
def smoke():
    x, y = grid(128, 128)
    r = np.hypot(x - 0.5, y - 0.5) * 2
    n = noise2(128, 128, 14, 44)
    a = np.clip((1 - r) * 1.4, 0, 1) ** 1.5 * (0.4 + 0.6 * n)
    save(white_alpha(a), os.path.join(FX, "smoke.png"))

orb(); beam(); slash()
band("ring_glow", 6, False, 1); band("ring", 14, True, 2); band("ring_tube", 3, True, 3)
sphere(); wall(); magic_circle(); flame(); particles(); ribbon(); smoke()
print("hq fx ok")
