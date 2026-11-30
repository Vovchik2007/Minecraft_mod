package com.soulcontinent.world;

/** СГЕНЕРИРОВАНО tools/gen_world.py: города и леса зверей духа (в блоках). */
public final class ContinentLayoutData {
    private ContinentLayoutData() {}

    public static final ContinentLayout.City[] CITIES = {
            new ContinentLayout.City(0, "village_start", 16, 16, 72, ContinentLayout.Style.WOOD, 72),
            new ContinentLayout.City(1, "capital_west", -1904, 592, 168, ContinentLayout.Style.IMPERIAL, 72),
            new ContinentLayout.City(2, "border_town", 1360, 304, 92, ContinentLayout.Style.BORDER, 73),
            new ContinentLayout.City(3, "capital_east", 4176, -1008, 168, ContinentLayout.Style.JADE, 74),
            new ContinentLayout.City(4, "holy_city", 1104, 1360, 150, ContinentLayout.Style.HOLY, 105),
            new ContinentLayout.City(5, "ash_city", -1392, 1424, 110, ContinentLayout.Style.ASH, 67),
            new ContinentLayout.City(6, "port_city", 4944, 464, 112, ContinentLayout.Style.PORT, 66),
    };

    public static final ContinentLayout.Forest[] FORESTS = {
            new ContinentLayout.Forest("great_forest", 1360, -1328, 1408, 5.45, "great"),
            new ContinentLayout.Forest("sunset_forest", -880, -240, 448, 3.9, "sunset"),
            new ContinentLayout.Forest("mist_forest", 3216, -2160, 544, 4.5, "mist"),
            new ContinentLayout.Forest("scarlet_forest", 80, 1456, 320, 3.6, "scarlet"),
    };

    /** Остров Бога Моря: центр и радиус (блоки). */
    public static final int SEA_ISLE_X = 5366, SEA_ISLE_Z = 655, SEA_ISLE_R = 317;

    /** Гробницы богов: id бога, x, z. */
    public static final String[] TOMB_GODS = {"sky_thunder", "ice_empress", "asura", "sun_king", "poison_lord", "jade_sage"};
    public static final int[][] TOMB_POS = {{-1296, -2000}, {2448, -3280}, {-1328, 1264}, {3088, 1648}, {2704, -208}, {3952, -2576}};
}
