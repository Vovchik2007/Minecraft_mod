package com.soulcontinent.client;

import com.soulcontinent.entity.BeastSpecies;
import com.soulcontinent.network.AdminSoulPacket;
import com.soulcontinent.network.ModNetwork;
import com.soulcontinent.soul.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Свиток Судьбы: выбор боевой души и врождённой силы, уровень, кольца любого возраста, кости души любого зверя.
 */
public class SoulSelectScreen extends Screen {
    private int innate = 10;
    private int level = 30;
    private int ringIdx = 2;
    private int boneType = 0;
    private int boneSpecies = 0;
    private int boneAge = 100000;
    private static SoulKind tab = SoulKind.BEAST;
    private static final int GRID_ROWS = 5;
    private static final int[] RING_AGES = {50, 400, 1500, 8000, 25000, 60000, 100000, 300000};

    public SoulSelectScreen() {
        super(Component.translatable("screen.soulcontinent.scroll"));
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new SoulSelectScreen());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void send(AdminSoulPacket.Op op, int a, int b, int c) {
        ModNetwork.CHANNEL.sendToServer(new AdminSoulPacket(op, a, b, c));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int top = Math.max(4, height / 2 - 122);
        // Вкладки: звериные / растительные / орудийные души
        SoulKind[] tabs = {SoulKind.BEAST, SoulKind.PLANT, SoulKind.TOOL};
        for (int t = 0; t < tabs.length; t++) {
            SoulKind k = tabs[t];
            Button tb = Button.builder(Component.translatable("soulkind.soulcontinent." + k.name().toLowerCase(java.util.Locale.ROOT))
                    .withStyle(k == tab ? ChatFormatting.GOLD : ChatFormatting.GRAY), b -> { tab = k; rebuildWidgets(); })
                    .bounds(cx - 205 + t * 138, top + 14, 134, 16).build();
            addRenderableWidget(tb);
        }
        // Сетка боевых душ выбранной вкладки (4 столбца × 5 строк)
        int col = 0, row = 0;
        MartialSoul[] souls = MartialSoul.values();
        for (int i = 1; i < souls.length; i++) {
            MartialSoul s = souls[i];
            if (s.kind != tab) continue;
            int bx = cx - 205 + col * 103, by = top + 34 + row * 19;
            final int idx = i;
            addRenderableWidget(Button.builder(s.displayName().copy().withStyle(st -> st.withColor(s.color)), b -> send(AdminSoulPacket.Op.SET_SOUL, idx, innate, 0))
                    .bounds(bx, by, 100, 18).build());
            if (++col == 4) { col = 0; row++; }
        }
        int y = top + 34 + GRID_ROWS * 19 + 6;
        addRenderableWidget(Button.builder(Component.literal("−"), b -> innate = Math.max(0, innate - 1)).bounds(cx - 205, y, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> innate = Math.min(10, innate + 1)).bounds(cx - 80, y, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("−10"), b -> level = Math.max(1, level - 10)).bounds(cx - 50, y, 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+10"), b -> level = Math.min(100, level + 10)).bounds(cx + 80, y, 30, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.soulcontinent.apply"), b -> send(AdminSoulPacket.Op.SET_LEVEL, level, 0, 0)).bounds(cx + 115, y, 90, 20).build());
        y += 26;
        addRenderableWidget(Button.builder(Component.literal("◀"), b -> ringIdx = Math.max(0, ringIdx - 1)).bounds(cx - 205, y, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("▶"), b -> ringIdx = Math.min(RING_AGES.length - 1, ringIdx + 1)).bounds(cx - 50, y, 20, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.soulcontinent.add_ring"), b -> send(AdminSoulPacket.Op.ADD_RING, RING_AGES[ringIdx], 0, 0)).bounds(cx - 25, y, 110, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.soulcontinent.clear_rings"), b -> send(AdminSoulPacket.Op.CLEAR_RINGS, 0, 0, 0)).bounds(cx + 90, y, 115, 20).build());
        y += 26;
        addRenderableWidget(Button.builder(Component.literal("◀"), b -> boneType = Math.floorMod(boneType - 1, SoulBoneType.values().length)).bounds(cx - 205, y, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("▶"), b -> boneType = Math.floorMod(boneType + 1, SoulBoneType.values().length)).bounds(cx - 70, y, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("◀"), b -> boneSpecies = Math.floorMod(boneSpecies - 1, BeastSpecies.values().length)).bounds(cx - 45, y, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("▶"), b -> boneSpecies = Math.floorMod(boneSpecies + 1, BeastSpecies.values().length)).bounds(cx + 85, y, 20, 20).build());
        addRenderableWidget(Button.builder(Component.literal("10k/100k"), b -> boneAge = boneAge >= 100000 ? 10000 : 100000).bounds(cx + 110, y, 95, 20).build());
        y += 24;
        addRenderableWidget(Button.builder(Component.translatable("screen.soulcontinent.add_bone"), b -> send(AdminSoulPacket.Op.ADD_BONE, boneType, boneAge, boneSpecies)).bounds(cx - 205, y, 135, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.soulcontinent.clear_bones"), b -> send(AdminSoulPacket.Op.CLEAR_BONES, 0, 0, 0)).bounds(cx - 66, y, 135, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.soulcontinent.reset").withStyle(ChatFormatting.RED), b -> send(AdminSoulPacket.Op.RESET, 0, 0, 0)).bounds(cx + 73, y, 132, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g);
        int cx = width / 2;
        int top = Math.max(4, height / 2 - 122);
        g.fillGradient(cx - 212, top - 6, cx + 212, top + 236, 0xE0180F28, 0xE0281838);
        g.drawCenteredString(font, title.copy().withStyle(ChatFormatting.BOLD, ChatFormatting.LIGHT_PURPLE), cx, top + 2, 0xFFFFFF);
        super.render(g, mx, my, partial);
        int y = top + 34 + GRID_ROWS * 19 + 6;
        g.drawCenteredString(font, Component.translatable("screen.soulcontinent.innate").append(" " + innate), cx - 132, y + 6, innate >= 10 ? 0xFFD700 : 0xA0D8FF);
        g.drawCenteredString(font, Component.translatable("screen.soulcontinent.level").append(" " + level), cx + 30, y + 6, 0xFFFFFF);
        y += 26;
        int age = RING_AGES[ringIdx];
        g.drawCenteredString(font, RingAge.format(age), cx - 117, y + 6, RingAge.glowColor(age));
        y += 26;
        g.drawCenteredString(font, Component.translatable("bone.soulcontinent." + SoulBoneType.values()[boneType].id), cx - 127, y + 6, 0xFFE0A0);
        g.drawCenteredString(font, Component.translatable("entity.soulcontinent." + BeastSpecies.values()[boneSpecies].id), cx + 30, y + 6, BeastSpecies.values()[boneSpecies].color);
        g.drawString(font, RingAge.format(boneAge), cx + 112, y - 9, RingAge.glowColor(boneAge));
    }
}
