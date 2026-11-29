package com.soulcontinent.client;

import com.soulcontinent.block.RitualAltarBlock;
import com.soulcontinent.network.ModNetwork;
import com.soulcontinent.network.RitualPacket;
import com.soulcontinent.soul.RingAge;
import com.soulcontinent.soul.SoulCapability;
import com.soulcontinent.soul.SoulData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/** Экран ритуального алтаря: перерождение души или выбор кольца для разрушения. */
public class RitualScreen extends Screen {
    private final RitualAltarBlock.Kind kind;
    private final BlockPos pos;

    public RitualScreen(RitualAltarBlock.Kind kind, BlockPos pos) {
        super(Component.translatable(kind == RitualAltarBlock.Kind.REBIRTH ? "screen.soulcontinent.rebirth" : "screen.soulcontinent.shatter"));
        this.kind = kind;
        this.pos = pos;
    }

    public static void open(RitualAltarBlock.Kind kind, BlockPos pos) {
        Minecraft.getInstance().setScreen(new RitualScreen(kind, pos));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        SoulData d = SoulCapability.get(mc.player);
        int cx = width / 2, top = height / 2 - 90;
        if (kind == RitualAltarBlock.Kind.REBIRTH) {
            Button b = Button.builder(Component.translatable("screen.soulcontinent.rebirth_go").withStyle(ChatFormatting.GOLD), btn -> {
                ModNetwork.CHANNEL.sendToServer(new RitualPacket(kind, 0, pos));
                onClose();
            }).bounds(cx - 80, top + 130, 160, 20).build();
            b.active = d.awakened && d.level >= 20;
            addRenderableWidget(b);
        } else {
            for (int i = 0; i < d.rings.size(); i++) {
                final int idx = i;
                int age = d.rings.get(i);
                Component label = Component.literal((i + 1) + ". " + RingAge.format(age) + " ").append(Component.translatable("beast.soulcontinent.years_short"))
                        .append(" — ").append(d.soul.skillName(i, d.ringAspect(i)));
                addRenderableWidget(Button.builder(label.copy().withStyle(s -> s.withColor(RingAge.glowColor(age))), btn -> {
                    ModNetwork.CHANNEL.sendToServer(new RitualPacket(kind, idx, pos));
                    onClose();
                }).bounds(cx - 150, top + 40 + i * 22, 300, 20).build());
            }
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> onClose()).bounds(cx - 50, top + 240 > height - 24 ? height - 24 : top + 245, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g);
        int cx = width / 2, top = height / 2 - 90;
        int col = kind == RitualAltarBlock.Kind.REBIRTH ? 0xFFD27A : 0xFF5060;
        g.fillGradient(cx - 160, top - 6, cx + 160, top + 270, 0xE0140C20, 0xE0241430);
        g.drawCenteredString(font, title.copy().withStyle(ChatFormatting.BOLD), cx, top + 2, col);
        if (kind == RitualAltarBlock.Kind.REBIRTH) {
            g.drawCenteredString(font, Component.translatable("screen.soulcontinent.rebirth_1"), cx, top + 30, 0xD0C8E8);
            g.drawCenteredString(font, Component.translatable("screen.soulcontinent.rebirth_2"), cx, top + 46, 0xD0C8E8);
            g.drawCenteredString(font, Component.translatable("screen.soulcontinent.rebirth_3"), cx, top + 62, 0xFFB060);
            g.drawCenteredString(font, Component.translatable("screen.soulcontinent.rebirth_4"), cx, top + 78, 0x90A0C0);
        } else {
            g.drawCenteredString(font, Component.translatable("screen.soulcontinent.shatter_1"), cx, top + 18, 0xFF9090);
        }
        super.render(g, mx, my, partial);
    }
}
