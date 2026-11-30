"""v3: дополнение языковых файлов (40 душ, навыки, аспекты, котёл, ритуалы, новые предметы). Запускать после gen_lang.py."""
import json, os, re
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
A = os.path.join(ROOT, "src/main/resources/assets/soulcontinent/lang")
JAVA = os.path.join(ROOT, "src/main/java/com/soulcontinent/soul/MartialSoul.java")
M = "soulcontinent"
ru = json.load(open(os.path.join(A, "ru_ru.json"), encoding="utf-8"))
en = json.load(open(os.path.join(A, "en_us.json"), encoding="utf-8"))
def put(k, r, e): ru[k] = r; en[k] = e

# soul id -> (имя, родительный падеж для навыков, English)
SOULS = {
 "moon_rabbit": ("Лунный Кролик", "Лунного Кролика", "Moon Rabbit"),
 "moon_wolf": ("Лунный Волк", "Лунного Волка", "Moon Wolf"),
 "flame_tiger": ("Пламенный Тигр", "Пламенного Тигра", "Flame Tiger"),
 "shadow_leopard": ("Теневой Леопард", "Теневого Леопарда", "Shadow Leopard"),
 "blaze_lion": ("Пылающий Лев", "Пылающего Льва", "Blaze Lion"),
 "spirit_fox": ("Девятихвостая Лиса", "Девятихвостой Лисы", "Nine-Tailed Fox"),
 "mist_deer": ("Туманный Олень", "Туманного Оленя", "Mist Deer"),
 "iron_boar": ("Железноклыкий Вепрь", "Железноклыкого Вепря", "Ironfang Boar"),
 "rock_bull": ("Скальный Бык", "Скального Быка", "Rock Bull"),
 "crystal_rhino": ("Хрустальный Носорог", "Хрустального Носорога", "Crystal Rhino"),
 "thunder_bear": ("Громовой Медведь", "Громового Медведя", "Thunder Bear"),
 "stone_turtle": ("Каменная Черепаха", "Каменной Черепахи", "Stone Turtle"),
 "mountain_ape": ("Горная Обезьяна", "Горной Обезьяны", "Mountain Ape"),
 "jade_serpent": ("Нефритовый Змей", "Нефритового Змея", "Jade Serpent"),
 "abyss_centipede": ("Бездонная Многоножка", "Бездонной Многоножки", "Abyss Centipede"),
 "ghost_spider": ("Призрачный Паук", "Призрачного Паука", "Ghost Spider"),
 "blood_scorpion": ("Кровавый Скорпион", "Кровавого Скорпиона", "Blood Scorpion"),
 "flame_crane": ("Огненный Журавль", "Огненного Журавля", "Flame Crane"),
 "storm_eagle": ("Грозовой Орёл", "Грозового Орла", "Storm Eagle"),
 "frost_owl": ("Морозная Сова", "Морозной Совы", "Frost Owl"),
 "frost_lily": ("Ледяная Лилия", "Ледяной Лилии", "Frost Lily"),
 "ghost_vine": ("Призрачная Лоза", "Призрачной Лозы", "Ghost Vine"),
 "wild_grass": ("Дикая Трава", "Дикой Травы", "Wild Grass"),
 "blood_rose": ("Кровавая Роза", "Кровавой Розы", "Blood Rose"),
 "heaven_lotus": ("Небесный Лотос", "Небесного Лотоса", "Heaven Lotus"),
 "jade_bamboo": ("Нефритовый Бамбук", "Нефритового Бамбука", "Jade Bamboo"),
 "sun_flower": ("Солнечный Цветок", "Солнечного Цветка", "Sun Flower"),
 "eternal_sakura": ("Вечная Сакура", "Вечной Сакуры", "Eternal Sakura"),
 "crush_hammer": ("Сокрушающий Молот", "Сокрушающего Молота", "Crushing Hammer"),
 "shadow_blade": ("Теневой Клинок", "Теневого Клинка", "Shadow Blade"),
 "star_mirror": ("Звёздное Зеркало", "Звёздного Зеркала", "Star Mirror"),
 "rusty_hoe": ("Ржавая Мотыга", "Ржавой Мотыги", "Rusty Hoe"),
 "thunder_spear": ("Громовое Копьё", "Громового Копья", "Thunder Spear"),
 "wind_bow": ("Лук Ветра", "Лука Ветра", "Wind Bow"),
 "soul_bell": ("Колокол Души", "Колокола Души", "Soul Bell"),
 "illusion_fan": ("Веер Иллюзий", "Веера Иллюзий", "Illusion Fan"),
 "binding_chain": ("Цепь Пленения", "Цепи Пленения", "Binding Chain"),
 "star_staff": ("Звёздный Посох", "Звёздного Посоха", "Star Staff"),
 "spirit_brush": ("Кисть Духа", "Кисти Духа", "Spirit Brush"),
 "jade_shield": ("Нефритовый Щит", "Нефритового Щита", "Jade Shield"),
 "white_tiger": ("Белый Тигр Злого Глаза", "Белого Тигра", "Evil-Eye White Tiger"),
 "nether_cat": ("Призрачная Кошка Преисподней", "Призрачной Кошки", "Netherworld Phantom Cat"),
 "azure_dragon": ("Синий Громовой Дракон-Тиран", "Громового Дракона", "Azure Thunder Tyrant Dragon"),
 "golden_dragon": ("Золотой Дракон", "Золотого Дракона", "Golden Dragon"),
 "bone_dragon": ("Костяной Дракон", "Костяного Дракона", "Bone Dragon"),
 "fire_phoenix": ("Огненный Феникс", "Огненного Феникса", "Fire Phoenix"),
 "ice_phoenix": ("Ледяной Феникс", "Ледяного Феникса", "Ice Phoenix"),
 "dark_phoenix": ("Тёмный Феникс", "Тёмного Феникса", "Dark Phoenix"),
 "mandala_serpent": ("Змея Мандалы", "Змеи Мандалы", "Mandala Serpent"),
 "crystal_unicorn": ("Хрустальный Единорог", "Хрустального Единорога", "Crystal Unicorn"),
 "seven_pagoda": ("Семисокровищная Сияющая Пагода", "Сияющей Пагоды", "Seven-Treasure Glazed Pagoda"),
 "seven_kill_sword": ("Меч Семи Убийств", "Меча Семи Убийств", "Seven-Kill Sword"),
 "reaper_scythe": ("Коса Жнеца", "Косы Жнеца", "Reaper's Scythe"),
 "sea_trident": ("Трезубец Бога Моря", "Трезубца Бога Моря", "Sea God's Trident"),
 "heaven_harp": ("Небесная Арфа", "Небесной Арфы", "Heavenly Harp"),
 "star_eye": ("Глаз Звёздного Неба", "Звёздного Глаза", "Starry Sky Eye"),
 "angel_sword": ("Меч Шестикрылого Ангела", "Меча Ангела", "Six-Winged Angel Sword"),
 "soul_sausage": ("Ароматная Колбаса", "Ароматной Колбасы", "Fragrant Sausage"),
 "thousand_cypress": ("Тысячелетний Кипарис", "Тысячелетнего Кипариса", "Thousand-Year Cypress"),
 "silver_emperor_grass": ("Синесеребряная Императорская Трава", "Синесеребряной Травы", "Blue Silver Emperor Grass"),
}
# Архетип -> (рус. шаблон с {g} — родительный падеж души, англ. шаблон с {n})
ARCH = {
 "DASH_STRIKE": ("Бросок {g}", "{n} Lunge"), "ROAR": ("Рёв {g}", "{n} Roar"), "EMPOWER": ("Пробуждение крови {g}", "{n} Bloodrise"),
 "BOLT": ("Снаряд {g}", "{n} Bolt"), "BARRAGE": ("Шквал {g}", "{n} Barrage"), "BLINK": ("Призрачный шаг {g}", "{n} Phantom Step"),
 "SLAM": ("Удар-волна {g}", "{n} Shockwave"), "ROOT": ("Путы {g}", "{n} Bindings"), "HEAL": ("Благословение {g}", "{n} Blessing"),
 "SHIELD": ("Покров {g}", "{n} Aegis"), "LIGHTNING": ("Гром {g}", "{n} Thunder"), "FROST_NOVA": ("Иней {g}", "{n} Rime Nova"),
 "POISON_CLOUD": ("Миазмы {g}", "{n} Miasma"), "FLAME_BURST": ("Пламя {g}", "{n} Flame Burst"), "WEAKEN": ("Метка {g}", "{n} Mark"),
 "REFLECT": ("Отражение {g}", "{n} Reversal"), "TOOL_STRIKE": ("Сокрушение {g}", "{n} Crush"), "PULL": ("Хватка {g}", "{n} Grasp"),
 "SPIRIT_SWARM": ("Рой духов {g}", "{n} Spirit Swarm"), "BLADE_STORM": ("Буря лезвий {g}", "{n} Blade Storm"),
 "LEAP_SLAM": ("Небесный прыжок {g}", "{n} Sky Leap"), "GRAVITY_WELL": ("Бездна {g}", "{n} Abyss"),
 "STARFALL": ("Звездопад {g}", "{n} Starfall"), "DOMAIN": ("Владения {g}", "{n} Domain"),
 "TRUE_BODY": ("Истинное тело: {s}", "True Body: {n}"), "METEOR": ("Гнев небес {g}", "{n} Heaven's Wrath"),
}
# Имена с особой «душой» (переопределяют шаблон) — чтобы навыки разных душ звучали по-своему
SPECIAL = {
 ("moon_wolf", 1): ("Вой полной луны", "Full Moon Howl"), ("moon_wolf", 9): ("Затмение", "Eclipse"),
 ("flame_tiger", 9): ("Падающее солнце", "Falling Sun"), ("blaze_lion", 1): ("Рёв повелителя прайда", "Pride Lord's Roar"),
 ("spirit_fox", 1): ("Лисьи огни", "Foxfire"), ("spirit_fox", 6): ("Чары лисы", "Fox Charm"),
 ("frost_owl", 9): ("Полярная ночь", "Polar Night"), ("ghost_spider", 1): ("Призрачная паутина", "Phantom Web"),
 ("blood_rose", 1): ("Кровавые лепестки", "Blood Petals"), ("heaven_lotus", 9): ("Лотосовое небо", "Lotus Heaven"),
 ("eternal_sakura", 1): ("Танец лепестков", "Petal Dance"), ("eternal_sakura", 9): ("Вечная весна", "Eternal Spring"),
 ("thunder_spear", 9): ("Копьё, пронзающее небо", "Sky-Piercing Spear"), ("wind_bow", 9): ("Дождь тысячи стрел", "Rain of a Thousand Arrows"),
 ("soul_bell", 1): ("Звон пробуждения", "Toll of Awakening"), ("spirit_brush", 1): ("Мазок туши", "Ink Stroke"),
 ("spirit_brush", 9): ("Свиток мироздания", "Scroll of Creation"), ("jade_shield", 1): ("Нефритовая стена", "Jade Wall"),
 ("binding_chain", 1): ("Цепной захват", "Chain Snare"), ("star_staff", 9): ("Падение созвездий", "Fall of Constellations"),
 ("illusion_fan", 1): ("Веер миражей", "Mirage Fan"), ("mountain_ape", 1): ("Кулак горы", "Mountain Fist"),
 ("stone_turtle", 1): ("Панцирь тысячелетий", "Shell of Millennia"), ("moon_rabbit", 1): ("Лунный прыжок", "Moon Hop"),
}

# Навыки читаем прямо из MartialSoul.java, чтобы ключи всегда совпадали
src = open(JAVA, encoding="utf-8").read()
for m in re.finditer(r'^\s+([A-Z_]+)\("([a-z_]+)", SoulKind\.(\w+),[^\n]*\n\s+([A-Z_, ]+)[),;]', src, re.M):
    sid = m.group(2)
    if sid == "none": continue
    skills = [x.strip() for x in m.group(4).split(",") if x.strip()]
    nm, gen, ename = SOULS[sid]
    put(f"soul.{M}.{sid}", nm, ename)
    keep = ru.get(f"skill.{M}.{sid}.1") is not None and sid in {"moon_wolf", "flame_tiger", "jade_serpent", "thunder_bear", "frost_lily", "ghost_vine",
                                                                  "crush_hammer", "shadow_blade", "star_mirror", "rusty_hoe", "wild_grass"}
    for i, a in enumerate(skills):
        k = f"skill.{M}.{sid}.{i + 1}"
        if keep and k in ru:
            continue  # авторские названия из v2
        if (sid, i + 1) in SPECIAL:
            put(k, *SPECIAL[(sid, i + 1)])
        else:
            r, e = ARCH[a]
            put(k, r.format(g=gen, s=nm), e.format(n=ename))
    assert len(skills) == 9, sid

put(f"skill.{M}.full", "%s · %s", "%s · %s")
ASPECTS = {"fire": ("Пламя", "Fire"), "frost": ("Лёд", "Frost"), "thunder": ("Гром", "Thunder"), "poison": ("Яд", "Poison"),
           "shadow": ("Тень", "Shadow"), "earth": ("Земля", "Earth"), "wind": ("Ветер", "Wind"), "light": ("Свет", "Light"),
           "life": ("Жизнь", "Life"), "moon": ("Луна", "Moon")}
for k, (r, e) in ASPECTS.items(): put(f"aspect.{M}.{k}", r, e)
EFFECTS = {"pull": ("притягивание врагов", "pull foes in"), "spirit_swarm": ("самонаводящийся рой духов", "homing spirit swarm"),
           "blade_storm": ("вихрь лезвий вокруг", "whirling blade storm"), "leap_slam": ("прыжок и удар с неба", "leap and sky slam"),
           "gravity_well": ("воронка тяжести, затягивает и взрывается", "gravity well that pulls and detonates"),
           "starfall": ("дождь падающих звёзд", "rain of falling stars")}
for k, (r, e) in EFFECTS.items(): put(f"effect.{M}.{k}", r, e)

T = [
 ("block", "alchemy_cauldron", "Котёл алхимии", "Alchemy Cauldron"),
 ("block", "incense_burner", "Курильница благовоний", "Incense Burner"),
 ("block", "meditation_cushion", "Подушка для медитации", "Meditation Cushion"),
 ("block", "soul_lantern", "Фонарь души", "Soul Lantern"),
 ("block", "rebirth_altar", "Алтарь перерождения души", "Altar of Soul Rebirth"),
 ("block", "shatter_altar", "Алтарь разрушения колец", "Altar of Ring Shattering"),
 ("item", "tempering_pill", "Пилюля закалки тела", "Body Tempering Pill"),
 ("item", "breakthrough_pill", "Пилюля прорыва", "Breakthrough Pill"),
 ("item", "pill_book", "Трактат алхимика", "Alchemist's Treatise"),
 ("item", "return_talisman", "Нефритовый талисман возвращения", "Jade Talisman of Return"),
 ("item", "soul_spear", "Проекция: Копьё", "Projection: Spear"), ("item", "soul_bow", "Проекция: Лук", "Projection: Bow"),
 ("item", "soul_bell", "Проекция: Колокол", "Projection: Bell"), ("item", "soul_fan", "Проекция: Веер", "Projection: Fan"),
 ("item", "soul_chain", "Проекция: Цепь", "Projection: Chain"), ("item", "soul_staff", "Проекция: Посох", "Projection: Staff"),
 ("item", "soul_brush", "Проекция: Кисть", "Projection: Brush"), ("item", "soul_shield", "Проекция: Щит", "Projection: Shield"),
 ("item", "soul_rose", "Проекция: Роза", "Projection: Rose"), ("item", "soul_lotus", "Проекция: Лотос", "Projection: Lotus"),
 ("item", "soul_bamboo", "Проекция: Бамбук", "Projection: Bamboo"), ("item", "soul_sunflower", "Проекция: Подсолнух", "Projection: Sunflower"),
 ("item", "soul_sakura", "Проекция: Сакура", "Projection: Sakura"),
]
for kind, k, r, e in T: put(f"{kind}.{M}.{k}", r, e)
for i, (r, e) in enumerate([("Обычная", "Common"), ("Хорошая", "Fine"), ("Превосходная", "Superior"), ("Небесная", "Heavenly"), ("Божественная", "Divine")]):
    put(f"pill.{M}.grade.{i}", r, e)

MSG = {
 "cauldron_done": ("Котёл вспыхнул! %s ранг — %s", "The cauldron flares! %s grade — %s"),
 "need_cushion": ("Медитировать можно только сидя на подушке для медитации (ПКМ по подушке).", "You can only meditate on a Meditation Cushion (right-click it)."),
 "mutant_ring": ("Кольцо мутанта! Особая сила: %s", "Mutant ring! Special power: %s"),
 "cauldron_fail": ("Огонь погас — зелье испорчено, ингредиенты сгорели.", "The fire died — the brew is ruined."),
 "cauldron_heat": ("Под котлом нужен огонь: костёр, лава или магма.", "The cauldron needs heat below: campfire, lava or magma."),
 "cauldron_filled": ("Котёл наполнен водой. Добавь ингредиенты.", "The cauldron is filled. Add ingredients."),
 "cauldron_water": ("Сначала налей в котёл воды.", "Fill the cauldron with water first."),
 "cauldron_empty": ("В котле нет ингредиентов (травы, ядра, кровь зверя, кристаллы).", "No ingredients (herbs, cores, beast blood, crystals)."),
 "cauldron_start": ("Варка началась… Не дай огню погаснуть.", "Brewing… keep the fire burning."),
 "cauldron_unknown": ("Ингредиенты не складываются в рецепт.", "These ingredients form no recipe."),
 "breakthrough": ("Пилюля прорыва: предел возраста следующего кольца сильно вырос!", "Breakthrough: your next ring's age limit greatly increased!"),
 "not_continent": ("Талисман не чувствует городов этого мира.", "The talisman senses no cities in this world."),
 "ring_shattered": ("Кольцо %s разрушено! Сила души упала до уровня %s.", "Ring %s shattered! Soul power fell to level %s."),
 "rebirth_level": ("Перерождение души возможно только с 20 уровня.", "Soul rebirth requires level 20."),
 "rebirth_offering": ("Подношение: чёрное или красное ядро зверя и ледяной лотос.", "Offering: a black or red beast core and an ice lotus."),
 "rebirth_start": ("Ритуал начался! Старая душа покидает тело…", "The ritual begins! The old soul leaves your body…"),
 "rebirth_done": ("Новая боевая душа: %s", "New martial soul: %s"),
}
for k, (r, e) in MSG.items(): put(f"msg.{M}.{k}", r, e)
SCR = {
 "rebirth": ("Ритуал Перерождения Души", "Ritual of Soul Rebirth"),
 "rebirth_1": ("Старая боевая душа уйдёт, на её месте пробудится новая.", "Your old martial soul departs; a new one awakens."),
 "rebirth_2": ("Кольца души сохранятся, навыки примут облик новой души.", "Rings remain; their skills take the shape of the new soul."),
 "rebirth_3": ("Нужно: 20+ уровень, чёрное/красное ядро и ледяной лотос.", "Needs: level 20+, a black/red core and an ice lotus."),
 "rebirth_4": ("Цена: −5 уровней силы души (не ниже 20).", "Cost: −5 soul levels (not below 20)."),
 "rebirth_go": ("Начать ритуал", "Begin the ritual"),
 "shatter": ("Разрушение Кольца Души", "Shattering a Soul Ring"),
 "shatter_1": ("Выбери кольцо. Уровень упадёт — культивируй заново.", "Choose a ring. Your level drops — cultivate again."),
}
for k, (r, e) in SCR.items(): put(f"screen.{M}.{k}", r, e)
TIPS = {
 "pill.soul_power": ("Много опыта силы души", "Lots of soul power XP"),
 "pill.meridian": ("Закалка тела; шанс +1 врождённой силы души", "Body tempering; chance of +1 innate power"),
 "pill.recovery": ("Полное исцеление, сила души, снятие эффектов", "Full heal, soul power, cleanse"),
 "pill.body_tempering": ("Сильная закалка тела, сопротивление и сила", "Strong body tempering, resistance and strength"),
 "pill.breakthrough": ("Временно повышает предел возраста следующего кольца", "Temporarily raises your next ring's age limit"),
 "pill_grade": ("Сила пилюли: %s", "Pill potency: %s"),
 "return_talisman": ("ПКМ — перенестись на площадь ближайшего города", "Right-click: return to the nearest city plaza"),
 "cauldron": ("Вода → ингредиенты (ПКМ) → пустая рука (ПКМ) = варка. Shift+ПКМ — достать.", "Water → ingredients → empty hand to brew. Shift: take back."),
}
for k, (r, e) in TIPS.items(): put(f"tooltip.{M}.{k}", r, e)
for k, (r, e) in {"beast": ("Звери", "Beasts"), "plant": ("Растения", "Plants"), "tool": ("Орудия", "Tools")}.items():
    put(f"soulkind.{M}.{k}", r, e)

# ---------------- мутации
MUT = {
 "giant": ("Гигантизм", "Gigantism", "Огромное тело. Удары подбрасывают врагов; кольцо даёт много здоровья и стойкости.", "Huge body. Hits launch foes; the ring gives lots of health."),
 "bloodlust": ("Кровавое безумие", "Bloodlust", "Ярость крови. Навыки лечат тебя на 15% урона; кольцо даёт урон.", "Blood frenzy. Skills heal you for 15% of damage; the ring gives attack."),
 "crystal": ("Кристаллизация", "Crystallization", "Кристаллическая кожа. Навыки дают поглощение урона; кольцо даёт броню.", "Crystal skin. Skills grant absorption; the ring gives armor."),
 "storm": ("Грозовая кровь", "Storm Blood", "Навыки с шансом бьют молнией; кольцо даёт скорость.", "Skills may strike with lightning; the ring gives speed."),
 "inferno": ("Адское пламя", "Infernal Flame", "Навыки поджигают на 6 секунд; кольцо даёт урон.", "Skills burn for 6 seconds; the ring gives attack."),
 "frost": ("Вечный лёд", "Eternal Frost", "Навыки замораживают и сильно замедляют; кольцо даёт стойкость.", "Skills freeze and heavily slow; the ring gives toughness."),
 "spectral": ("Призрачность", "Spectral", "Навыки накладывают слабость; кольцо даёт скорость. Сам зверь уклонялся от ударов.", "Skills weaken foes; the ring gives speed."),
 "void": ("Пустота", "Void", "Навыки иссушают врагов; кольцо даёт урон. Зверь мерцал сквозь пространство.", "Skills wither foes; the ring gives attack."),
 "golden": ("Золотая кровь", "Golden Blood", "Редчайшая мутация. Навыки наносят дополнительный чистый урон; кольцо ×1.8 и все характеристики.", "Rarest mutation. Skills deal extra true damage; ring ×1.8 and all stats."),
}
for k, (r, e, rd, ed) in MUT.items():
    put(f"mutation.{M}.{k}", r, e)
    put(f"mutation.{M}.{k}.desc", rd, ed)
put(f"mutation.{M}.label", "Мутация", "Mutation")

# ---------------- описания действий навыков
EDESC = {
 "dash_strike": ("Рывок вперёд, урон и отбрасывание всем на пути.", "Dash forward, damaging and knocking back everything in the way."),
 "roar": ("Рёв вокруг: отбрасывает, даёт врагам слабость и замедление.", "Roar around you: knockback, weakness and slowness to foes."),
 "empower": ("Усиление тела: сила, скорость и прыгучесть на время.", "Empower: strength, speed and jump boost for a while."),
 "bolt": ("Выстрел снарядом души в точку взгляда.", "Fire a soul bolt where you look."),
 "barrage": ("Веер из нескольких снарядов души.", "A fan of several soul bolts."),
 "blink": ("Мгновенный телепорт-шаг в сторону взгляда.", "Instant blink in the direction you look."),
 "slam": ("Удар о землю: расходящаяся ударная волна.", "Ground slam: an expanding shockwave."),
 "root": ("Опутывает врагов вокруг: обездвиживание и яд.", "Roots foes around you: immobilize and poison."),
 "heal": ("Лечит тебя и союзников рядом, даёт регенерацию.", "Heals you and nearby allies, grants regeneration."),
 "shield": ("Щит души: поглощение урона и сопротивление.", "Soul shield: absorption and resistance."),
 "lightning": ("Цепь молний по ближайшим врагам.", "Chain lightning to nearby foes."),
 "frost_nova": ("Ледяная вспышка: заморозка и замедление вокруг.", "Frost nova: freeze and slow around you."),
 "poison_cloud": ("Ядовитое облако в точке взгляда.", "Poison cloud where you look."),
 "flame_burst": ("Конус пламени перед тобой, поджигает.", "A cone of flame ahead, sets on fire."),
 "weaken": ("Метка на цели: слабость, иссушение, подсветка.", "Mark a target: weakness, wither, glowing."),
 "reflect": ("Отражение: часть полученного урона возвращается врагу.", "Reflect: part of damage taken returns to the attacker."),
 "tool_strike": ("Мощный удар оружием души по цели перед тобой.", "A powerful soul-weapon strike on the target ahead."),
 "pull": ("Притягивает врагов к тебе и оглушает.", "Pulls foes to you and stuns them."),
 "spirit_swarm": ("Рой духов, сам летящий к врагам.", "A swarm of spirits that homes on foes."),
 "blade_storm": ("Вихрь лезвий вокруг тебя на несколько секунд.", "A whirl of blades around you for several seconds."),
 "leap_slam": ("Высокий прыжок и удар с неба при приземлении.", "High leap and a sky slam on landing."),
 "gravity_well": ("Воронка тяжести: затягивает врагов, бьёт и взрывается.", "Gravity well: pulls foes in, damages and explodes."),
 "starfall": ("Дождь падающих звёзд по области.", "A rain of falling stars over an area."),
 "domain": ("Домен души: поле, где ты сильнее, а враги слабее.", "Soul domain: a field where you are stronger and foes weaker."),
 "true_body": ("Истинное тело: огромная сила; звериная душа превращает тебя в зверя.", "True body: huge power; beast souls transform you into the beast."),
 "meteor": ("Абсолютный удар с небес по огромной области.", "Ultimate strike from the sky over a huge area."),
}
for k, (r, e) in EDESC.items(): put(f"effect.{M}.{k}.desc", r, e)
ADESC = {
 "fire": ("Поджигает цель на несколько секунд. Кольцо: +урон.", "Sets the target on fire. Ring: +attack."),
 "frost": ("Замораживает и замедляет. Кольцо: +стойкость.", "Freezes and slows. Ring: +toughness."),
 "thunder": ("+10% урона, шанс удара молнией. Кольцо: +скорость.", "+10% damage, chance of lightning. Ring: +speed."),
 "poison": ("Отравляет надолго. Кольцо: обычные бонусы.", "Long poison. Ring: base bonuses."),
 "shadow": ("Иссушение и тьма. Кольцо: +урон.", "Wither and darkness. Ring: +attack."),
 "earth": ("+15% урона, подбрасывает и замедляет. Кольцо: +броня.", "+15% damage, launches and slows. Ring: +armor."),
 "wind": ("Сильно отбрасывает. Кольцо: +скорость.", "Strong knockback. Ring: +speed."),
 "light": ("Подсвечивает; ×1.8 урона по нежити. Кольцо: +здоровье.", "Glowing; ×1.8 vs undead. Ring: +health."),
 "life": ("Лечит тебя на 20% урона. Кольцо: много здоровья.", "Heals you for 20% of damage. Ring: lots of health."),
 "moon": ("Ночью ×1.4 урона, слабость. Кольцо: +здоровье.", "×1.4 damage at night, weakness. Ring: +health."),
}
for k, (r, e) in ADESC.items(): put(f"aspect.{M}.{k}.desc", r, e)

SCR2 = {
 "form": ("Форма души %s/10", "Soul form %s/10"), "total_years": ("Сумма лет колец:", "Total ring years:"),
 "body": ("Тело мастера", "Master's body"), "stat_hp": ("Здоровье:", "Health:"), "stat_atk": ("Урон:", "Attack:"),
 "stat_arm": ("Броня / стойк.:", "Armor / tough.:"), "stat_spd": ("Скорость:", "Speed:"), "stat_kb": ("Устойчивость:", "Knockback res.:"),
 "hover": ("наведи на кольцо — подробности", "hover a ring for details"),
 "tt_ring": ("Кольцо %s · %s %s", "Ring %s · %s %s"), "tt_from": ("Источник: %s", "Source: %s"),
 "tt_action": ("Действие:", "Effect:"), "tt_cost": ("Стоимость: %s◆ · перезарядка %s с", "Cost: %s◆ · cooldown %ss"),
 "tt_aspect": ("Стихия зверя: ", "Beast element: "), "tt_mutation": ("✦ Мутация: ", "✦ Mutation: "),
 "tt_mult": ("Сила кольца %s", "Ring power %s"), "tt_body": ("Даёт телу:", "Grants your body:"),
 "tt_stats": ("+%s здоровья · +%s урона · +%s брони · +%s силы души", "+%s health · +%s attack · +%s armor · +%s soul power"),
 "tt_bone_empty": ("Слот пуст — добудь кость души у зверя 10 000+ лет.", "Empty — get a soul bone from a 10,000+ year beast."),
 "form_2": ("20 ур. — когти и знаки на руках", "Lv 20 — claws and marks on the arms"),
 "form_3": ("30 ур. — огоньки души кружат вокруг", "Lv 30 — soul motes orbit you"),
 "form_4": ("40 ур. — вихрь энергии окутывает тело", "Lv 40 — an energy swirl wraps your body"),
 "form_5": ("50 ур. — гребень/рога души, больше облик", "Lv 50 — soul crest/horns, bigger form"),
 "form_6": ("60 ур. — призрачные копии оружия за спиной", "Lv 60 — phantom weapon copies behind you"),
 "form_8": ("80 ур. — нимб с иероглифами", "Lv 80 — a glyph halo"),
 "form_10": ("100 ур. — крылья света", "Lv 100 — wings of light"),
 "pill_book": ("Трактат алхимика", "Alchemist's Treatise"),
}
for k, (r, e) in SCR2.items(): put(f"screen.{M}.{k}", r, e)
BOOK = {
 "intro_1": ("1. Поставь котёл алхимии над огнём: костёр, лава, магма или огонь.", "1. Place the Alchemy Cauldron over heat: campfire, lava, magma or fire."),
 "intro_2": ("2. Вылей в котёл ведро воды.", "2. Pour a water bucket into it."),
 "intro_3": ("3. Клади ингредиенты по одному (ПКМ), до шести.", "3. Add ingredients one by one (right-click), up to six."),
 "intro_4": ("4. Пустой рукой ПКМ — начнётся варка (10 секунд).", "4. Right-click with an empty hand to brew (10 seconds)."),
 "intro_5": ("5. Не дай огню погаснуть — иначе всё сгорит.", "5. Keep the fire burning or the brew is ruined."),
 "intro_6": ("Shift+ПКМ — достать последний ингредиент.", "Shift+right-click takes the last ingredient back."),
 "grades": ("Ранги пилюль", "Pill grades"),
 "quality": ("Ранг зависит от качества: чем старше ядро зверя и больше ингредиентов, тем лучше.", "Grade depends on quality: older beast cores and more ingredients are better."),
 "quality_2": ("Уровень и врождённая сила алхимика тоже повышают ранг. Божественная пилюля — ×6!", "The alchemist's level and innate power also help. A Divine pill is ×6!"),
 "ingredients": ("Ингредиенты:", "Ingredients:"), "result": ("Результат", "Result"),
 "r.soul_power": ("Лунная орхидея и любое ядро зверя.", "Moon Orchid and any beast core."),
 "r.soul_power.extra": ("Добавь кристаллы и старшие ядра для высшего ранга.", "Add crystals and older cores for a higher grade."),
 "r.recovery": ("Кровавый женьшень и любой второй ингредиент.", "Blood Ginseng and any second ingredient."),
 "r.recovery.extra": ("Лучшая пилюля перед боем с древним зверем.", "Best before fighting an ancient beast."),
 "r.tempering": ("Снежная хризантема и кровь зверя духа.", "Snow Chrysanthemum and spirit beast blood."),
 "r.tempering.extra": ("Кровь падает со зверей 1000+ лет.", "Blood drops from 1000+ year beasts."),
 "r.meridian": ("Ледяной лотос и фиолетовое (или старше) ядро.", "Ice Lotus and a purple (or older) core."),
 "r.meridian.extra": ("Шанс поднять врождённую силу души!", "Chance to raise innate soul power!"),
 "r.breakthrough": ("Огненная лилия, небесный пион и чёрное (или красное) ядро.", "Flame Lily, Sky Peony and a black (or red) core."),
 "r.breakthrough.extra": ("Позволяет поглотить кольцо намного старше своего предела.", "Lets you absorb a ring far older than your limit."),
}
for k, (r, e) in BOOK.items(): put(f"book.{M}.{k}", r, e)
put(f"tooltip.{M}.pill_book", "ПКМ — открыть рецепты пилюль", "Right-click to read pill recipes")

json.dump(ru, open(os.path.join(A, "ru_ru.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)
json.dump(en, open(os.path.join(A, "en_us.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print(len(ru), "keys (v3)")
