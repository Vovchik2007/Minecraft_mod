"""
v4: объёмные модели 19 рабочих блоков, 20 полезных предметов, метательного дротика и 10 новых проекций душ;
лут-таблицы особых сундуков (гробницы богов, Остров Бога Моря, зал алхимии, библиотека, гильдия охотников), рецепты.
Запускать после gen_v3.py.
"""
import os, sys, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_v3  # noqa: F401  (генерирует всё предыдущее)
from gen_items3d import A, D, MOD, wjson, palette_tex, box, model3d, hexc, shade, DISPLAY_ITEM, DISPLAY_TOOL  # noqa: E402
from gen_v3 import block3d, shaped  # noqa: E402

M = MOD + ":"

def pal(name, colors, seed):
    cols = [c if len(c) == 4 else c + (255,) for c in colors]
    return palette_tex(name, cols + [cols[0]] * (16 - len(cols)), seed)

WOOD = [(120, 80, 48), (150, 104, 64), (90, 58, 34), (230, 190, 90), (200, 40, 40), (60, 40, 26), (255, 220, 120), (80, 200, 255)]
STONE = [(150, 150, 156), (180, 180, 186), (110, 110, 118), (230, 200, 120), (90, 220, 160), (70, 70, 80), (255, 230, 150), (120, 220, 255)]

# ================================================================ рабочие блоки
B = {}
B["sect_banner"] = (WOOD[:3] + [(230, 190, 90), (200, 30, 40), (240, 70, 70), (255, 230, 120), (40, 20, 20)], [
    box([7.2, 0, 7.2], [8.8, 16, 8.8], 2), box([6.5, 0, 6.5], [9.5, 1, 9.5], 1), box([3, 15, 7.4], [13, 15.8, 8.6], 0),
    box([3.5, 4, 7.7], [12.5, 15, 8.3], 4), box([4.5, 3, 7.7], [11.5, 4, 8.3], 5), box([6, 8, 7.6], [10, 12, 8.4], 6, shade_=False),
    box([3, 15.8, 7.6], [4, 16.5, 8.4], 3), box([12, 15.8, 7.6], [13, 16.5, 8.4], 3)])
B["war_drum"] = ([(170, 40, 30), (200, 70, 50), (120, 30, 20), (230, 190, 90), (240, 230, 210), (90, 60, 40), (255, 220, 120), (60, 40, 30)], [
    box([2, 2, 2], [14, 12, 14], 0), box([1.5, 4, 1.5], [14.5, 10, 14.5], 1), box([2.5, 12, 2.5], [13.5, 13.5, 13.5], 4),
    box([2.5, 0.5, 2.5], [13.5, 2, 13.5], 4), box([1.4, 6.5, 1.4], [14.6, 7.5, 14.6], 3, shade_=False),
    box([0, 0, 7], [2, 3, 9], 5), box([14, 0, 7], [16, 3, 9], 5), box([7, 13.5, 3], [8, 14.5, 13], 5, rot=([7.5, 14, 8], "y", 45))])
B["spirit_fountain"] = (STONE[:3] + [(230, 200, 120), (60, 160, 255), (120, 210, 255), (255, 240, 180)], [
    box([1, 0, 1], [15, 3, 15], 0), box([1, 3, 1], [15, 5, 2], 1), box([1, 3, 14], [15, 5, 15], 1), box([1, 3, 2], [2, 5, 14], 1), box([14, 3, 2], [15, 5, 14], 1),
    box([2, 3, 2], [14, 4.5, 14], 4, shade_=False), box([6.5, 3, 6.5], [9.5, 10, 9.5], 2), box([5, 10, 5], [11, 11, 11], 1),
    box([6, 11, 6], [10, 11.8, 10], 5, shade_=False), box([7.5, 11.8, 7.5], [8.5, 14, 8.5], 6, shade_=False)])
B["wind_chime"] = ([(90, 170, 110), (140, 220, 160), (60, 120, 80), (230, 200, 120), (200, 240, 255), (255, 255, 255)], [
    box([4, 15, 4], [12, 16, 12], 0), box([7.5, 0, 7.5], [8.5, 15, 8.5], 2), box([6, 0, 6], [10, 1, 10], 2),
    box([5, 8, 5], [5.6, 14, 5.6], 4, shade_=False), box([10.4, 9, 5], [11, 14, 5.6], 4, shade_=False), box([5, 10, 10.4], [5.6, 14, 11], 4, shade_=False),
    box([10.4, 7, 10.4], [11, 14, 11], 4, shade_=False), box([7, 12, 7], [9, 13, 9], 3)])
B["ancestral_tablet"] = (WOOD[:3] + [(230, 190, 90), (40, 20, 20), (200, 40, 40), (255, 220, 120)], [
    box([3, 0, 5], [13, 2, 11], 2), box([4, 2, 6], [12, 4, 10], 0), box([5, 4, 7], [11, 14, 9], 0), box([4.5, 13.5, 6.5], [11.5, 15, 9.5], 3),
    box([6, 6, 6.9], [10, 12, 7.0], 4), box([6.5, 6.5, 6.8], [9.5, 11.5, 6.9], 6, shade_=False), box([3.5, 2, 5.5], [4.5, 6, 6.5], 5), box([11.5, 2, 5.5], [12.5, 6, 6.5], 5)])
B["lotus_pool"] = (STONE[:3] + [(60, 160, 120), (255, 170, 210), (255, 220, 240), (60, 140, 255), (255, 240, 150)], [
    box([0, 0, 0], [16, 2, 16], 0), box([0, 2, 0], [16, 5, 1], 1), box([0, 2, 15], [16, 5, 16], 1), box([0, 2, 1], [1, 5, 15], 1), box([15, 2, 1], [16, 5, 15], 1),
    box([1, 2, 1], [15, 4, 15], 6, shade_=False), box([3, 4, 3], [7, 4.3, 7], 3), box([10, 4, 9], [14, 4.3, 13], 3),
    box([4, 4.3, 4], [6, 6, 6], 4), box([4.5, 4.5, 4.5], [5.5, 6.5, 5.5], 5, shade_=False), box([11, 4.3, 10], [13, 6, 12], 4), box([11.5, 4.5, 10.5], [12.5, 6.5, 11.5], 7, shade_=False)])
B["ice_brazier"] = ([(140, 200, 230), (190, 235, 255), (90, 140, 180), (230, 230, 240), (200, 250, 255), (120, 220, 255)], [
    box([5, 0, 5], [11, 1, 11], 3), box([6.5, 1, 6.5], [9.5, 7, 9.5], 3), box([3, 7, 3], [13, 9, 13], 0), box([3, 9, 3], [13, 11, 4], 1),
    box([3, 9, 12], [13, 11, 13], 1), box([3, 9, 4], [4, 11, 12], 1), box([12, 9, 4], [13, 11, 12], 1),
    box([5, 9, 5], [11, 13, 11], 4, shade_=False), box([6.5, 13, 6.5], [9.5, 15, 9.5], 5, shade_=False)])
B["herb_planter"] = ([(170, 90, 50), (200, 120, 70), (120, 60, 34), (90, 60, 40), (70, 170, 70), (110, 210, 90), (255, 200, 230), (230, 190, 90)], [
    box([2, 0, 2], [14, 8, 14], 0), box([1.5, 7, 1.5], [14.5, 9, 14.5], 1), box([3, 8, 3], [13, 8.6, 13], 3),
    box([5, 8.6, 5], [6, 13, 6], 4), box([9, 8.6, 6], [10, 12, 7], 5), box([7, 8.6, 10], [8, 14, 11], 4),
    box([4.5, 12.5, 4.5], [6.5, 14, 6.5], 6, shade_=False), box([6.5, 13.5, 9.5], [8.5, 15, 11.5], 6, shade_=False), box([3, 3, 1.9], [13, 4, 2], 7)])
B["gathering_array"] = ([(60, 50, 80), (90, 80, 120), (40, 30, 60), (200, 160, 255), (255, 230, 150), (230, 200, 255)], [
    box([0, 0, 0], [16, 1.5, 16], 0), box([1, 1.5, 1], [15, 2, 15], 1), box([7, 2, 1], [9, 2.2, 15], 3, shade_=False), box([1, 2, 7], [15, 2.2, 9], 3, shade_=False),
    box([2, 2, 2], [4, 3, 4], 4, shade_=False), box([12, 2, 2], [14, 3, 4], 4, shade_=False), box([2, 2, 12], [4, 3, 14], 4, shade_=False), box([12, 2, 12], [14, 3, 14], 4, shade_=False),
    box([6, 2, 6], [10, 2.6, 10], 5, shade_=False)])
B["core_lamp"] = ([(70, 50, 40), (110, 80, 60), (40, 30, 24), (255, 160, 60), (255, 220, 140), (230, 190, 90)], [
    box([4, 0, 4], [12, 1.5, 12], 0), box([7, 1.5, 7], [9, 5, 9], 2), box([5, 5, 5], [11, 11, 11], 3, shade_=False), box([6, 6, 6], [10, 10, 10], 4, shade_=False),
    box([4.5, 4.5, 4.5], [11.5, 5, 11.5], 5), box([4.5, 11, 4.5], [11.5, 11.5, 11.5], 5), box([7, 11.5, 7], [9, 14, 9], 1)])
B["return_stone"] = ([(60, 150, 110), (100, 200, 150), (40, 100, 70), (230, 200, 120), (180, 255, 220), (255, 255, 255)], [
    box([2, 0, 2], [14, 3, 14], 2), box([4, 3, 4], [12, 12, 12], 0), box([5, 12, 5], [11, 15, 11], 1), box([6.5, 15, 6.5], [9.5, 16, 9.5], 3),
    box([6, 6, 3.9], [10, 10, 4.0], 4, shade_=False), box([6, 6, 12], [10, 10, 12.1], 4, shade_=False), box([3.9, 6, 6], [4.0, 10, 10], 4, shade_=False), box([12, 6, 6], [12.1, 10, 10], 4, shade_=False)])
B["weapon_rack"] = (WOOD[:3] + [(200, 200, 210), (150, 150, 160), (230, 190, 90), (120, 220, 255)], [
    box([1, 0, 6], [3, 16, 10], 0), box([13, 0, 6], [15, 16, 10], 0), box([1, 14, 7], [15, 15.5, 9], 1), box([1, 3, 7], [15, 4.5, 9], 1),
    box([4, 1, 7.6], [5, 15, 8.4], 3), box([7.5, 1, 7.6], [8.5, 15, 8.4], 4), box([11, 1, 7.6], [12, 15, 8.4], 3),
    box([3.2, 12, 7.4], [5.8, 13, 8.6], 5), box([6.7, 11, 7.4], [9.3, 12, 8.6], 5), box([10.2, 12, 7.4], [12.8, 13, 8.6], 5), box([7.6, 15, 7.6], [8.4, 16, 8.4], 6, shade_=False)])
B["training_dummy"] = ([(200, 170, 110), (230, 200, 140), (150, 120, 80), (110, 80, 50), (200, 40, 40), (240, 230, 210)], [
    box([7, 0, 7], [9, 6, 9], 3), box([4, 0, 4], [12, 1, 12], 3), box([5, 6, 6], [11, 13, 10], 0), box([1, 11, 7], [15, 12.5, 9], 2),
    box([5.5, 13, 6], [10.5, 16, 10], 1), box([6.5, 8, 5.9], [9.5, 11, 6], 4, shade_=False), box([5, 7, 5.8], [11, 7.6, 10.2], 5)])
B["star_globe"] = ([(40, 50, 110), (70, 90, 170), (20, 24, 60), (230, 190, 90), (255, 240, 180), (140, 200, 255)], [
    box([4, 0, 4], [12, 1.5, 12], 3), box([7, 1.5, 7], [9, 5, 9], 3), box([4, 5, 4], [12, 13, 12], 0), box([3.5, 6, 3.5], [12.5, 12, 12.5], 1),
    box([2.5, 8.5, 7.5], [13.5, 9.5, 8.5], 3, rot=([8, 9, 8], "z", 22.5)), box([7.5, 4, 2.5], [8.5, 14, 3.5], 3), box([7.5, 4, 12.5], [8.5, 14, 13.5], 3),
    box([5, 9, 3.4], [6, 10, 3.5], 4, shade_=False), box([10, 7, 3.4], [11, 8, 3.5], 4, shade_=False), box([7, 11, 12.5], [8, 12, 12.6], 4, shade_=False), box([7.5, 13, 7.5], [8.5, 15, 8.5], 5, shade_=False)])
B["beast_trap"] = ([(110, 110, 120), (160, 160, 170), (70, 70, 80), (200, 50, 50), (230, 190, 90)], [
    box([1, 0, 1], [15, 1, 15], 2), box([2, 1, 2], [14, 1.5, 14], 0), box([3, 1, 2], [4, 4, 3], 1), box([6, 1, 2], [7, 4, 3], 1), box([9, 1, 2], [10, 4, 3], 1), box([12, 1, 2], [13, 4, 3], 1),
    box([3, 1, 13], [4, 4, 14], 1), box([6, 1, 13], [7, 4, 14], 1), box([9, 1, 13], [10, 4, 14], 1), box([12, 1, 13], [13, 4, 14], 1), box([6, 1.5, 6], [10, 2, 10], 3, shade_=False)])
B["alchemy_shelf"] = (WOOD[:3] + [(120, 220, 120), (220, 100, 220), (255, 200, 80), (120, 180, 255), (255, 255, 255)], [
    box([0, 0, 4], [16, 16, 5], 0), box([0, 0, 4], [1, 16, 12], 1), box([15, 0, 4], [16, 16, 12], 1), box([1, 0, 4], [15, 1, 12], 2),
    box([1, 5, 4], [15, 6, 12], 2), box([1, 10, 4], [15, 11, 12], 2), box([1, 15, 4], [15, 16, 12], 2),
    box([2, 1, 6], [4, 4, 8], 3, shade_=False), box([6, 1, 7], [8, 3, 9], 4, shade_=False), box([11, 1, 6], [13, 4, 8], 5, shade_=False),
    box([3, 6, 7], [5, 9, 9], 6, shade_=False), box([9, 6, 6], [11, 8, 8], 3, shade_=False), box([12, 6, 7], [14, 9, 9], 4, shade_=False),
    box([2, 11, 6], [6, 13, 9], 7), box([8, 11, 7], [10, 14, 9], 5, shade_=False)])
B["stone_lantern"] = (STONE[:3] + [(255, 220, 140), (255, 240, 200)], [
    box([3, 0, 3], [13, 2, 13], 2), box([6, 2, 6], [10, 7, 10], 0), box([4, 7, 4], [12, 8, 12], 1), box([4.5, 8, 4.5], [11.5, 12, 11.5], 0),
    box([5.5, 8.5, 4.4], [10.5, 11.5, 4.5], 3, shade_=False), box([5.5, 8.5, 11.5], [10.5, 11.5, 11.6], 3, shade_=False), box([4.4, 8.5, 5.5], [4.5, 11.5, 10.5], 3, shade_=False), box([11.5, 8.5, 5.5], [11.6, 11.5, 10.5], 3, shade_=False),
    box([2.5, 12, 2.5], [13.5, 13.5, 13.5], 1), box([4.5, 13.5, 4.5], [11.5, 14.5, 11.5], 0), box([7, 14.5, 7], [9, 16, 9], 4)])
B["guardian_statue"] = (STONE[:3] + [(230, 200, 120), (90, 220, 160), (60, 60, 70)], [
    box([2, 0, 2], [14, 3, 14], 2), box([4, 3, 5], [12, 5, 11], 0), box([5, 5, 6], [11, 9, 10], 0), box([5.5, 9, 4.5], [10.5, 13, 9.5], 1),
    box([6, 13, 4], [10, 14, 9], 0), box([6.5, 11, 4.4], [7.5, 12, 4.5], 4, shade_=False), box([8.5, 11, 4.4], [9.5, 12, 4.5], 4, shade_=False),
    box([5, 14, 5], [6, 16, 6], 3), box([10, 14, 5], [11, 16, 6], 3), box([4, 5, 9], [12, 8, 12], 1)])
B["god_altar"] = ([(230, 190, 60), (255, 230, 120), (170, 130, 30), (255, 255, 255), (120, 220, 255), (40, 30, 60), (255, 240, 180)], [
    box([0, 0, 0], [16, 3, 16], 2), box([1, 3, 1], [15, 5, 15], 0), box([3, 5, 3], [13, 10, 13], 0), box([2, 10, 2], [14, 12, 14], 1),
    box([3, 12, 3], [13, 12.5, 13], 4, shade_=False), box([6, 12.5, 6], [10, 14, 10], 6, shade_=False),
    box([2.5, 5, 7], [3, 10, 9], 3, shade_=False), box([13, 5, 7], [13.5, 10, 9], 3, shade_=False), box([7, 5, 2.5], [9, 10, 3], 3, shade_=False), box([7, 5, 13], [9, 10, 13.5], 3, shade_=False)])

FACING = {"god_altar": False, "gathering_array": False, "lotus_pool": False, "spirit_fountain": False, "beast_trap": False}
for i, (name, (cols, els)) in enumerate(B.items()):
    tex = pal(name, cols, 400 + i)
    block3d(name, tex, els, facing=FACING.get(name, True))

# ================================================================ полезные предметы (3D)
U = {}
U["soul_compass"] = ([(200, 160, 60), (240, 200, 100), (140, 100, 30), (240, 240, 250), (220, 40, 40), (120, 220, 255)], [
    box([3, 3, 7], [13, 13, 9], 0), box([4, 4, 6.8], [12, 12, 7], 3), box([7.5, 5, 6.7], [8.5, 8, 6.8], 4, shade_=False), box([7.5, 8, 6.7], [8.5, 11, 6.8], 5, shade_=False), box([7, 13, 7.5], [9, 15, 8.5], 1)])
U["beast_tracker"] = ([(60, 40, 30), (230, 190, 90), (255, 120, 40), (255, 220, 140)], [
    box([7.5, 8, 7.5], [8.5, 16, 8.5], 0), box([5, 3, 7], [11, 9, 9], 1), box([6, 4, 6.8], [10, 8, 7], 2, shade_=False), box([7, 5, 6.7], [9, 7, 6.8], 3, shade_=False)])
U["appraisal_mirror"] = ([(150, 110, 60), (200, 160, 90), (200, 230, 255), (255, 255, 255), (230, 190, 90)], [
    box([7, 0, 7.5], [9, 6, 8.5], 0), box([4, 6, 7], [12, 15, 9], 1), box([5, 7, 6.8], [11, 14, 7], 2, shade_=False), box([6, 11, 6.7], [8, 13, 6.8], 3, shade_=False), box([6.5, 5.5, 7], [9.5, 6.5, 9], 4)])
def bottle(name, liquid, seed, cork=(150, 110, 70)):
    U[name] = ([(220, 240, 255), liquid, shade(liquid + (255,), 1.3)[:3], cork, (255, 255, 255)], [
        box([5, 1, 5], [11, 9, 11], 0), box([5.5, 1.5, 5.5], [10.5, 7.5, 10.5], 1, shade_=False), box([7, 9, 7], [9, 12, 9], 0), box([6.8, 12, 6.8], [9.2, 14, 9.2], 3),
        box([6, 4, 4.9], [7, 6, 5], 4, shade_=False)])
bottle("mana_elixir", (80, 160, 255), 1)
bottle("spirit_wine", (230, 190, 120), 2)
bottle("dragon_blood", (200, 20, 30), 3)
bottle("clear_sky_tea", (150, 220, 140), 4)
U["immortal_peach"] = ([(255, 170, 170), (255, 210, 190), (230, 120, 130), (80, 160, 60), (110, 200, 80), (255, 240, 200)], [
    box([4, 2, 4], [12, 10, 12], 0), box([3.5, 3, 4.5], [12.5, 9, 11.5], 1), box([4.5, 9.5, 4.5], [11.5, 11, 11.5], 2), box([7.5, 11, 7.5], [8.5, 13, 8.5], 3),
    box([8.5, 12, 7.5], [12, 13, 9], 4, rot=([8.5, 12.5, 8], "z", 22.5)), box([5, 7, 3.9], [7, 9, 4], 5, shade_=False)])
U["bodhi_beads"] = ([(120, 70, 40), (160, 100, 60), (230, 190, 90), (200, 40, 40)], [box([7 + 4 * __import__("math").cos(a * 0.524) - 1, 7 + 4 * __import__("math").sin(a * 0.524) - 1, 7], [7 + 4 * __import__("math").cos(a * 0.524) + 1, 7 + 4 * __import__("math").sin(a * 0.524) + 1, 9], a % 2) for a in range(12)] + [box([7, 0, 7.5], [9, 3, 8.5], 3)])
U["jade_pendant"] = ([(90, 200, 150), (150, 240, 200), (50, 130, 100), (200, 40, 40), (230, 190, 90)], [
    box([7.5, 11, 7.8], [8.5, 16, 8.2], 3), box([5, 4, 7.4], [11, 11, 8.6], 0), box([6, 5, 7.2], [10, 10, 8.8], 1, shade_=False), box([7, 2, 7.6], [9, 4, 8.4], 4), box([7.5, 0, 7.8], [8.5, 2, 8.2], 3)])
def scroll(name, paper, band, seed):
    U[name] = ([paper, shade(paper + (255,), 0.8)[:3], band, (80, 50, 30), (40, 30, 30)], [
        box([3, 6, 6], [13, 10, 10], 0), box([2, 5.5, 5.5], [3, 10.5, 10.5], 3), box([13, 5.5, 5.5], [14, 10.5, 10.5], 3), box([7, 5.8, 5.8], [9, 10.2, 10.2], 2),
        box([4, 10, 7.5], [12, 10.2, 8.5], 4)])
scroll("forest_scroll", (230, 240, 200), (60, 160, 80), 5)
scroll("tomb_map", (220, 200, 160), (200, 160, 40), 6)
scroll("secret_manual", (240, 230, 210), (200, 40, 40), 7)
U["beast_bait"] = ([(150, 60, 50), (200, 90, 70), (100, 40, 30), (230, 200, 160), (120, 80, 50)], [
    box([4, 2, 5], [12, 8, 11], 0), box([5, 8, 6], [11, 10, 10], 1), box([11, 3, 7], [14, 6, 9], 3), box([2, 3, 7], [4, 6, 9], 3), box([7, 10, 7.5], [9, 12, 8.5], 4)])
U["sea_conch"] = ([(250, 220, 200), (255, 240, 230), (230, 160, 140), (120, 200, 255), (255, 200, 210)], [
    box([4, 3, 5], [12, 9, 11], 0), box([6, 9, 6], [11, 12, 10], 1), box([8, 12, 7], [10, 14, 9], 0), box([2, 3, 6], [4, 7, 10], 2),
    box([4.5, 4, 4.9], [8, 8, 5], 4, shade_=False), box([5, 5, 4.8], [7, 7, 4.9], 3, shade_=False)])
U["phoenix_feather"] = ([(255, 120, 40), (255, 200, 80), (200, 40, 20), (255, 240, 160)], [
    box([7.6, 0, 7.6], [8.4, 16, 8.4], 3)] + [box([8.4 - (i % 2) * (5 - abs(i - 6) * 0.5) - 0.8 * (i % 2 == 0), 3 + i, 7.7], [8.4 + (i % 2 == 0) * (5 - abs(i - 6) * 0.5), 4 + i, 8.3], i % 3, shade_=False) for i in range(12)])
U["beast_net"] = ([(200, 190, 160), (160, 150, 120), (120, 100, 70)], [
    box([3, 3, 7.6], [13, 13, 8.4], 0), box([3, 5, 7.4], [13, 5.5, 8.6], 2), box([3, 8, 7.4], [13, 8.5, 8.6], 2), box([3, 11, 7.4], [13, 11.5, 8.6], 2),
    box([5, 3, 7.4], [5.5, 13, 8.6], 2), box([8, 3, 7.4], [8.5, 13, 8.6], 2), box([11, 3, 7.4], [11.5, 13, 8.6], 2), box([7.5, 13, 7.5], [8.5, 16, 8.5], 1)])
U["thunder_bomb"] = ([(60, 60, 80), (90, 90, 120), (40, 40, 50), (120, 220, 255), (255, 240, 120), (150, 110, 70)], [
    box([4, 2, 4], [12, 10, 12], 0), box([3.5, 3, 4.5], [12.5, 9, 11.5], 1), box([7, 10, 7], [9, 12, 9], 2), box([7.5, 12, 7.5], [8.5, 14, 8.5], 5),
    box([7.6, 14, 7.6], [8.4, 15, 8.4], 4, shade_=False), box([4.9, 5, 3.9], [11.1, 6, 4], 3, shade_=False)])
U["shadow_powder"] = ([(60, 40, 90), (100, 70, 140), (30, 20, 50), (200, 160, 255), (150, 110, 70)], [
    box([4, 1, 4], [12, 7, 12], 0), box([5, 7, 5], [11, 10, 11], 1), box([6, 10, 6], [10, 11, 10], 4), box([6.5, 11, 6.5], [9.5, 13, 9.5], 2), box([5.9, 4, 3.9], [10.1, 5, 4], 3, shade_=False)])
U["jade_flute"] = ([(90, 200, 150), (150, 240, 200), (40, 120, 90), (200, 40, 40)], [
    box([7.4, 0, 7.4], [8.6, 16, 8.6], 0), box([7.3, 3, 7.3], [8.7, 3.5, 8.7], 3), box([7.3, 12, 7.3], [8.7, 12.5, 8.7], 3),
    box([7.7, 5, 7.2], [8.3, 5.6, 7.3], 2), box([7.7, 7, 7.2], [8.3, 7.6, 7.3], 2), box([7.7, 9, 7.2], [8.3, 9.6, 7.3], 2), box([8, 1, 8.6], [8.4, 3, 9.5], 3)])
U["soul_dart"] = ([(180, 190, 210), (230, 240, 255), (120, 130, 150), (200, 40, 40)], [
    box([7.6, 2, 7.6], [8.4, 14, 8.4], 0), box([7.2, 12, 7.2], [8.8, 13, 8.8], 1), box([7.8, 14, 7.8], [8.2, 16, 8.2], 1),
    box([6, 2, 7.8], [10, 5, 8.2], 3), box([7.8, 2, 6], [8.2, 5, 10], 3)])
for i, (name, (cols, els)) in enumerate(U.items()):
    model3d(name, pal(name, cols, 500 + i), els, DISPLAY_TOOL if name in ("jade_flute", "soul_dart", "beast_tracker", "phoenix_feather") else DISPLAY_ITEM)

# ================================================================ проекции 20 новых душ
P = {}
P["soul_pagoda"] = ([(255, 230, 150), (255, 250, 220), (200, 160, 60), (120, 220, 255), (200, 40, 40)], [box([4 + i, i * 3, 4 + i], [12 - i, i * 3 + 2, 12 - i], 0 if i % 2 == 0 else 1) for i in range(4)] + [
    box([3 + i, i * 3 + 2, 3 + i], [13 - i, i * 3 + 3, 13 - i], 2) for i in range(4)] + [box([7.5, 12, 7.5], [8.5, 16, 8.5], 3, shade_=False)])
P["soul_kill_sword"] = ([(220, 230, 255), (255, 255, 255), (150, 160, 200), (60, 40, 30), (230, 190, 90), (200, 40, 40)], [
    box([7.5, 0, 7.6], [8.5, 4, 8.4], 3), box([5.5, 4, 7.4], [10.5, 5, 8.6], 4), box([7, 5, 7.7], [9, 15, 8.3], 0), box([7.6, 5, 7.6], [8.4, 16, 8.4], 1, shade_=False),
    box([7.3, 15, 7.8], [8.7, 16.5, 8.2], 1), box([7.6, 0.5, 7.5], [8.4, 1.5, 8.5], 5)])
P["soul_scythe"] = ([(80, 50, 110), (140, 100, 190), (40, 20, 60), (200, 200, 220), (120, 255, 200)], [
    box([7.5, 0, 7.5], [8.5, 16, 8.5], 2), box([2, 13, 7.6], [8, 15, 8.4], 3, rot=([8, 14, 8], "z", -22.5)), box([1, 11, 7.7], [4, 13, 8.3], 3, rot=([2, 12, 8], "z", -45)),
    box([7.3, 12, 7.3], [8.7, 13, 8.7], 4, shade_=False)])
P["soul_trident"] = ([(60, 180, 255), (150, 230, 255), (30, 100, 180), (230, 190, 90), (255, 255, 255)], [
    box([7.5, 0, 7.5], [8.5, 12, 8.5], 3), box([5, 12, 7.6], [11, 13, 8.4], 3), box([5, 13, 7.6], [6, 16, 8.4], 0), box([10, 13, 7.6], [11, 16, 8.4], 0),
    box([7.5, 13, 7.6], [8.5, 17, 8.4], 1), box([7.6, 2, 7.4], [8.4, 3, 8.6], 4, shade_=False)])
P["soul_harp"] = ([(255, 220, 240), (255, 250, 255), (220, 160, 200), (230, 190, 90), (255, 255, 255)], [
    box([4, 2, 7.5], [5, 14, 8.5], 3), box([4, 13, 7.5], [12, 14, 8.5], 3, rot=([8, 13.5, 8], "z", -22.5)), box([4, 2, 7.5], [12, 3, 8.5], 3),
    box([6, 3, 7.9], [6.3, 13, 8.1], 4, shade_=False), box([8, 3, 7.9], [8.3, 12, 8.1], 4, shade_=False), box([10, 3, 7.9], [10.3, 11, 8.1], 4, shade_=False), box([11, 2, 7.5], [12, 10, 8.5], 0)])
P["soul_eye"] = ([(130, 150, 255), (220, 230, 255), (40, 50, 140), (255, 255, 255), (230, 190, 90)], [
    box([3, 6, 7.4], [13, 10, 8.6], 0), box([5, 4.5, 7.4], [11, 11.5, 8.6], 0), box([6, 6, 7.2], [10, 10, 8.8], 1, shade_=False), box([7, 7, 7.1], [9, 9, 8.9], 2, shade_=False),
    box([7.5, 7.5, 7.0], [8.5, 8.5, 9.0], 3, shade_=False), box([2, 7.5, 7.6], [3, 8.5, 8.4], 4), box([13, 7.5, 7.6], [14, 8.5, 8.4], 4)])
P["soul_angel_sword"] = ([(255, 245, 200), (255, 255, 255), (230, 190, 90), (120, 220, 255), (255, 230, 120)], [
    box([7.5, 0, 7.6], [8.5, 4, 8.4], 2), box([3, 4, 7.6], [13, 5, 8.4], 2), box([2, 5, 7.7], [6, 7, 8.3], 1, rot=([6, 5, 8], "z", 22.5)), box([10, 5, 7.7], [14, 7, 8.3], 1, rot=([10, 5, 8], "z", -22.5)),
    box([6.8, 5, 7.7], [9.2, 15, 8.3], 0), box([7.6, 5, 7.6], [8.4, 16.5, 8.4], 4, shade_=False), box([7.5, 2, 7.4], [8.5, 3, 8.6], 3, shade_=False)])
P["soul_sausage"] = ([(200, 90, 70), (230, 130, 100), (150, 60, 40), (240, 220, 200), (120, 80, 50)], [
    box([7, 1, 7], [9, 13, 9], 0, rot=([8, 7, 8], "z", 22.5)), box([7.5, 0, 7.5], [8.5, 2, 8.5], 4), box([7.2, 13, 7.2], [8.8, 15, 8.8], 1, rot=([8, 7, 8], "z", 22.5)),
    box([6.8, 5, 6.8], [9.2, 5.6, 9.2], 3, rot=([8, 7, 8], "z", 22.5)), box([6.8, 9, 6.8], [9.2, 9.6, 9.2], 3, rot=([8, 7, 8], "z", 22.5))])
P["soul_cypress"] = ([(60, 140, 70), (100, 180, 100), (40, 90, 50), (110, 80, 50), (230, 190, 90)], [
    box([7.5, 0, 7.5], [8.5, 5, 8.5], 3), box([5, 4, 5], [11, 8, 11], 0), box([5.5, 8, 5.5], [10.5, 11, 10.5], 1), box([6.5, 11, 6.5], [9.5, 14, 9.5], 0), box([7.5, 14, 7.5], [8.5, 16, 8.5], 2)])
P["soul_silver_grass"] = ([(140, 200, 255), (220, 240, 255), (80, 130, 200), (230, 190, 90)], [
    box([7.5, 0, 7.5], [8.5, 14, 8.5], 0, rot=([8, 0, 8], "z", 22.5)), box([7.5, 0, 7.5], [8.5, 16, 8.5], 1, rot=([8, 0, 8], "z", -22.5)),
    box([7.5, 0, 7.5], [8.5, 12, 8.5], 0, rot=([8, 0, 8], "x", 22.5)), box([7.5, 0, 7.5], [8.5, 13, 8.5], 2, rot=([8, 0, 8], "x", -22.5)), box([7.6, 15, 7.6], [8.4, 16, 8.4], 3, shade_=False)])
for i, (name, (cols, els)) in enumerate(P.items()):
    model3d(name, pal(name, cols, 600 + i), els, DISPLAY_ITEM if name in ("soul_pagoda", "soul_harp", "soul_eye") else DISPLAY_TOOL)

# ================================================================ лут особых сундуков
def loot(name, entries, rolls=(3, 7)):
    wjson(os.path.join(D, f"loot_tables/chests/{name}.json"), {"type": "minecraft:chest", "pools": [{"rolls": {"min": rolls[0], "max": rolls[1]},
          "entries": [{"type": "minecraft:item", "name": n if ":" in n else M + n, "weight": w,
                       **({"functions": [{"function": "minecraft:set_count", "count": {"min": c[0], "max": c[1]}}]} if c else {})} for n, w, c in entries]}]})
loot("god_tomb", [("gold_soul_coin", 10, (8, 24)), ("beast_core_red", 4, None), ("beast_core_black", 8, (1, 2)), ("secret_manual", 6, None), ("phoenix_feather", 4, None),
                  ("immortal_peach", 6, None), ("dragon_blood", 6, None), ("soul_crystal", 10, (4, 10)), ("minecraft:diamond", 6, (2, 5)), ("minecraft:enchanted_golden_apple", 2, None)], (5, 9))
loot("sea_isle", [("silver_soul_coin", 10, (4, 12)), ("sea_conch", 4, None), ("golden_koi_spawn_egg", 1, None), ("soul_crystal", 6, (1, 4)), ("minecraft:prismarine_shard", 10, (2, 8)),
                  ("minecraft:heart_of_the_sea", 1, None), ("minecraft:nautilus_shell", 4, None), ("clear_sky_tea", 6, (1, 2)), ("mana_elixir", 5, None)])
loot("alchemy", [("moon_orchid", 10, (1, 3)), ("blood_ginseng", 6, (1, 2)), ("ice_lotus", 3, None), ("flame_lily", 4, None), ("sky_peony", 4, None), ("snow_chrysanthemum", 5, (1, 2)),
                 ("sun_grass", 12, (2, 6)), ("ghost_mushroom", 8, (1, 3)), ("mana_elixir", 5, None), ("beast_blood", 5, (1, 2))])
loot("library", [("secret_manual", 2, None), ("tomb_map", 4, None), ("forest_scroll", 6, (1, 2)), ("soul_compass", 4, None), ("pill_book", 4, None), ("minecraft:book", 12, (1, 4)),
                 ("minecraft:enchanted_book", 3, None), ("silver_soul_coin", 8, (2, 8))])
loot("hunter_guild", [("beast_core_white", 10, (1, 4)), ("beast_core_yellow", 8, (1, 3)), ("beast_core_purple", 4, None), ("beast_blood", 6, (1, 3)), ("beast_hide", 10, (2, 6)),
                      ("beast_bait", 6, (1, 2)), ("beast_net", 6, (1, 3)), ("throwing_needles", 6, (2, 6)), ("soul_dart", 6, (2, 6)), ("appraisal_mirror", 2, None)])

# ================================================================ рецепты
R = [
 ("sect_banner", [" W ", "WRW", " S "], {"W": "#minecraft:wool", "R": "minecraft:red_dye", "S": "minecraft:stick"}),
 ("war_drum", ["HHH", "PCP", "PPP"], {"H": M + "beast_hide", "P": "#minecraft:planks", "C": M + "soul_crystal"}),
 ("spirit_fountain", ["S S", "SWS", "SCS"], {"S": "minecraft:stone_bricks", "W": "minecraft:water_bucket", "C": M + "soul_crystal"}),
 ("wind_chime", [" B ", "III", "I I"], {"B": "minecraft:bamboo", "I": "minecraft:iron_nugget"}),
 ("ancestral_tablet", ["GPG", " P ", "PPP"], {"G": "minecraft:gold_nugget", "P": "#minecraft:planks"}),
 ("lotus_pool", ["LWL", "SSS"], {"L": "minecraft:lily_pad", "W": "minecraft:water_bucket", "S": "minecraft:stone_bricks"}),
 ("ice_brazier", [" I ", "ICI", " B "], {"I": "minecraft:packed_ice", "C": M + "soul_crystal", "B": "minecraft:iron_ingot"}),
 ("herb_planter", ["H H", "TDT", "TTT"], {"H": M + "sun_grass", "T": "minecraft:terracotta", "D": "minecraft:dirt"}),
 ("gathering_array", ["CAC", "ASA", "CAC"], {"C": M + "soul_crystal", "A": "minecraft:amethyst_shard", "S": M + "soul_stone"}),
 ("core_lamp", [" I ", "GCG", " I "], {"I": "minecraft:iron_nugget", "G": "minecraft:glass", "C": "#" + MOD + ":beast_cores"}),
 ("return_stone", ["EJE", "SSS"], {"E": "minecraft:ender_pearl", "J": M + "soul_crystal", "S": "minecraft:stone_bricks"}),
 ("weapon_rack", ["PSP", "PSP"], {"P": "#minecraft:planks", "S": "minecraft:iron_sword"}),
 ("training_dummy", [" H ", "SBS", " S "], {"H": "minecraft:hay_block", "S": "minecraft:stick", "B": M + "beast_hide"}),
 ("star_globe", [" G ", "GCG", " B "], {"G": "minecraft:gold_ingot", "C": "minecraft:compass", "B": "minecraft:lapis_block"}),
 ("beast_trap", ["I I", "IPI"], {"I": "minecraft:iron_ingot", "P": "minecraft:heavy_weighted_pressure_plate"}),
 ("alchemy_shelf", ["PPP", "BGB", "PPP"], {"P": "#minecraft:planks", "B": "minecraft:glass_bottle", "G": M + "sun_grass"}),
 ("stone_lantern", [" S ", "STS", " S "], {"S": "minecraft:stone_bricks", "T": "minecraft:torch"}),
 ("guardian_statue", [" S ", "SCS", "SSS"], {"S": "minecraft:stone_bricks", "C": "minecraft:carved_pumpkin"}),
 ("soul_compass", [" G ", "GCG", " G "], {"G": "minecraft:gold_ingot", "C": "minecraft:compass"}),
 ("beast_tracker", ["S", "C", "I"], {"S": "minecraft:string", "C": "#" + MOD + ":beast_cores", "I": "minecraft:gold_ingot"}),
 ("appraisal_mirror", ["GGG", "GPG", " S "], {"G": "minecraft:gold_nugget", "P": "minecraft:glass_pane", "S": "minecraft:stick"}),
 ("bodhi_beads", ["WWW", "WSW", "WWW"], {"W": "minecraft:stripped_oak_log", "S": "minecraft:string"}),
 ("jade_pendant", [" S ", "ECE", " E "], {"S": "minecraft:string", "E": "minecraft:emerald", "C": M + "soul_crystal"}),
 ("forest_scroll", ["PLP"], {"P": "minecraft:paper", "L": "#minecraft:leaves"}),
 ("beast_net", ["S S", " S ", "S S"], {"S": "minecraft:string"}),
 ("thunder_bomb", [" S ", "GCG", " G "], {"S": "minecraft:string", "G": "minecraft:gunpowder", "C": "minecraft:copper_ingot"}),
 ("jade_flute", ["E", "E", "B"], {"E": "minecraft:emerald", "B": "minecraft:bamboo"}),
 ("sea_conch", ["NPN"], {"N": "minecraft:nautilus_shell", "P": "minecraft:prismarine_crystals"}),
]
for name, pat, key in R:
    shaped(name, pat, key, M + name, 4 if name in ("beast_net",) else 1)
wjson(os.path.join(D, "recipes/soul_dart.json"), {"type": "minecraft:crafting_shaped", "pattern": [" I", "F "],
      "key": {"I": {"item": "minecraft:iron_nugget"}, "F": {"item": "minecraft:feather"}}, "result": {"item": M + "soul_dart", "count": 8}})
wjson(os.path.join(D, "recipes/mana_elixir.json"), {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "minecraft:glass_bottle"}, {"item": M + "moon_orchid"}, {"item": M + "soul_crystal"}],
      "result": {"item": M + "mana_elixir"}})
wjson(os.path.join(D, "recipes/clear_sky_tea.json"), {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "minecraft:glass_bottle"}, {"item": M + "sun_grass"}, {"item": M + "sun_grass"}, {"item": "minecraft:sugar"}],
      "result": {"item": M + "clear_sky_tea"}})
wjson(os.path.join(D, "recipes/spirit_wine.json"), {"type": "minecraft:crafting_shapeless", "ingredients": [{"item": "minecraft:glass_bottle"}, {"item": "minecraft:sweet_berries"}, {"item": M + "moon_orchid"}, {"item": "minecraft:sugar"}],
      "result": {"item": M + "spirit_wine"}})
# тег ядер зверей (для рецептов)
wjson(os.path.join(D, "tags/items/beast_cores.json"), {"values": [M + f"beast_core_{n}" for n in ("white", "yellow", "purple", "black", "red")]})

# теги кирки
pk = os.path.join(D.replace("data/soulcontinent", "data/minecraft"), "tags/blocks/mineable/pickaxe.json")
with open(pk, encoding="utf-8") as f:
    tag = json.load(f)
for b in ["spirit_fountain", "ancestral_tablet", "lotus_pool", "ice_brazier", "gathering_array", "return_stone", "star_globe", "beast_trap", "stone_lantern", "guardian_statue"]:
    if M + b not in tag["values"]:
        tag["values"].append(M + b)
wjson(pk, tag)
print("v4 assets ok")
