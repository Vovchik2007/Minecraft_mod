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

# ---------------- ранги душ, модификаторы, ульты, отказ
for k, (r, e) in {"trash": ("Мусорная душа", "Trash Soul"), "common": ("Обычная душа", "Common Soul"), "rare": ("Редкая душа", "Rare Soul"),
                  "epic": ("Эпическая душа", "Epic Soul"), "legendary": ("Легендарная душа", "Legendary Soul"), "divine": ("Божественная душа", "Divine Soul")}.items():
    put(f"soulrank.{M}.{k}", r, e)
MODS = {
 "echo": ("Эхо", "Echo", "Через секунду навык повторяется с силой 50%.", "The skill repeats after a second at 50% power."),
 "split": ("Осколки", "Shards", "Каждое попадание разлетается тремя осколками.", "Each hit splits into three shards."),
 "chain": ("Цепь", "Chain", "Урон перескакивает на ещё трёх врагов.", "Damage jumps to three more enemies."),
 "lifesteal": ("Жажда жизни", "Lifesteal", "Лечит на 15% нанесённого урона.", "Heals for 15% of damage dealt."),
 "execute": ("Казнь", "Execute", "+60% урона по врагам с здоровьем ниже 35%.", "+60% damage to enemies below 35% health."),
 "bleed": ("Кровотечение", "Bleed", "Иссушение и урон в течение 4 секунд.", "Wither and damage over 4 seconds."),
 "freeze": ("Оледенение", "Frostbind", "Замораживает цель на 3 секунды.", "Freezes the target for 3 seconds."),
 "stun": ("Оглушение", "Stun", "Оглушает цель на 1.5 секунды.", "Stuns the target for 1.5 seconds."),
 "knockup": ("Подброс", "Launch", "Подбрасывает цель в воздух.", "Launches the target into the air."),
 "vortex": ("Воронка", "Vortex", "Затягивает врагов вокруг цели.", "Pulls nearby enemies to the target."),
 "mark": ("Метка", "Mark", "Метит цель: следующее попадание +30%.", "Marks the target: next hit +30%."),
 "orbit": ("Орбита клинков", "Blade Orbit", "Клинки души кружат вокруг тебя 5 секунд.", "Soul blades orbit you for 5 seconds."),
 "haste": ("Ускорение", "Haste", "После навыка — скорость и спешка.", "Speed and haste after casting."),
 "barrier": ("Барьер", "Barrier", "После навыка — щит поглощения урона.", "An absorption shield after casting."),
 "detonate": ("Отложенный взрыв", "Delayed Blast", "Через 1.5 с в точке каста — взрыв.", "An explosion at the cast point after 1.5 s."),
 "clone": ("Двойник", "Phantom Double", "Призрачный двойник повторяет удар.", "A phantom double repeats the strike."),
 "soulburn": ("Огонь души", "Soulburn", "Поджигает и ослабляет цель.", "Burns and weakens the target."),
 "mana_leech": ("Поглощение силы", "Power Leech", "Каждое попадание восстанавливает силу души.", "Each hit restores soul power."),
}
for k, (r, e, rd, ed) in MODS.items():
    put(f"skillmod.{M}.{k}", r, e)
    put(f"skillmod.{M}.{k}.desc", rd, ed)
put(f"screen.{M}.tt_mod", "Особенность навыка: ", "Skill trait: ")
put(f"screen.{M}.tt_ultimate", "★ Высшая техника: кинематографичный ульт", "★ Ultimate technique: cinematic finisher")
put(f"msg.{M}.soul_rank", "Ранг души: %s", "Soul rank: %s")
put(f"msg.{M}.reroll_offer", "Не нравится душа? Можно один раз отказаться и пробудить другую:", "Don't like your soul? You may refuse it once and awaken another:")
put(f"msg.{M}.reroll_button", "[Отказаться от души]", "[Refuse soul]")
put(f"msg.{M}.reroll_hover", "Один раз, пока нет колец. Новая душа будет другой.", "Once, before any rings. The new soul will differ.")
put(f"msg.{M}.reroll_denied", "Отказаться от души можно только один раз — сразу после первого пробуждения, пока нет колец.", "You can refuse your soul only once, right after the first awakening, before any rings.")
put(f"msg.{M}.reroll_done", "Душа «%s» ушла. Пробудилась новая: %s (врождённая сила %s)", "The %s soul departed. A new one awakened: %s (innate %s)")

# ---------------- рабочие блоки и предметы
ITEMS4 = {
 ("block", "sect_banner"): ("Знамя секты", "Sect Banner", "Аура: регенерация всем рядом (8 блоков)", "Aura: regeneration nearby"),
 ("block", "war_drum"): ("Боевой барабан", "War Drum", "Аура: сила всем рядом", "Aura: strength nearby"),
 ("block", "spirit_fountain"): ("Духовный фонтан", "Spirit Fountain", "Аура: насыщение всем рядом", "Aura: saturation nearby"),
 ("block", "wind_chime"): ("Колокольчики ветра", "Wind Chime", "Аура: скорость всем рядом", "Aura: speed nearby"),
 ("block", "ancestral_tablet"): ("Табличка предков", "Ancestral Tablet", "Аура: удача всем рядом", "Aura: luck nearby"),
 ("block", "lotus_pool"): ("Пруд лотосов", "Lotus Pool", "Аура: лечит всех рядом", "Aura: heals nearby"),
 ("block", "ice_brazier"): ("Ледяная жаровня", "Ice Brazier", "Аура: огнестойкость всем рядом", "Aura: fire resistance nearby"),
 ("block", "herb_planter"): ("Горшок духовных трав", "Spirit Herb Planter", "Сам выращивает духовные травы. ПКМ — собрать", "Grows spirit herbs. Right-click to harvest"),
 ("block", "gathering_array"): ("Массив сбора души", "Soul Gathering Array", "Медитация рядом ×1.5", "Meditation nearby ×1.5"),
 ("block", "core_lamp"): ("Лампа из ядра зверя", "Beast Core Lamp", "Яркий свет", "Bright light"),
 ("block", "return_stone"): ("Нефритовый камень возвращения", "Jade Return Stone", "ПКМ — точка возрождения здесь", "Right-click: set respawn here"),
 ("block", "weapon_rack"): ("Стойка оружия", "Weapon Rack", "Украшение зала", "Hall decoration"),
 ("block", "training_dummy"): ("Тренировочный манекен", "Training Dummy", "Бей — получай опыт и закалку тела", "Hit it to gain XP and body tempering"),
 ("block", "star_globe"): ("Звёздный глобус", "Star Globe", "ПКМ — ярус зверей здесь и ближайший город", "Right-click: beast tier here and nearest city"),
 ("block", "beast_trap"): ("Ловушка для зверей", "Beast Trap", "Сковывает и ранит зверей духа", "Snares and wounds spirit beasts"),
 ("block", "alchemy_shelf"): ("Полка алхимика", "Alchemist's Shelf", "Украшение зала алхимии", "Alchemy hall decoration"),
 ("block", "stone_lantern"): ("Каменный фонарь", "Stone Lantern", "Свет для садов и улиц", "Light for gardens and streets"),
 ("block", "guardian_statue"): ("Статуя стража", "Guardian Statue", "Украшение площадей", "Plaza decoration"),
 ("block", "god_altar"): ("Алтарь наследия бога", "Altar of Divine Legacy", "", ""),
 ("item", "soul_compass"): ("Компас души", "Soul Compass", "ПКМ — направление к ближайшему городу и лесу зверей", "Right-click: nearest city and beast forest"),
 ("item", "beast_tracker"): ("Амулет следопыта", "Tracker Amulet", "ПКМ — подсветить всех зверей в 48 блоках", "Right-click: highlight beasts within 48 blocks"),
 ("item", "appraisal_mirror"): ("Зеркало оценки", "Appraisal Mirror", "ПКМ по зверю — возраст, кольцо, мутация", "Right-click a beast: age, ring, mutation"),
 ("item", "mana_elixir"): ("Эликсир силы души", "Soul Power Elixir", "Восстанавливает 60% силы души", "Restores 60% soul power"),
 ("item", "spirit_wine"): ("Духовное вино", "Spirit Wine", "Опыт силы души (и лёгкое опьянение)", "Soul power XP (and a little dizziness)"),
 ("item", "immortal_peach"): ("Персик бессмертия", "Peach of Immortality", "Полное исцеление и мощный щит", "Full heal and a strong shield"),
 ("item", "dragon_blood"): ("Флакон крови дракона", "Dragon Blood Vial", "3 минуты силы, стойкости и огнестойкости", "3 minutes of strength, resistance and fire resistance"),
 ("item", "bodhi_beads"): ("Чётки бодхи", "Bodhi Beads", "В руке: медитация ×1.3", "In hand: meditation ×1.3"),
 ("item", "jade_pendant"): ("Нефритовый кулон", "Jade Pendant", "В хотбаре: защита при низком здоровье", "In hotbar: protection at low health"),
 ("item", "forest_scroll"): ("Свиток пути в лес", "Forest Path Scroll", "Переносит к краю ближайшего леса зверей", "Teleports to the edge of the nearest beast forest"),
 ("item", "beast_bait"): ("Приманка для зверей", "Beast Bait", "Приманивает зверей духа этого места", "Lures local spirit beasts"),
 ("item", "tomb_map"): ("Карта гробницы бога", "God Tomb Map", "ПКМ — путь к ближайшей гробнице бога", "Right-click: way to the nearest god tomb"),
 ("item", "sea_conch"): ("Раковина Бога Моря", "Sea God's Conch", "5 минут дыхания под водой, силы моря и грации дельфина", "5 minutes of water breathing, conduit power, dolphin's grace"),
 ("item", "phoenix_feather"): ("Перо феникса", "Phoenix Feather", "В инвентаре: спасает от смерти (тратится)", "In inventory: saves you from death (consumed)"),
 ("item", "beast_net"): ("Ловчая сеть", "Hunter's Net", "ПКМ — опутать цель на 8 секунд", "Right-click: entangle a target for 8 seconds"),
 ("item", "thunder_bomb"): ("Бомба громового огня", "Thunderfire Bomb", "Взрыв с молнией в 10 блоках перед тобой", "Explosion with lightning 10 blocks ahead"),
 ("item", "clear_sky_tea"): ("Чай ясного неба", "Clear Sky Tea", "Снимает дурные эффекты, даёт спешку", "Removes bad effects, grants haste"),
 ("item", "shadow_powder"): ("Порошок призрачной тени", "Phantom Shadow Powder", "Минута невидимости", "A minute of invisibility"),
 ("item", "secret_manual"): ("Тайный трактат техники", "Secret Technique Manual", "Много опыта силы души", "Lots of soul power XP"),
 ("item", "jade_flute"): ("Нефритовая флейта", "Jade Flute", "Успокаивает зверей духа рядом", "Calms nearby spirit beasts"),
 ("item", "soul_dart"): ("Метательный дротик", "Soul Dart", "Скрытое оружие: веер из трёх дротиков", "Hidden weapon: a fan of three darts"),
}
for (kind, k), (r, e, tr, te) in ITEMS4.items():
    put(f"{kind}.{M}.{k}", r, e)
    if tr: put(f"tooltip.{M}.util.{k}", tr, te)
for k, r, e in [("soul_pagoda", "Проекция: Пагода", "Projection: Pagoda"), ("soul_kill_sword", "Проекция: Меч Семи Убийств", "Projection: Seven-Kill Sword"),
                ("soul_scythe", "Проекция: Коса", "Projection: Scythe"), ("soul_trident", "Проекция: Трезубец", "Projection: Trident"),
                ("soul_harp", "Проекция: Арфа", "Projection: Harp"), ("soul_eye", "Проекция: Звёздный глаз", "Projection: Star Eye"),
                ("soul_angel_sword", "Проекция: Меч Ангела", "Projection: Angel Sword"), ("soul_sausage", "Проекция: Колбаса", "Projection: Sausage"),
                ("soul_cypress", "Проекция: Кипарис", "Projection: Cypress"), ("soul_silver_grass", "Проекция: Синесеребряная трава", "Projection: Blue Silver Grass")]:
    put(f"item.{M}.{k}", r, e)
for i, (r, e) in enumerate([("Алхимик", "Alchemist"), ("Скупщик зверей", "Beast Trader"), ("Оружейник", "Weaponsmith"),
                            ("Книжник", "Scholar"), ("Чайный мастер", "Tea Master"), ("Ювелир", "Jeweler")]):
    put(f"trader.{M}.{i}", r, e)
put(f"entity.{M}.soul_trader", "Торговец", "Trader")
put(f"entity.{M}.tomb_guardian", "Страж гробницы: %s", "Tomb Guardian: %s")
for k, r, e in [("sky_thunder", "Бог Небесного Грома", "God of Heavenly Thunder"), ("ice_empress", "Ледяная Императрица", "Ice Empress"),
                ("asura", "Бог Асура", "Asura God"), ("sun_king", "Король Солнца", "Sun King"), ("poison_lord", "Повелитель Ядов", "Poison Lord"),
                ("jade_sage", "Нефритовый Мудрец", "Jade Sage")]:
    put(f"god.{M}.{k}", r, e)
for k, r, e in [("east", "восток", "east"), ("southeast", "юго-восток", "southeast"), ("south", "юг", "south"), ("southwest", "юго-запад", "southwest"),
                ("west", "запад", "west"), ("northwest", "северо-запад", "northwest"), ("north", "север", "north"), ("northeast", "северо-восток", "northeast")]:
    put(f"dir.{M}.{k}", r, e)
MSG4 = {
 "planter_growing": ("Травы растут: %s%%", "Herbs growing: %s%%"),
 "return_stone": ("Камень возвращения запомнил тебя: здесь ты возродишься.", "The return stone remembers you: you will respawn here."),
 "globe": ("Звёздный глобус: звери здесь — %s. Ближайший город: %s (%s блоков).", "Star Globe: beasts here — %s. Nearest city: %s (%s blocks)."),
 "rack": ("Оружие мастеров прошлого.", "Weapons of past masters."),
 "compass_city": ("Ближайший город: %s — %s блоков на %s", "Nearest city: %s — %s blocks to the %s"),
 "compass_forest": ("Ближайший лес зверей: %s — %s блоков на %s", "Nearest beast forest: %s — %s blocks to the %s"),
 "tracker": ("Зверей рядом: %s. Сильнейший: %s", "Beasts nearby: %s. Strongest: %s"),
 "appraise": ("%s · %s лет · %s · мутация: %s · здоровье %s", "%s · %s years · %s · mutation: %s · health %s"),
 "phoenix_revive": ("Перо феникса вспыхнуло — ты восстал из пепла!", "The phoenix feather blazes — you rise from the ashes!"),
 "tomb_map": ("Гробница: %s — %s блоков на %s (X %s, Z %s)", "Tomb: %s — %s blocks to the %s (X %s, Z %s)"),
 "legacy_has": ("Ты уже принял наследие: %s. Второе тело не выдержит.", "You already bear a legacy: %s. Your body cannot hold another."),
 "legacy_guardians": ("Стражи гробницы ещё живы — алтарь молчит.", "The tomb guardians still live — the altar is silent."),
 "legacy_level": ("Наследие бога примет лишь мастер 40+ уровня.", "Only a master of level 40+ may accept a god's legacy."),
 "legacy_sub": ("Божественное кольцо и вечное благословение", "A divine ring and an eternal blessing"),
 "legacy_broadcast": ("%s принял наследие: %s!", "%s has accepted the legacy of the %s!"),
 "not_awakened": ("Сначала пробуди боевую душу.", "Awaken your martial soul first."),
}
for k, (r, e) in MSG4.items(): put(f"msg.{M}.{k}", r, e)
put(f"screen.{M}.tt_divine", "Божественное кольцо: наследие «%s» (сила ×2)", "Divine ring: legacy of the %s (power ×2)")
put(f"region.{M}.sea_god_isle", "Остров Бога Моря", "Sea God Island")

# ================================================================ v5
for k, r, e, tr, te in [
 ("eight_petal_lotus", "Восьмилепестковый огненный лотос", "Eight-Petal Fire Lotus", "Редчайшая трава: огромный опыт и закалка", "Rarest herb: huge XP and tempering"),
 ("wind_reed", "Ветряной тростник", "Wind Reed", "Скорость; ингредиент пилюли шага ветра", "Speed; Wind Step pill ingredient"),
 ("star_moss", "Звёздный мох", "Star Moss", "Восстанавливает силу души; пилюля ясного разума", "Restores soul power; Clear Mind pill"),
 ("dragon_fern", "Папоротник драконьей чешуи", "Dragon Scale Fern", "Сила; ингредиент божественной пилюли", "Strength; Divine Essence ingredient"),
 ("jade_ginseng", "Нефритовый женьшень", "Jade Ginseng", "Лечение и опыт; пилюля железной кожи", "Healing and XP; Iron Skin pill"),
 ("frost_crystal_flower", "Морозный кристальник", "Frost Crystal Flower", "Стойкость; пилюля расширения меридиан", "Resistance; Meridian Expansion pill"),
 ("sand_sunbloom", "Солнцецвет песков", "Sand Sunbloom", "Сытость и опыт; пилюля закалки костей", "Food and XP; Bone Forging pill"),
 ("night_poison_lily", "Ночная ядовитая лилия", "Night Poison Lily", "Ядовита, но даёт много опыта", "Poisonous, but gives lots of XP")]:
    put(f"block.{M}.{k}", r, e)
    put(f"tooltip.{M}.herb.{k}", tr, te)
for k, r, e in [("beast_fang", "Клык зверя духа", "Spirit Beast Fang"), ("beast_claw", "Коготь зверя духа", "Spirit Beast Claw"),
                ("spirit_pelt", "Шкура зверя духа", "Spirit Pelt"), ("spirit_feather", "Перо зверя духа", "Spirit Feather"),
                ("serpent_scale", "Чешуя зверя духа", "Spirit Scale"), ("spirit_horn", "Рог зверя духа", "Spirit Horn"),
                ("shell_fragment", "Осколок панциря", "Shell Fragment"), ("spirit_silk", "Духовный шёлк", "Spirit Silk"),
                ("venom_stinger", "Ядовитое жало", "Venom Stinger"), ("ink_sac_abyss", "Мешок чернил бездны", "Abyss Ink Sac"),
                ("sea_pearl", "Жемчужина моря", "Sea Pearl"), ("dragon_scale", "Драконья чешуя", "Dragon Scale"),
                ("phoenix_plume", "Огненное перо феникса", "Phoenix Plume"), ("crystal_shard", "Кристальный осколок зверя", "Beast Crystal Shard")]:
    put(f"item.{M}.{k}", r, e)
put(f"tooltip.{M}.beast_part", "Часть зверя духа: ингредиент пилюль, ценится скупщиками", "Spirit beast part: pill ingredient, valued by traders")
for k, r, e, tr, te in [
 ("clear_mind_pill", "Пилюля ясного разума", "Clear Mind Pill", "clear_mind", "Сила души, спешка, ночное зрение и опыт"),
 ("iron_skin_pill", "Пилюля железной кожи", "Iron Skin Pill", "iron_skin", "Сильная стойкость и поглощение урона"),
 ("wind_step_pill", "Пилюля шага ветра", "Wind Step Pill", "wind_step", "Скорость, прыгучесть и плавное падение"),
 ("meridian_expansion_pill", "Пилюля расширения меридиан", "Meridian Expansion Pill", "meridian_expansion", "Надолго повышает предел возраста кольца"),
 ("bone_forging_pill", "Пилюля закалки костей", "Bone Forging Pill", "bone_forging", "Мощная закалка тела и больше здоровья"),
 ("divine_essence_pill", "Пилюля божественной сущности", "Divine Essence Pill", "divine_essence", "Огромный опыт, шанс +1 врождённой силы")]:
    put(f"item.{M}.{k}", r, e)
    put(f"tooltip.{M}.pill.{tr}", te, te)
BOOK5 = {
 "r.clear_mind": ("Звёздный мох и мешок чернил бездны (или жемчужина моря).", "Star Moss and an Abyss Ink Sac (or Sea Pearl)."),
 "r.iron_skin": ("Нефритовый женьшень и осколок панциря (или чешуя).", "Jade Ginseng and a Shell Fragment (or Scale)."),
 "r.wind_step": ("Ветряной тростник и перо зверя духа.", "Wind Reed and a Spirit Feather."),
 "r.meridian_expansion": ("Морозный кристальник, кристальный осколок и фиолетовое ядро.", "Frost Crystal Flower, Crystal Shard and a purple core."),
 "r.bone_forging": ("Клык или коготь зверя и солнцецвет песков.", "A beast fang or claw and a Sand Sunbloom."),
 "r.divine_essence": ("Восьмилепестковый лотос, папоротник драконьей чешуи и красное ядро.", "Eight-Petal Lotus, Dragon Fern and a red core."),
}
for k, (r, e) in BOOK5.items():
    put(f"book.{M}.{k}", r, e)
    put(f"book.{M}.{k}.extra", "Травы растут в особых биомах и в Парящем городе.", "These herbs grow in special biomes and the Floating City.")
for k, r, e in [("cloud_kirin", "Облачный цилинь", "Cloud Qilin"), ("storm_roc", "Грозовая птица Пэн", "Storm Roc")]:
    put(f"entity.{M}.{k}", r, e)
    put(f"item.{M}.{k}_spawn_egg", f"Яйцо призыва: {r}", f"{e} Spawn Egg")
put(f"entity.{M}.forest_lord", "Повелитель леса: %s (%s)", "Forest Lord: %s (%s)")
put(f"entity.{M}.floating_beast", "Небесный страж: %s", "Sky Warden: %s")
put(f"region.{M}.floating_city", "Парящий город", "Floating City")
M5 = {
 "lord_awakens": ("Земля дрожит... В сердце леса пробудился %s! Зверь миллиона лет.", "The ground trembles... %s awakens in the forest's heart! A million-year beast."),
 "lord_slain": ("Повелитель леса пал: %s. Его золотое кольцо ждёт достойного.", "A forest lord has fallen: %s. Its golden ring awaits the worthy."),
 "floating_warn_appear": ("Через день из-под земли поднимется Парящий город (X %s, Z %s)!", "In one day the Floating City will rise from the ground (X %s, Z %s)!"),
 "floating_rise": ("Парящий город поднимается в небо над X %s, Z %s!", "The Floating City rises into the sky above X %s, Z %s!"),
 "floating_warn_leave": ("Через день Парящий город (X %s, Z %s) опустится под землю и исчезнет!", "In one day the Floating City (X %s, Z %s) will sink and vanish!"),
 "floating_sink": ("Парящий город (X %s, Z %s) уходит под землю...", "The Floating City (X %s, Z %s) sinks below the earth..."),
 "floating_status": ("Парящий город: X %s, Z %s, фаза %s, до смены фазы ~%s мин.", "Floating City: X %s, Z %s, phase %s, ~%s min until change."),
}
for k, (r, e) in M5.items(): put(f"msg.{M}.{k}", r, e)

#@@MORE@@

json.dump(ru, open(os.path.join(A, "ru_ru.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)
json.dump(en, open(os.path.join(A, "en_us.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print(len(ru), "keys (v4)")
