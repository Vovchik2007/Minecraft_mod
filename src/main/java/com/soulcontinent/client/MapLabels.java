package com.soulcontinent.client;

/** СГЕНЕРИРОВАНО tools/gen_world.py. */
public final class MapLabels {
    private MapLabels() {}
    public record Label(String key, float x, float y, boolean big) {}
    public static final int WIDTH = 512;
    public static final int HEIGHT = 358;
    public static final Label[] LABELS = {
            new Label("imperial_plains", 179.3F, 161.4F, true),
            new Label("eastern_plains", 389.5F, 183.2F, true),
            new Label("thunder_peaks", 129.3F, 110.3F, false),
            new Label("frozen_north", 316.2F, 45.7F, true),
            new Label("ash_valley", 128.0F, 273.4F, false),
            new Label("poison_marsh", 328.9F, 200.5F, false),
            new Label("sea_temple_isle", 462.7F, 243.2F, false),
            new Label("golden_sands", 349.0F, 292.1F, false),
            new Label("jade_hills", 391.8F, 80.8F, false),
            new Label("eastern_sea", 480.0F, 96.0F, true),
            new Label("life_lake", 262.4F, 155.2F, false),
            new Label("great_forest", 262.4F, 105.3F, true),
            new Label("sunset_forest", 150.4F, 186.1F, false),
            new Label("mist_forest", 355.2F, 87.4F, false),
            new Label("scarlet_forest", 198.4F, 274.4F, false),
            new Label("village_start", 195.2F, 199.2F, false),
            new Label("capital_west", 99.2F, 228.0F, false),
            new Label("border_town", 262.4F, 213.6F, false),
            new Label("capital_east", 403.2F, 148.0F, false),
            new Label("holy_city", 249.6F, 266.4F, false),
            new Label("ash_city", 124.8F, 269.6F, false),
            new Label("port_city", 441.6F, 221.6F, false),
    };
}
