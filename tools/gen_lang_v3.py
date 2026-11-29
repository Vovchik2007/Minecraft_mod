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
 "cauldron_done": ("Котёл вспыхнул! Получено: %s", "The cauldron flares! Obtained: %s"),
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

json.dump(ru, open(os.path.join(A, "ru_ru.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)
json.dump(en, open(os.path.join(A, "en_us.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print(len(ru), "keys (v3)")
