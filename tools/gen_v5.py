"""
v5: 8 новых духовных трав (блоки, 3D-предметы, генерация в биомах), 14 частей зверей, 6 новых пилюль,
яйца зверей Парящего города, лут редких локаций и Парящего города. Запускать после gen_v4.py.
"""
import os, sys, json, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_v4  # noqa: F401
from gen_items3d import A, D, MOD, wjson, palette_tex, box, model3d, shade, DISPLAY_ITEM, flower3d, flower_block  # noqa: E402

M = MOD + ":"
BIOMES = os.path.join(D, "worldgen/biome")

def pal(name, colors, seed):
    cols = [c if len(c) == 4 else tuple(c) + (255,) for c in colors]
    return palette_tex(name, cols + [cols[0]] * (16 - len(cols)), seed)

# ================================================================ травы
HERBS = [
    # id, лепесток, центр, стебель, форма, биомы
    ("eight_petal_lotus", (255, 90, 40), (255, 230, 90), (90, 140, 60), "peony", ["scarlet_forest", "scarlet_depths", "ash_valley", "starbeast_forest_core"]),
    ("wind_reed", (160, 240, 210), (230, 255, 240), (90, 170, 120), "grass", ["eastern_plains", "imperial_plains", "thunder_peaks", "coast"]),
    ("star_moss", (110, 150, 255), (230, 240, 255), (60, 80, 140), "mushroom", ["mist_forest", "mist_depths", "starbeast_forest_inner", "starbeast_forest_core"]),
    ("dragon_fern", (230, 180, 60), (255, 240, 160), (110, 120, 40), "grass", ["starbeast_forest_core", "starbeast_forest_inner", "sunset_depths"]),
    ("jade_ginseng", (90, 210, 150), (220, 255, 230), (60, 130, 80), "peony", ["jade_hills", "life_lake", "sunset_woods"]),
    ("frost_crystal_flower", (170, 240, 255), (255, 255, 255), (100, 160, 180), "chrys", ["frozen_north"]),
    ("sand_sunbloom", (255, 200, 60), (255, 120, 40), (150, 140, 60), "peony", ["golden_sands", "ash_valley"]),
    ("night_poison_lily", (150, 60, 200), (120, 255, 90), (60, 90, 50), "chrys", ["poison_marsh", "sunset_depths"]),
]
for i, (hid, petal, center, stem, shape, biomes) in enumerate(HERBS):
    p4, c4, s4 = petal + (255,), center + (255,), stem + (255,)
    flower_block(hid, p4, c4, s4, shape)
    wjson(os.path.join(A, f"models/block/{hid}.json"), {"parent": "minecraft:block/cross", "render_type": "minecraft:cutout", "textures": {"cross": f"{MOD}:block/{hid}"}})
    wjson(os.path.join(A, f"blockstates/{hid}.json"), {"variants": {"": {"model": f"{MOD}:block/{hid}"}}})
    flower3d(hid, p4, c4, s4)
    wjson(os.path.join(D, f"loot_tables/blocks/{hid}.json"), {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": M + hid}]}]})
    wjson(os.path.join(D, f"worldgen/configured_feature/herbs_{hid}.json"), {"type": "minecraft:random_patch", "config": {"tries": 10, "xz_spread": 6, "y_spread": 2,
        "feature": {"feature": {"type": "minecraft:simple_block", "config": {"to_place": {"type": "minecraft:simple_state_provider", "state": {"Name": M + hid}}}},
                    "placement": [{"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"}}]}}})
    wjson(os.path.join(D, f"worldgen/placed_feature/herbs_{hid}.json"), {"feature": f"{M}herbs_{hid}", "placement": [
        {"type": "minecraft:rarity_filter", "chance": 9 if hid not in ("eight_petal_lotus", "dragon_fern") else 18}, {"type": "minecraft:in_square"},
        {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING"}, {"type": "minecraft:biome"}]})
    for b in biomes:
        bp = os.path.join(BIOMES, b + ".json")
        if not os.path.exists(bp):
            continue
        with open(bp, encoding="utf-8") as f:
            bj = json.load(f)
        feats = bj["features"]
        while len(feats) < 10:
            feats.append([])
        fid = f"{M}herbs_{hid}"
        if fid not in feats[9]:
            feats[9].append(fid)
        wjson(bp, bj)

# ================================================================ части зверей (3D)
PARTS = {
    "beast_fang": ([(240, 235, 220), (255, 250, 240), (200, 190, 170), (150, 40, 40)], [box([7, 2, 7], [9, 4, 9], 2), box([7.2, 4, 7.2], [8.8, 10, 8.8], 0), box([7.5, 10, 7.5], [8.5, 14, 8.5], 1), box([7.7, 14, 7.7], [8.3, 15, 8.3], 1)]),
    "beast_claw": ([(70, 60, 60), (120, 110, 110), (40, 30, 30), (240, 230, 210)], [box([6, 2, 7], [10, 5, 9], 0), box([7, 5, 7.2], [9, 9, 8.8], 1, rot=([8, 5, 8], "z", -22.5)), box([8, 9, 7.4], [9.5, 13, 8.6], 3, rot=([8, 9, 8], "z", -45))]),
    "spirit_pelt": ([(150, 110, 70), (190, 150, 100), (110, 80, 50), (240, 220, 180)], [box([3, 6, 7.5], [13, 10, 8.5], 0), box([4, 4, 7.6], [12, 12, 8.4], 1), box([2, 8, 7.6], [4, 10, 8.4], 2), box([12, 8, 7.6], [14, 10, 8.4], 2), box([6, 7, 7.4], [10, 9, 7.5], 3)]),
    "spirit_feather": ([(220, 240, 255), (255, 255, 255), (150, 190, 230), (120, 220, 255)], [box([7.6, 0, 7.6], [8.4, 16, 8.4], 2)] + [box([8.4 if i % 2 else 5, 3 + i, 7.7], [11 if i % 2 else 7.6, 4 + i, 8.3], i % 2) for i in range(11)]),
    "serpent_scale": ([(80, 200, 140), (140, 240, 190), (40, 120, 80), (220, 255, 240)], [box([4, 4, 7.5], [12, 12, 8.5], 0), box([5, 12, 7.5], [11, 13, 8.5], 1), box([6, 13, 7.5], [10, 14, 8.5], 1), box([6, 6, 7.4], [10, 10, 7.5], 3, shade_=False)]),
    "spirit_horn": ([(220, 200, 170), (250, 235, 210), (160, 140, 110), (120, 220, 255)], [box([6, 0, 6], [10, 4, 10], 2), box([6.5, 4, 6.5], [9.5, 8, 9.5], 0), box([7, 8, 7], [9, 12, 9], 1, rot=([8, 8, 8], "x", 22.5)), box([7.5, 12, 7.5], [8.5, 15, 8.5], 3, rot=([8, 12, 8], "x", 22.5))]),
    "shell_fragment": ([(120, 160, 100), (160, 200, 130), (80, 110, 70), (230, 200, 120)], [box([3, 6, 6], [13, 9, 10], 0), box([4, 9, 6.5], [12, 11, 9.5], 1), box([5, 11, 7], [11, 12, 9], 1), box([6, 8, 5.9], [10, 9, 6], 3)]),
    "spirit_silk": ([(240, 240, 255), (255, 255, 255), (200, 200, 230)], [box([5, 3, 5], [11, 11, 11], 0), box([4.5, 5, 4.5], [11.5, 9, 11.5], 1), box([7.5, 11, 7.5], [8.5, 15, 8.5], 2)]),
    "venom_stinger": ([(60, 40, 80), (100, 70, 130), (30, 20, 40), (120, 255, 90)], [box([6, 2, 6], [10, 6, 10], 0), box([6.8, 6, 6.8], [9.2, 10, 9.2], 1), box([7.4, 10, 7.4], [8.6, 14, 8.6], 2), box([7.7, 14, 7.7], [8.3, 16, 8.3], 3, shade_=False)]),
    "ink_sac_abyss": ([(40, 30, 60), (80, 60, 110), (20, 10, 30), (200, 120, 255)], [box([4, 3, 4], [12, 11, 12], 0), box([5, 11, 5], [11, 13, 11], 1), box([7, 13, 7], [9, 15, 9], 2), box([6, 6, 3.9], [10, 9, 4], 3, shade_=False)]),
    "sea_pearl": ([(240, 240, 255), (255, 255, 255), (200, 210, 240), (180, 230, 255)], [box([5, 5, 5], [11, 11, 11], 0), box([4.5, 6, 6], [11.5, 10, 10], 1), box([6, 4.5, 6], [10, 11.5, 10], 1), box([7, 9, 4.9], [9, 10, 5], 3, shade_=False)]),
    "dragon_scale": ([(230, 180, 60), (255, 220, 120), (160, 110, 30), (255, 120, 40)], [box([3, 4, 7.5], [13, 12, 8.5], 0), box([4, 12, 7.5], [12, 14, 8.5], 1), box([6, 14, 7.5], [10, 15, 8.5], 1), box([5, 6, 7.3], [11, 10, 7.5], 3, shade_=False)]),
    "phoenix_plume": ([(255, 120, 40), (255, 210, 90), (200, 40, 20), (255, 250, 200)], [box([7.6, 0, 7.6], [8.4, 16, 8.4], 3, shade_=False)] + [box([8.4 if i % 2 else 4.5, 2 + i, 7.7], [11.5 if i % 2 else 7.6, 3 + i, 8.3], i % 3, shade_=False) for i in range(13)]),
    "crystal_shard": ([(170, 230, 255), (230, 250, 255), (100, 170, 220)], [box([6.5, 0, 6.5], [9.5, 12, 9.5], 0, rot=([8, 0, 8], "z", 22.5)), box([7, 0, 7], [9, 8, 9], 1, rot=([8, 0, 8], "x", -22.5)), box([7.3, 12, 7.3], [8.7, 15, 8.7], 1, rot=([8, 0, 8], "z", 22.5))]),
}
for i, (n, (cols, els)) in enumerate(PARTS.items()):
    model3d(n, pal(n, cols, 700 + i), els)

# ================================================================ пилюли v5
for i, (n, c) in enumerate([("clear_mind_pill", (154, 184, 255)), ("iron_skin_pill", (176, 184, 200)), ("wind_step_pill", (154, 255, 208)),
                            ("meridian_expansion_pill", (255, 154, 224)), ("bone_forging_pill", (240, 230, 200)), ("divine_essence_pill", (255, 232, 96))]):
    t = pal(n, [c, shade(c + (255,), 1.2)[:3], shade(c + (255,), 0.8)[:3], (255, 255, 255), (80, 170, 130), (60, 140, 100)], 800 + i)
    model3d(n, t, [
        box([6, 6, 6], [10, 10, 10], 0), box([5.5, 6.5, 6.5], [10.5, 9.5, 9.5], 1), box([6.5, 6.5, 5.5], [9.5, 9.5, 10.5], 1),
        box([6.5, 5.5, 6.5], [9.5, 10.5, 9.5], 2), box([7, 9, 6.6], [8, 10, 6.8], 3, shade_=False),
        box([4, 4, 4], [12, 5, 12], 4), box([5, 3, 5], [11, 4, 11], 5),
        box([5, 10.5, 7.5], [11, 11, 8.5], 1, shade_=False), box([7.5, 11, 5], [8.5, 11.5, 11], 1, shade_=False)])

# ================================================================ яйца
for e in ("cloud_kirin", "storm_roc"):
    wjson(os.path.join(A, f"models/item/{e}_spawn_egg.json"), {"parent": "minecraft:item/template_spawn_egg"})

# ================================================================ лут
def loot(name, entries, rolls=(3, 7)):
    wjson(os.path.join(D, f"loot_tables/chests/{name}.json"), {"type": "minecraft:chest", "pools": [{"rolls": {"min": rolls[0], "max": rolls[1]},
          "entries": [{"type": "minecraft:item", "name": n if ":" in n else M + n, "weight": w,
                       **({"functions": [{"function": "minecraft:set_count", "count": {"min": c[0], "max": c[1]}}]} if c else {})} for n, w, c in entries]}]})
loot("sect_ruins", [("secret_manual", 4, None), ("pill_book", 3, None), ("silver_soul_coin", 10, (3, 10)), ("jade_pendant", 3, None), ("bodhi_beads", 4, None),
                    ("jade_ginseng", 6, (1, 2)), ("clear_mind_pill", 5, None), ("iron_skin_pill", 5, None), ("minecraft:emerald", 8, (1, 4)), ("forest_scroll", 5, None)])
loot("crystal_cavern", [("soul_crystal", 14, (3, 8)), ("crystal_shard", 10, (2, 5)), ("star_moss", 8, (1, 3)), ("minecraft:amethyst_shard", 12, (4, 12)),
                        ("minecraft:diamond", 4, (1, 3)), ("meridian_expansion_pill", 3, None), ("clear_mind_pill", 5, None)])
loot("beast_graveyard", [("beast_core_purple", 8, (1, 2)), ("beast_core_black", 4, None), ("beast_fang", 10, (2, 5)), ("beast_claw", 10, (2, 5)), ("spirit_horn", 6, (1, 2)),
                         ("bone_forging_pill", 6, None), ("minecraft:bone_block", 8, (2, 6)), ("dragon_scale", 2, None), ("soul_crystal", 6, (1, 4))])
loot("floating_city", [("divine_essence_pill", 8, (1, 2)), ("breakthrough_pill", 8, (1, 2)), ("meridian_expansion_pill", 8, (1, 2)), ("secret_manual", 10, (1, 2)),
                       ("immortal_peach", 6, None), ("phoenix_feather", 4, None), ("beast_core_red", 6, (1, 2)), ("eight_petal_lotus", 8, (1, 3)),
                       ("dragon_fern", 6, (1, 3)), ("soul_crystal", 12, (6, 16)), ("gold_soul_coin", 12, (10, 30)), ("dragon_scale", 5, (1, 3)),
                       ("minecraft:enchanted_golden_apple", 2, None), ("minecraft:netherite_ingot", 2, None)], (6, 10))
print("v5 assets ok")
