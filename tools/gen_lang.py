import json, os
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
A = os.path.join(ROOT, "src/main/resources/assets/soulcontinent/lang")
os.makedirs(A, exist_ok=True)
M = "soulcontinent"

SOULS = {
 "none": ("Нет", "None"),
 "moon_wolf": ("Лунный Волк", "Moon Wolf"), "flame_tiger": ("Пламенный Тигр", "Flame Tiger"),
 "jade_serpent": ("Нефритовый Змей", "Jade Serpent"), "thunder_bear": ("Громовой Медведь", "Thunder Bear"),
 "frost_lily": ("Ледяная Лилия", "Frost Lily"), "ghost_vine": ("Призрачная Лоза", "Ghost Vine"),
 "crush_hammer": ("Сокрушающий Молот", "Crushing Hammer"), "shadow_blade": ("Теневой Клинок", "Shadow Blade"),
 "star_mirror": ("Звёздное Зеркало", "Star Mirror"), "rusty_hoe": ("Ржавая Мотыга", "Rusty Hoe"),
 "wild_grass": ("Дикая Трава", "Wild Grass"),
}
SKILLS = {
 "moon_wolf": [("Лунный рывок", "Lunar Dash"), ("Вой полной луны", "Full Moon Howl"), ("Лунная ярость", "Lunar Fury"),
               ("Серебряные полумесяцы", "Silver Crescents"), ("Шаг лунной тени", "Moonshadow Step"), ("Ночь без рассвета", "Dawnless Night"),
               ("Истинное тело: Лунный Волк", "True Body: Moon Wolf"), ("Падение луны", "Moonfall"), ("Затмение", "Eclipse")],
 "flame_tiger": [("Тигриный бросок", "Tiger Pounce"), ("Пламенное дыхание", "Flame Breath"), ("Ярость тигра", "Tiger Rage"),
                 ("Рёв повелителя", "Sovereign Roar"), ("Огненный удар лапой", "Blazing Paw"), ("Пылающая шкура", "Burning Hide"),
                 ("Истинное тело: Пламенный Тигр", "True Body: Flame Tiger"), ("Огненное поле", "Field of Flames"), ("Падающее солнце", "Falling Sun")],
 "jade_serpent": [("Нефритовый плевок", "Jade Spit"), ("Ядовитый туман", "Venom Mist"), ("Объятие змея", "Serpent's Embrace"),
                  ("Скольжение", "Slither"), ("Громовой клык", "Thunder Fang"), ("Нефритовая чешуя", "Jade Scales"),
                  ("Истинное тело: Нефритовый Змей", "True Body: Jade Serpent"), ("Болото тысячи змей", "Mire of a Thousand Serpents"), ("Гнев небесного змея", "Wrath of the Sky Serpent")],
 "thunder_bear": [("Громовая лапа", "Thunder Paw"), ("Рёв бури", "Storm Roar"), ("Каменная шкура", "Stone Hide"),
                  ("Сотрясение земли", "Earthquake"), ("Грозовой разряд", "Storm Discharge"), ("Берсерк", "Berserk"),
                  ("Истинное тело: Громовой Медведь", "True Body: Thunder Bear"), ("Грозовой купол", "Storm Dome"), ("Небесный гром", "Heavenly Thunder")],
 "frost_lily": [("Ледяной лепесток", "Frost Petal"), ("Морозные оковы", "Frost Shackles"), ("Роса лилии", "Lily Dew"),
                ("Цветение инея", "Rime Bloom"), ("Ледяной кокон", "Ice Cocoon"), ("Метель лепестков", "Petal Blizzard"),
                ("Истинное тело: Ледяная Лилия", "True Body: Frost Lily"), ("Вечная зима", "Eternal Winter"), ("Ледяной век", "Ice Age")],
 "ghost_vine": [("Опутывание", "Entangle"), ("Сок жизни", "Lifesap"), ("Ядовитые шипы", "Venom Thorns"),
                ("Шипастые побеги", "Thorn Shoots"), ("Стена лоз", "Vine Wall"), ("Иссушение", "Wither"),
                ("Истинное тело: Призрачная Лоза", "True Body: Ghost Vine"), ("Лес призрачных лоз", "Ghostvine Forest"), ("Древо гибели", "Tree of Ruin")],
 "crush_hammer": [("Тяжёлый удар", "Heavy Blow"), ("Удар по земле", "Ground Smash"), ("Сила горы", "Mountain Might"),
                  ("Звон молота", "Hammer Peal"), ("Таран", "Battering Charge"), ("Несокрушимость", "Unbreakable"),
                  ("Истинное тело: Сокрушающий Молот", "True Body: Crushing Hammer"), ("Громовой молот", "Thunder Hammer"), ("Удар, раскалывающий небо", "Sky-Splitting Strike")],
 "shadow_blade": [("Режущая тень", "Cutting Shadow"), ("Теневой шаг", "Shadow Step"), ("Веер клинков", "Blade Fan"),
                  ("Метка смерти", "Death Mark"), ("Танец клинков", "Blade Dance"), ("Отравленная сталь", "Poisoned Steel"),
                  ("Истинное тело: Теневой Клинок", "True Body: Shadow Blade"), ("Царство теней", "Realm of Shadows"), ("Тысяча клинков", "Thousand Blades")],
 "star_mirror": [("Отражённый свет", "Reflected Light"), ("Звёздный щит", "Star Shield"), ("Зеркало слабости", "Mirror of Weakness"),
                 ("Обратное отражение", "Reversal"), ("Благословение звёзд", "Starblessing"), ("Звёздный луч", "Star Ray"),
                 ("Истинное тело: Звёздное Зеркало", "True Body: Star Mirror"), ("Звёздное небо", "Starry Sky"), ("Звездопад", "Starfall")],
 "rusty_hoe": [("Удар мотыгой", "Hoe Strike"), ("Взрыхление", "Tilling"), ("Крестьянская сила", "Farmer's Strength"),
               ("Упорство", "Perseverance"), ("Окрик", "Shout"), ("Отдых в поле", "Field Rest"),
               ("Истинное тело: Ржавая Мотыга", "True Body: Rusty Hoe"), ("Поле урожая", "Harvest Field"), ("Последняя жатва", "Final Harvest")],
 "wild_grass": [("Цепкая трава", "Clinging Grass"), ("Целебный сок", "Healing Sap"), ("Жгучая крапива", "Stinging Nettle"),
                ("Травяной щит", "Grass Shield"), ("Семена-иглы", "Needle Seeds"), ("Увядание", "Fading"),
                ("Истинное тело: Дикая Трава", "True Body: Wild Grass"), ("Бескрайний луг", "Endless Meadow"), ("Буйство трав", "Rampant Growth")],
}
EFFECTS = {
 "dash_strike": ("рывок-удар", "dash strike"), "roar": ("рык: отбрасывание, слабость", "roar: knockback, weakness"),
 "empower": ("усиление: сила, скорость", "empower: strength, speed"), "bolt": ("снаряд души", "soul bolt"),
 "barrage": ("веер снарядов", "barrage"), "blink": ("телепорт-шаг", "blink"), "slam": ("ударная волна", "shockwave"),
 "root": ("опутывание, яд", "root, poison"), "heal": ("лечение союзников", "heal allies"), "shield": ("щит, поглощение", "shield, absorption"),
 "lightning": ("молнии по целям", "chain lightning"), "frost_nova": ("ледяная вспышка", "frost nova"), "poison_cloud": ("ядовитое облако", "poison cloud"),
 "flame_burst": ("конус пламени", "flame cone"), "weaken": ("метка: слабость, иссушение", "mark: weakness, wither"),
 "reflect": ("отражение урона", "damage reflect"), "tool_strike": ("мощный удар орудием", "heavy weapon strike"),
 "domain": ("домен: поле силы", "domain field"), "true_body": ("истинное тело боевой души", "martial soul true body"),
 "meteor": ("абсолютный удар с небес", "ultimate strike from the sky"),
}
RANKS = [("Не пробуждён", "Unawakened"), ("Ученик души", "Soul Apprentice"), ("Мастер души", "Soul Master"), ("Великий мастер души", "Great Soul Master"),
         ("Старейшина души", "Soul Elder"), ("Предок души", "Soul Ancestor"), ("Король души", "Soul King"), ("Император души", "Soul Emperor"),
         ("Святой души", "Soul Saint"), ("Владыка душ", "Soul Sovereign"), ("Титулованный Владыка", "Titled Sovereign"), ("Бог", "God")]
REGIONS = {
 "abyssal_sea": ("Бездонное море", "Abyssal Sea"), "eastern_sea": ("Восточное море", "Eastern Sea"), "coast": ("Побережье", "Coast"),
 "river": ("Река", "River"), "imperial_plains": ("Империя Тяньлань", "Tianlan Empire"), "eastern_plains": ("Империя Синхуа", "Xinghua Empire"),
 "sunset_woods": ("Закатный лес", "Sunset Woods"), "starbeast_forest_outer": ("Лес Звёздных Зверей", "Starbeast Forest"),
 "starbeast_forest_inner": ("Великий Лес Звёздных Зверей", "Great Starbeast Forest"), "starbeast_forest_core": ("Сердце Леса", "Heart of the Forest"),
 "life_lake": ("Озеро Жизни", "Lake of Life"), "thunder_peaks": ("Громовые пики", "Thunder Peaks"), "frozen_north": ("Ледяные пустоши", "Frozen Wastes"),
 "ash_valley": ("Пепельная долина", "Ash Valley"), "holy_plateau": ("Плато Храма Душ", "Soul Temple Plateau"), "poison_marsh": ("Ядовитые топи", "Poison Marsh"),
 "sea_temple_isle": ("Остров Морского Храма", "Sea Temple Isle"), "golden_sands": ("Золотые пески", "Golden Sands"), "jade_hills": ("Нефритовые холмы", "Jade Hills"),
 "capital_west": ("Столица Тяньлань", "Tianlan Capital"), "capital_east": ("Столица Синхуа", "Xinghua Capital"), "village_start": ("Город Истоков", "Source Town"),
 "border_town": ("Город Звёздной Границы", "Starborder Town"), "holy_city": ("Святой город Храма Душ", "Holy City of the Soul Temple"),
 "ash_city": ("Город Пепла", "City of Ash"), "port_city": ("Город Восточных Волн", "Eastwave Port"), "soul_city": ("Город", "City"),
 "great_forest": ("Великий Лес Звёздных Зверей", "Great Starbeast Forest"), "sunset_forest": ("Закатный лес", "Sunset Forest"),
 "mist_forest": ("Лес Туманных Пиков", "Misty Peak Forest"), "scarlet_forest": ("Алый лес", "Scarlet Forest"),
 "sunset_depths": ("Чаща Закатного леса", "Sunset Depths"), "mist_depths": ("Чаща Туманного леса", "Mist Depths"), "scarlet_depths": ("Чаща Алого леса", "Scarlet Depths"),
}
BONES = {"head": ("Черепная кость души", "Skull Soul Bone"), "torso": ("Торсовая кость души", "Torso Soul Bone"),
         "left_arm": ("Кость левой руки", "Left Arm Soul Bone"), "right_arm": ("Кость правой руки", "Right Arm Soul Bone"),
         "left_leg": ("Кость левой ноги", "Left Leg Soul Bone"), "right_leg": ("Кость правой ноги", "Right Leg Soul Bone"),
         "external": ("Внешняя кость души", "External Soul Bone")}
BONE_SKILLS = {"head": ("Взор души: все существа подсвечены, враги рядом оглушены", "Soul Sight: reveal all creatures, stun nearby foes"),
               "torso": ("Тело вечной кости: почти неуязвимость на 5 секунд", "Eternal Bone Body: near invulnerability for 5s"),
               "left_arm": ("Когти разрыва: три костяных когтя рассекают всё впереди", "Rending Claws: three bone claws slash ahead"),
               "right_arm": ("Удар горы: призрачный кулак отбрасывает врагов", "Mountain Fist: a phantom fist blasts foes away"),
               "left_leg": ("Шаг ветра: рывок; пассивно — двойной прыжок", "Wind Step: dash; passive double jump"),
               "right_leg": ("Громовой топот: прыжок и удар с молниями при приземлении", "Thunder Stomp: leap and lightning slam on landing"),
               "external": ("Внешняя кость: крылья (полёт), паучьи лапы (лазание), хвост, рога или панцирь", "External bone: wings (flight), spider legs (climb), tail, horns or shell")}
BONE_TIPS = {"head": ("+ сила души, + здоровье", "+ soul power, + health"), "torso": ("+ много здоровья, + стойкость брони", "+ lots of health, + toughness"),
             "left_arm": ("+ урон", "+ attack damage"), "right_arm": ("+ урон", "+ attack damage"), "left_leg": ("+ скорость", "+ speed"),
             "right_leg": ("+ скорость", "+ speed"), "external": ("+ броня, + стойкость; планирование: Shift в воздухе", "+ armor; glide: Shift in air")}
BEASTS = {"moon_rabbit": ("Лунный кролик", "Moon Rabbit"), "moon_wolf": ("Лунный волк", "Moon Wolf"), "flame_tiger": ("Пламенный тигр", "Flame Tiger"),
          "shadow_leopard": ("Теневой леопард", "Shadow Leopard"), "blaze_lion": ("Пылающий лев", "Blaze Lion"), "spirit_fox": ("Духовная лиса", "Spirit Fox"),
          "mist_deer": ("Туманный олень", "Mist Deer"), "iron_boar": ("Железноклыкий вепрь", "Ironfang Boar"), "rock_bull": ("Скальный бык", "Rock Bull"),
          "crystal_rhino": ("Хрустальный носорог", "Crystal Rhino"), "thunder_bear": ("Громовой медведь", "Thunder Bear"), "stone_turtle": ("Каменная черепаха", "Stone Turtle"),
          "mountain_ape": ("Горная обезьяна", "Mountain Ape"), "jade_serpent": ("Нефритовый змей", "Jade Serpent"), "abyss_centipede": ("Бездонная многоножка", "Abyss Centipede"),
          "ghost_spider": ("Призрачный паук", "Ghost Spider"), "blood_scorpion": ("Кровавый скорпион", "Blood Scorpion"), "flame_crane": ("Огненный журавль", "Flame Crane"),
          "storm_eagle": ("Грозовой орёл", "Storm Eagle"), "frost_owl": ("Морозная сова", "Frost Owl")}

ru, en = {}, {}
def put(k, r, e): ru[k] = r; en[k] = e

put("itemGroup.soulcontinent", "Континент Душ", "Soul Continent")
put("generator.soulcontinent.soul_continent", "Континент Душ", "Soul Continent")
for k, (r, e) in SOULS.items(): put(f"soul.{M}.{k}", r, e)
for s, lst in SKILLS.items():
    for i, (r, e) in enumerate(lst): put(f"skill.{M}.{s}.{i + 1}", r, e)
for k, (r, e) in EFFECTS.items(): put(f"effect.{M}.{k}", r, e)
for i, (r, e) in enumerate(RANKS): put(f"rank.{M}.{i}", r, e)
for k, (r, e) in REGIONS.items(): put(f"region.{M}.{k}", r, e)
for k, (r, e) in BONES.items():
    put(f"bone.{M}.{k}", r, e)
    put(f"item.{M}.soul_bone_{k}", r, e)
    put(f"tooltip.{M}.bone.{k}", *BONE_TIPS[k])
for k, (r, e) in BONE_SKILLS.items(): put(f"boneskill.{M}.{k}", r, e)
for k, (r, e) in BEASTS.items():
    put(f"entity.{M}.{k}", r, e)
    put(f"item.{M}.{k}_spawn_egg", f"Яйцо призыва: {r}", f"{e} Spawn Egg")
for k, (r, e) in REGIONS.items():
    put(f"biome.{M}.{k}", r, e)
for i, r in enumerate(["Белое (10+ лет)", "Жёлтое (100+ лет)", "Фиолетовое (1000+ лет)", "Чёрное (10000+ лет)", "Красное (100000+ лет)"]):
    put(f"ring.{M}.tier.{i}", r, ["White (10+ years)", "Yellow (100+ years)", "Purple (1000+ years)", "Black (10000+ years)", "Red (100000+ years)"][i])
for k, (r, e) in {"beast": ("Звериная душа", "Beast soul"), "plant": ("Растительная душа", "Plant soul"), "tool": ("Орудийная душа", "Tool soul"), "none": ("—", "—")}.items():
    put(f"kind.{M}.{k}", r, e)

T = [
 ("block", "awakening_altar", "Алтарь пробуждения", "Awakening Altar"),
 ("block", "soul_stone", "Камень души", "Soul Stone"),
 ("block", "soul_stone_glowing", "Светящийся камень души", "Glowing Soul Stone"),
 ("block", "moon_orchid", "Лунная орхидея", "Moon Orchid"),
 ("block", "blood_ginseng", "Кровавый женьшень", "Blood Ginseng"),
 ("block", "ice_lotus", "Ледяной лотос", "Ice Lotus"),
 ("block", "flame_lily", "Огненная лилия", "Flame Lily"),
 ("item", "soul_orb", "Сфера измерения души", "Soul Measuring Orb"),
 ("item", "beast_hide", "Шкура зверя духа", "Spirit Beast Hide"),
 ("item", "beast_blood", "Кровь зверя духа", "Spirit Beast Blood"),
 ("item", "beast_meat", "Мясо зверя духа", "Spirit Beast Meat"),
 ("item", "cooked_beast_meat", "Жареное мясо зверя духа", "Cooked Spirit Beast Meat"),
 ("item", "soul_crystal", "Кристалл души", "Soul Crystal"),
 ("item", "soul_scroll", "Свиток Судьбы", "Scroll of Fate"),
 ("item", "copper_soul_coin", "Медная монета душ", "Copper Soul Coin"),
 ("item", "silver_soul_coin", "Серебряная монета душ", "Silver Soul Coin"),
 ("item", "gold_soul_coin", "Золотая монета душ", "Gold Soul Coin"),
 ("item", "beast_core_white", "Белое ядро зверя духа", "White Beast Core"),
 ("item", "beast_core_yellow", "Жёлтое ядро зверя духа", "Yellow Beast Core"),
 ("item", "beast_core_purple", "Фиолетовое ядро зверя духа", "Purple Beast Core"),
 ("item", "beast_core_black", "Чёрное ядро зверя духа", "Black Beast Core"),
 ("item", "beast_core_red", "Красное ядро зверя духа", "Red Beast Core"),
 ("item", "soul_power_pill", "Пилюля силы души", "Soul Power Pill"),
 ("item", "meridian_pill", "Пилюля очищения меридиан", "Meridian Cleansing Pill"),
 ("item", "recovery_pill", "Пилюля восстановления", "Recovery Pill"),
 ("item", "spirit_blade", "Клинок из стали духа", "Spirit Steel Blade"),
 ("item", "throwing_needles", "Метательные иглы", "Throwing Needles"),
 ("item", "beast_hide_helmet", "Шлем из шкуры зверя духа", "Beast Hide Helmet"),
 ("item", "beast_hide_chestplate", "Доспех из шкуры зверя духа", "Beast Hide Chestplate"),
 ("item", "beast_hide_leggings", "Поножи из шкуры зверя духа", "Beast Hide Leggings"),
 ("item", "beast_hide_boots", "Сапоги из шкуры зверя духа", "Beast Hide Boots"),
 ("block", "sky_peony", "Небесный пион", "Sky Peony"),
 ("block", "ghost_mushroom", "Призрачный гриб", "Ghost Mushroom"),
 ("block", "snow_chrysanthemum", "Снежная хризантема", "Snow Chrysanthemum"),
 ("block", "sun_grass", "Солнечная трава", "Sun Grass"),
 ("block", "spirit_log", "Бревно духовного дерева", "Spirit Log"),
 ("block", "spirit_planks", "Доски духовного дерева", "Spirit Planks"),
 ("block", "spirit_leaves_azure", "Лазурная духовная листва", "Azure Spirit Leaves"),
 ("block", "spirit_leaves_violet", "Фиолетовая духовная листва", "Violet Spirit Leaves"),
 ("block", "spirit_leaves_gold", "Золотая духовная листва", "Golden Spirit Leaves"),
 ("block", "spirit_leaves_crimson", "Алая духовная листва", "Crimson Spirit Leaves"),
 ("block", "spirit_grass", "Духовная трава", "Spirit Grass"),
 ("entity", "thrown_needle", "Метательная игла", "Throwing Needle"),
 ("item", "soul_hammer", "Проекция: Молот", "Projection: Hammer"),
 ("item", "soul_blade", "Проекция: Клинок", "Projection: Blade"),
 ("item", "soul_mirror", "Проекция: Зеркало", "Projection: Mirror"),
 ("item", "soul_lily", "Проекция: Лилия", "Projection: Lily"),
 ("item", "soul_vine", "Проекция: Лоза", "Projection: Vine"),
 ("item", "soul_hoe", "Проекция: Мотыга", "Projection: Hoe"),
 ("entity", "soul_ring", "Кольцо души", "Soul Ring"),
 ("entity", "soul_bolt", "Снаряд души", "Soul Bolt"),
 ("entity", "shockwave", "Ударная волна", "Shockwave"),
]
for kind, k, r, e in T: put(f"{kind}.{M}.{k}", r, e)

MSG = {
 "already_awakened": ("Твоя боевая душа уже пробуждена.", "Your martial soul is already awakened."),
 "awakening_start": ("Алтарь отзывается… Сосредоточься и не двигайся!", "The altar resonates… stay still!"),
 "innate": ("Врождённая сила души: %s", "Innate soul power: %s"),
 "awakened": ("Боевая душа пробуждена: %s. Врождённая сила души — %s.", "Martial soul awakened: %s. Innate soul power: %s."),
 "full_innate": ("%s пробудил(а) ПОЛНУЮ врождённую силу души!", "%s awakened FULL innate soul power!"),
 "no_innate": ("Врождённой силы души нет… Путь мастера почти закрыт, но травы и упорство творят чудеса.", "No innate soul power… The path is nearly closed, but herbs and persistence work wonders."),
 "meditate_start": ("Медитация: сила души течёт по меридианам.", "Meditation: soul power flows."),
 "meditate_stop": ("Медитация прервана.", "Meditation stopped."),
 "bottleneck": ("Уровень %s — предел! Нужно кольцо души.", "Level %s — bottleneck! You need a soul ring."),
 "level_up": ("Сила души: уровень %s", "Soul power: level %s"),
 "new_rank": ("Новый ранг мастера души", "New soul master rank"),
 "need_ring": ("Уровень %s: чтобы расти дальше, убей зверя духа и поглоти его кольцо (предел возраста — %s лет).", "Level %s: slay a spirit beast and absorb its ring (age limit — %s years)."),
 "not_awakened": ("Сначала пробуди боевую душу на алтаре.", "Awaken your martial soul at an altar first."),
 "max_rings": ("У тебя уже 9 колец души.", "You already have 9 soul rings."),
 "level_too_low": ("Для следующего кольца нужен уровень %s.", "Next ring requires level %s."),
 "ring_too_strong": ("ОПАСНО! Кольцо %s лет превышает твой предел (%s). Тело может не выдержать!", "DANGER! A %s-year ring exceeds your limit (%s). Your body may not endure!"),
 "absorb_start": ("Поглощение кольца души (%s лет)… Не двигайся.", "Absorbing soul ring (%s years)… stay still."),
 "absorb_fail": ("Энергия кольца разорвала меридианы! Поглощение провалено.", "The ring's energy tore your meridians! Absorption failed."),
 "absorb_cancel": ("Поглощение прервано.", "Absorption interrupted."),
 "ring_title": ("%s-е кольцо души!", "Soul ring #%s!"),
 "ring_sub": ("%s лет · новый навык: %s", "%s years · new skill: %s"),
 "no_rings": ("У тебя нет колец души.", "You have no soul rings."),
 "release_first": ("Сначала выпусти боевую душу (V).", "Release your martial soul first (V)."),
 "cooldown": ("Перезарядка: %s с", "Cooldown: %ss"),
 "no_mana": ("Не хватает силы души.", "Not enough soul power."),
 "skill_used": ("%s-й навык: %s", "Skill %s: %s"),
 "bone_drop": ("Из тела зверя выпала КОСТЬ ДУШИ!", "A SOUL BONE dropped from the beast!"),
 "bone_slot_taken": ("Этот слот кости души уже занят.", "This soul bone slot is taken."),
 "bone_fused": ("Кость души слилась с телом: %s (%s лет).", "Soul bone fused: %s (%s years)."),
 "innate_up": ("Ледяной лотос очистил меридианы! Врождённая сила души: %s", "The Ice Lotus purified your meridians! Innate soul power: %s"),
 "orb_dark": ("Сфера тусклая — боевая душа не пробуждена.", "The orb is dark — no awakened martial soul."),
 "orb_header": ("— Сфера измерения души —", "— Soul Measuring Orb —"),
 "orb_soul": ("Боевая душа: %s", "Martial soul: %s"),
 "orb_innate": ("Врождённая сила души: %s / 10", "Innate soul power: %s / 10"),
 "orb_level": ("Уровень %s · %s", "Level %s · %s"),
 "orb_ring": ("Кольцо %s: %s лет — %s", "Ring %s: %s years — %s"),
 "orb_limit": ("Предел следующего кольца: %s лет", "Next ring limit: %s years"),
 "no_bones": ("У тебя нет костей души.", "You have no soul bones."),
 "typical_age": (" · обычный возраст зверей здесь ~%s лет", " · typical beast age here ~%s years"),
 "tier": (" · ярус зверей %s", " · beast tier %s"),
}
for k, (r, e) in MSG.items(): put(f"msg.{M}.{k}", r, e)
put(f"beast.{M}.years", "%s лет", "%s years")
put(f"beast.{M}.years_short", "лет", "yrs")

HUD = {"awakening": ("✦ Пробуждение боевой души… ✦", "✦ Awakening martial soul… ✦"), "need_ring": ("нужно кольцо", "ring needed"),
       "cost": ("%s◆", "%s◆"), "released": ("◈ Боевая душа выпущена", "◈ Martial soul released"),
       "true_body": ("☀ Истинное тело: %s с", "☀ True Body: %ss"), "domain": ("◎ Домен: %s с", "◎ Domain: %ss"),
       "meditating": ("☯ Медитация", "☯ Meditating"), "absorbing": ("Поглощение кольца %s лет", "Absorbing %s-year ring"),
       "danger": ("! ТЕЛО НЕ ВЫДЕРЖИВАЕТ !", "! YOUR BODY CAN'T HOLD !")}
for k, (r, e) in HUD.items(): put(f"hud.{M}.{k}", r, e)

SCR = {"soul": ("Мастер души", "Soul Master"), "not_awakened": ("Боевая душа не пробуждена", "Martial soul not awakened"),
       "find_altar": ("Найди Алтарь пробуждения в святилище деревни", "Find an Awakening Altar in a village shrine"),
       "rank": ("Ранг:", "Rank:"), "level": ("Уровень:", "Level:"), "innate": ("Врождённая сила:", "Innate power:"),
       "mana": ("Сила души:", "Soul power:"), "xp": ("Культивация:", "Cultivation:"), "limit": ("Предел кольца:", "Ring limit:"),
       "tempering": ("Закалка тела:", "Body tempering:"), "kills": ("Убито зверей:", "Beasts slain:"),
       "bones": ("Кости души", "Soul Bones"), "rings": ("Кольца души и навыки", "Soul Rings & Skills"),
       "ring_locked": ("Кольцо %s — с уровня %s", "Ring %s — from level %s"),
       "keys": ("V — душа · R — навык · G/Z — кольцо · B — кость · H — след. кость · N — медитация · M — карта", "V soul · R skill · G/Z ring · B bone · H next bone · N meditate · M map"),
       "scroll": ("Свиток Судьбы", "Scroll of Fate"), "apply": ("Применить", "Apply"), "add_ring": ("+ кольцо", "+ ring"),
       "clear_rings": ("Убрать кольца", "Clear rings"), "add_bone": ("+ кость души", "+ soul bone"), "clear_bones": ("Убрать кости", "Clear bones"),
       "reset": ("Сбросить всё", "Reset all"),
       "map": ("Карта Континента Душ", "Map of the Soul Continent"), "you": ("Ты здесь", "You"),
       "not_on_continent": ("Этот мир создан не как Континент Душ (создай новый мир)", "This world wasn't generated as the Soul Continent (create a new world)"),
       "legend": ("Чем глубже в Лес Звёздных Зверей, тем древнее звери", "The deeper into the Starbeast Forest, the older the beasts")}
for k, (r, e) in SCR.items(): put(f"screen.{M}.{k}", r, e)

KEYS = {"release": ("Выпустить / спрятать боевую душу", "Release / recall martial soul"), "cast": ("Использовать навык кольца", "Use ring skill"),
        "next": ("Следующее кольцо", "Next ring"), "prev": ("Предыдущее кольцо", "Previous ring"), "meditate": ("Медитация (культивация)", "Meditate (cultivate)"),
        "screen": ("Экран мастера души", "Soul master screen"), "map": ("Карта континента", "Continent map"),
        "bone": ("Способность кости души", "Soul bone skill"), "next_bone": ("Следующая кость души", "Next soul bone")}
for k, (r, e) in KEYS.items(): put(f"key.{M}.{k}", r, e)
put("key.categories.soulcontinent", "Континент Душ", "Soul Continent")

TIPS = {"herb.moon_orchid": ("Съесть: много опыта силы души, полная сила души, ночное зрение", "Eat: soul power XP, full soul power, night vision"),
        "herb.blood_ginseng": ("Съесть: полное исцеление, регенерация, закалка тела", "Eat: full heal, regeneration, body tempering"),
        "herb.ice_lotus": ("Легендарная трава: сильная закалка, шанс +1 врождённой силы души", "Legendary herb: strong tempering, chance of +1 innate power"),
        "herb.flame_lily": ("Съесть: огнестойкость, сила, закалка тела", "Eat: fire resistance, strength, tempering"),
        "beast_meat": ("Немного силы души и закалки тела", "A little soul power and body tempering"),
        "bone_age": ("Возраст: %s лет", "Age: %s years"), "bone_use": ("ПКМ — слить кость с телом", "Right-click to fuse with your body"),
        "soul_orb": ("ПКМ — измерить боевую душу", "Right-click to measure your martial soul"),
        "core": ("Ингредиент пилюль; ценится торговцами", "Pill ingredient; traders value it"),
        "pill.soul_power": ("Много опыта силы души", "Lots of soul power XP"),
        "pill.meridian": ("Закалка тела; 50% шанс +1 врождённой силы души", "Body tempering; 50% chance of +1 innate power"),
        "pill.recovery": ("Полное исцеление, сила души, снятие эффектов", "Full heal, soul power, cleanse"),
        "needles": ("ПКМ — бросить веер из трёх игл (яд, замедление)", "Right-click: throw a fan of three needles"),
        "soul_scroll": ("Творческий режим: выбрать боевую душу, уровень, кольца и кости", "Creative: choose martial soul, level, rings and bones"),
        "soul_scroll2": ("ПКМ — открыть", "Right-click to open"),
        "herb.sky_peony": ("Съесть: опыт силы души, медленное падение, прыгучесть", "Eat: soul XP, slow falling, jump boost"),
        "herb.ghost_mushroom": ("Съесть: невидимость, половина силы души", "Eat: invisibility, half soul power"),
        "herb.snow_chrysanthemum": ("Съесть: сопротивление, закалка тела", "Eat: resistance, body tempering"),
        "herb.sun_grass": ("Съесть: немного опыта и сытость", "Eat: a little XP and food")}
for k, (r, e) in TIPS.items(): put(f"tooltip.{M}.{k}", r, e)

json.dump(ru, open(os.path.join(A, "ru_ru.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)
json.dump(en, open(os.path.join(A, "en_us.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print(len(ru), "keys")
