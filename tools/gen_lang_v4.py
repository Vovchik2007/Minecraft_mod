"""v4: дополнения языковых файлов. Запускать после gen_lang.py и gen_lang_v3.py."""
import json, os
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
A = os.path.join(ROOT, "src/main/resources/assets/soulcontinent/lang")
M = "soulcontinent"
ru = json.load(open(os.path.join(A, "ru_ru.json"), encoding="utf-8"))
en = json.load(open(os.path.join(A, "en_us.json"), encoding="utf-8"))
def put(k, r, e): ru[k] = r; en[k] = e

put(f"screen.{M}.map_help", "Колесо — приближение (%s) · ЛКМ — сдвиг · C — к себе", "Wheel: zoom (%s) · Drag: pan · C: center on me")

# ---------------- мутации v4: активные способности зверей и пассивки колец
PASS = {
 "giant": ("Несокрушимость", "Unbreakable", "Землетрясение: прыжок и огромная ударная волна, подбрасывает всех.", "Earthquake: leap and huge shockwave that launches everyone.",
           "Когда здоровье падает ниже 30% — сопротивление III и мощный щит (раз в минуту).", "Below 30% health: Resistance III and a strong shield (once a minute)."),
 "bloodlust": ("Вампиризм", "Vampirism", "Кровавая жатва: ярость, рывок к цели и лечение.", "Blood Harvest: frenzy, dash and heal.",
           "Любой твой урон лечит тебя на 12%.", "All your damage heals you for 12%."),
 "crystal": ("Кристальный щит", "Crystal Shield", "Кристальный шторм: град кристаллов во все стороны и броня.", "Crystal Storm: crystals in all directions and armor.",
           "Удар по тебе ослаблен вдвое и даёт 5 секунд поглощения урона (раз в 25 с).", "A hit on you is halved and grants 5 s absorption (every 25 s)."),
 "storm": ("Грозовой удар", "Storm Strike", "Гнев грозы: шесть молний по цели и вокруг неё.", "Storm Wrath: six lightning strikes around the target.",
           "20% шанс ударить молнией при атаке; постоянная скорость.", "20% chance to strike lightning on hit; permanent speed."),
 "inferno": ("Огненная кровь", "Fire Blood", "Огненный ад: огненная волна и пламя на земле вокруг.", "Infernal Hell: fire wave and flames on the ground.",
           "Твои удары поджигают; нападающие загораются; огнестойкость.", "Your hits ignite; attackers burn; fire resistance."),
 "frost": ("Ледяная кожа", "Ice Skin", "Ледяная гробница: заморозка цели на месте.", "Ice Tomb: freezes the target in place.",
           "Нападающие на тебя замерзают и замедляются; твои удары замедляют.", "Attackers freeze and slow; your hits slow."),
 "spectral": ("Призрачный шаг", "Phantom Step", "Призрачный легион: невидимость и рой призрачных снарядов.", "Phantom Legion: invisibility and a swarm of phantom bolts.",
           "Полностью уклоняешься от одного удара раз в 15 секунд; скорость.", "Fully dodge one hit every 15 seconds; speed."),
 "void": ("Отражение пустоты", "Void Reflection", "Разлом пустоты: воронка тяжести под целью.", "Void Rift: a gravity well beneath the target.",
           "30% полученного урона возвращается нападающему.", "30% of damage taken returns to the attacker."),
 "golden": ("Золотая кровь", "Golden Blood", "Золотое царство: домен, лечение и золотой столп.", "Golden Realm: domain, healing and a golden pillar.",
           "Регенерация, удача и +10% ко всему урону.", "Regeneration, luck and +10% to all damage."),
}
for k, (pr, pe, ar, ae, dr, de) in PASS.items():
    put(f"passive.{M}.{k}", pr, pe)
    put(f"mutation.{M}.{k}.active", ar, ae)
    put(f"mutation.{M}.{k}.desc", "Пассивка «" + pr + "»: " + dr, "Passive \"" + pe + "\": " + de)

# ---------------- новые звери духа
BEASTS4 = {
 "white_tiger": ("Белый тигр злого глаза", "Evil-Eye White Tiger"), "nether_cat": ("Призрачная кошка преисподней", "Netherworld Phantom Cat"),
 "azure_dragon": ("Синий громовой дракон-тиран", "Azure Thunder Tyrant Dragon"), "golden_dragon": ("Золотой дракон", "Golden Dragon"),
 "bone_dragon": ("Костяной дракон", "Bone Dragon"), "silver_dragon": ("Серебряный дракон-повелитель", "Silver Dragon Sovereign"),
 "crystal_unicorn": ("Хрустальный единорог", "Crystal Unicorn"), "titan_ape": ("Титаническая гигантская обезьяна", "Titan Giant Ape"),
 "sky_python": ("Небесный синий бык-питон", "Sky Blue Bull Python"), "ice_bear": ("Ледяной медведь", "Ice Bear"),
 "face_spider": ("Демонический паук с ликом", "Demon-Faced Spider"), "ice_scorpion": ("Ледяной нефритовый скорпион", "Ice Jade Scorpion"),
 "wind_hawk": ("Ветрогонный ястреб", "Wind-Chasing Hawk"), "fire_phoenix": ("Огненный феникс", "Fire Phoenix"),
 "ice_phoenix": ("Ледяной феникс", "Ice Phoenix"), "dark_phoenix": ("Тёмный феникс", "Dark Phoenix"),
 "ghost_bat": ("Призрачная летучая мышь", "Ghost Bat"), "mandala_serpent": ("Змея Мандалы", "Mandala Serpent"),
 "golden_centipede": ("Золотая многоножка", "Golden Centipede"), "lava_lizard": ("Лавовая ящерица", "Lava Lizard"),
 "terror_bear": ("Тёмно-золотой медведь ужасающих когтей", "Dark-Gold Terror-Claw Bear"), "armored_pangolin": ("Бронированный ящер", "Armored Pangolin"),
 "deep_whale": ("Глубоководный демонический кит", "Deep Sea Demon Whale"), "blood_shark": ("Кровавая акула", "Blood Shark"),
 "spirit_seahorse": ("Духовный морской конёк", "Spirit Seahorse"), "kraken": ("Демонический кракен", "Demon Kraken"),
 "abyss_ray": ("Скат бездны", "Abyss Ray"), "lantern_jelly": ("Медуза-фонарь", "Lantern Jellyfish"),
 "golden_koi": ("Золотой карп", "Golden Koi"), "sea_crab": ("Морской краб-титан", "Titan Sea Crab"),
}
for k, (r, e) in BEASTS4.items():
    put(f"entity.{M}.{k}", r, e)
    put(f"item.{M}.{k}_spawn_egg", f"Яйцо призыва: {r}", f"{e} Spawn Egg")
put(f"aspect.{M}.water", "Вода", "Water"); put(f"aspect.{M}.water.desc", "В воде ×1.35 урона, отбрасывает и замедляет, тушит огонь.", "×1.35 damage in water, knockback, slow.")
put(f"aspect.{M}.dragon", "Драконья мощь", "Dragon Might"); put(f"aspect.{M}.dragon.desc", "×1.2 урона, чистый урон и страх (слабость).", "×1.2 damage, true damage and fear.")
put(f"ring.{M}.tier.5", "Золотое (миллион лет)", "Golden (million years)")

#@@MORE@@

json.dump(ru, open(os.path.join(A, "ru_ru.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)
json.dump(en, open(os.path.join(A, "en_us.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print(len(ru), "keys (v4)")
