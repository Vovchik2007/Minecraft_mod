"""Текстуры для кинематографичных ультов: пламя, лепесток, перо, звезда, снежинка, нота, кость, глаз."""
import math, os
from PIL import Image, ImageDraw, ImageFilter
OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "src/main/resources/assets/soulcontinent/textures/effect")

def save(img, name):
    img.save(os.path.join(OUT, name + ".png"))

def flame():
    w, h = 64, 128
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    px = img.load()
    for y in range(h):
        t = y / h  # 0 верх
        for x in range(w):
            dx = (x - w / 2) / (w / 2)
            width = 0.15 + 0.85 * (t ** 0.8)
            wob = 0.12 * math.sin(t * 12 + x * 0.2) * (1 - t)
            d = abs(dx + wob) / max(0.05, width)
            if d < 1 and t > 0.03:
                a = (1 - d) ** 1.3 * min(1, t * 3) * (1 - max(0, t - 0.85) / 0.15)
                core = (1 - d) ** 3
                v = int(255 * min(1, 0.55 + core))
                px[x, y] = (v, v, v, int(255 * min(1, a)))
    save(img.filter(ImageFilter.GaussianBlur(1.2)), "flame")

def petal():
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse((14, 4, 50, 60), fill=(255, 255, 255, 230))
    d.polygon([(32, 2), (26, 12), (38, 12)], fill=(0, 0, 0, 0))
    d.line((32, 14, 32, 56), fill=(220, 220, 220, 255), width=2)
    save(img.filter(ImageFilter.GaussianBlur(1)), "petal")

def feather():
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    for i in range(24):
        y = 6 + i * 2
        w = 14 * math.sin(math.pi * i / 24) + 2
        d.line((32 - w, y + 3, 32, y), fill=(255, 255, 255, 220), width=2)
        d.line((32 + w, y + 3, 32, y), fill=(255, 255, 255, 220), width=2)
    d.line((32, 4, 32, 62), fill=(255, 255, 255, 255), width=2)
    save(img.filter(ImageFilter.GaussianBlur(0.8)), "feather")

def star():
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    px = img.load()
    for y in range(64):
        for x in range(64):
            dx, dy = abs(x - 31.5) / 32, abs(y - 31.5) / 32
            v = max(0, 1 - (dx * 6) ) * max(0, 1 - dy) + max(0, 1 - dy * 6) * max(0, 1 - dx) + max(0, 1 - math.hypot(dx, dy) * 3) ** 2
            a = min(1, v)
            px[x, y] = (255, 255, 255, int(255 * a))
    save(img, "star")

def snow():
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    for k in range(6):
        a = math.pi * k / 3
        x2, y2 = 32 + math.cos(a) * 28, 32 + math.sin(a) * 28
        d.line((32, 32, x2, y2), fill=(255, 255, 255, 255), width=3)
        for f in (0.5, 0.75):
            bx, by = 32 + math.cos(a) * 28 * f, 32 + math.sin(a) * 28 * f
            for s in (-1, 1):
                b = a + s * 0.7
                d.line((bx, by, bx + math.cos(b) * 8, by + math.sin(b) * 8), fill=(255, 255, 255, 255), width=2)
    save(img.filter(ImageFilter.GaussianBlur(0.6)), "snow")

def note():
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse((10, 40, 30, 56), fill=(255, 255, 255, 255))
    d.ellipse((36, 34, 56, 50), fill=(255, 255, 255, 255))
    d.rectangle((26, 8, 30, 48), fill=(255, 255, 255, 255))
    d.rectangle((52, 4, 56, 42), fill=(255, 255, 255, 255))
    d.polygon([(26, 8), (56, 2), (56, 12), (26, 18)], fill=(255, 255, 255, 255))
    save(img.filter(ImageFilter.GaussianBlur(0.6)), "note")

def bone():
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.polygon([(32, 2), (40, 60), (24, 60)], fill=(255, 255, 255, 240))
    d.line((32, 6, 32, 58), fill=(200, 200, 200, 255), width=2)
    save(img.filter(ImageFilter.GaussianBlur(0.7)), "bone_spike")

def eye():
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse((2, 18, 62, 46), outline=(255, 255, 255, 255), width=3)
    d.ellipse((22, 18, 42, 46), fill=(255, 255, 255, 255))
    d.ellipse((28, 26, 36, 38), fill=(0, 0, 0, 0))
    save(img.filter(ImageFilter.GaussianBlur(0.6)), "eye")

for f in (flame, petal, feather, star, snow, note, bone, eye):
    f()
print("fx textures ok")
