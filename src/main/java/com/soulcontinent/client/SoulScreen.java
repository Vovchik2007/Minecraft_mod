package com.soulcontinent.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.soulcontinent.soul.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Экран мастера души (K): душа, характеристики, все кольца с навыками и кости души. */
public class SoulScreen extends Screen {
    public SoulScreen() {
        super(Component.translatable("screen.soulcontinent.soul"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        SoulData d = SoulCapability.get(mc.player);
        int pw = Math.min(420, width - 20), ph = Math.min(250, height - 20);
        int x0 = (width - pw) / 2, y0 = (height - ph) / 2;
        // Панель в стиле свитка
        g.fillGradient(x0, y0, x0 + pw, y0 + ph, 0xF0141020, 0xF0201830);
        int frame = d.awakened ? (0xFF000000 | d.soul.color) : 0xFF6A5A8A;
        g.fill(x0, y0, x0 + pw, y0 + 1, frame);
        g.fill(x0, y0 + ph - 1, x0 + pw, y0 + ph, frame);
        g.fill(x0, y0, x0 + 1, y0 + ph, frame);
        g.fill(x0 + pw - 1, y0, x0 + pw, y0 + ph, frame);
        g.drawCenteredString(font, title.copy().withStyle(ChatFormatting.BOLD), width / 2, y0 + 6, 0xE8D8FF);

        if (!d.awakened) {
            g.drawCenteredString(font, Component.translatable("screen.soulcontinent.not_awakened"), width / 2, y0 + ph / 2 - 10, 0xAAAAAA);
            g.drawCenteredString(font, Component.translatable("screen.soulcontinent.find_altar"), width / 2, y0 + ph / 2 + 4, 0x8888AA);
            super.render(g, mx, my, partial);
            return;
        }

        int lx = x0 + 10, ly = y0 + 22;
        RankInfo rank = d.rank();
        g.drawString(font, d.soul.displayName().copy().withStyle(ChatFormatting.BOLD), lx, ly, d.soul.color);
        g.drawString(font, Component.translatable("kind.soulcontinent." + d.soul.kind.name().toLowerCase(java.util.Locale.ROOT)), lx, ly + 11, 0xA0A0C0);
        line(g, lx, ly + 26, "screen.soulcontinent.rank", rank.name().getString(), rank.color());
        line(g, lx, ly + 37, "screen.soulcontinent.level", d.level + " / 100", 0xFFFFFF);
        line(g, lx, ly + 48, "screen.soulcontinent.innate", d.innate + " / 10", d.innate >= 10 ? 0xFFD700 : 0x9FD8FF);
        line(g, lx, ly + 59, "screen.soulcontinent.mana", (int) d.mana + " / " + d.maxMana(), 0x7FB8FF);
        line(g, lx, ly + 70, "screen.soulcontinent.xp", String.format("%.0f / %.0f", d.xp, d.xpToNext()), 0xE0E0FF);
        line(g, lx, ly + 81, "screen.soulcontinent.limit", RingAge.format(d.nextRingLimit()), 0xFFB040);
        line(g, lx, ly + 92, "screen.soulcontinent.tempering", String.valueOf(d.bodyTempering), 0xFF8080);
        line(g, lx, ly + 103, "screen.soulcontinent.kills", String.valueOf(d.kills), 0xC0C0C0);

        // Кости души
        g.drawString(font, Component.translatable("screen.soulcontinent.bones").withStyle(ChatFormatting.GOLD), lx, ly + 120, 0xFFD700);
        int by = ly + 132;
        for (SoulBoneType t : SoulBoneType.values()) {
            SoulData.Bone bone = d.bones.get(t);
            Integer age = bone == null ? null : bone.age();
            Component name = Component.translatable("bone.soulcontinent." + t.id);
            if (age != null) {
                g.drawString(font, Component.literal("◆ ").append(name).append(" · " + RingAge.format(age)), lx, by, RingAge.glowColor(age));
            } else {
                g.drawString(font, Component.literal("◇ ").append(name), lx, by, 0x555566);
            }
            by += 10;
        }

        // Кольца и навыки
        int rx = x0 + pw / 2 - 10, ry = y0 + 22;
        g.drawString(font, Component.translatable("screen.soulcontinent.rings").withStyle(ChatFormatting.LIGHT_PURPLE), rx, ry, 0xD0A0FF);
        ry += 12;
        for (int i = 0; i < SoulData.MAX_RINGS; i++) {
            boolean has = i < d.rings.size();
            int age = has ? d.rings.get(i) : 0;
            int glow = has ? RingAge.glowColor(age) : 0x444455;
            RenderSystem.setShaderColor(((glow >> 16) & 255) / 255f, ((glow >> 8) & 255) / 255f, (glow & 255) / 255f, has ? 1 : 0.4f);
            g.blit(SoulHud.RING_ICON, rx, ry, 0, 0, 16, 16, 32, 16);
            int core = has ? RingAge.color(age) : 0x222233;
            RenderSystem.setShaderColor(((core >> 16) & 255) / 255f, ((core >> 8) & 255) / 255f, (core & 255) / 255f, has ? 1 : 0.4f);
            g.blit(SoulHud.RING_ICON, rx, ry, 16, 0, 16, 16, 32, 16);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            if (has) {
                SkillEffect sk = d.soul.skill(i);
                g.drawString(font, Component.literal((i + 1) + ". ").append(d.soul.skillName(i, d.ringAspect(i))), rx + 20, ry, glow);
                Component info = Component.literal(RingAge.format(age) + " ").append(Component.translatable("beast.soulcontinent.years_short"))
                        .append(" · ").append(Component.translatable("effect.soulcontinent." + sk.id()))
                        .append(" · " + sk.cost(i) + "◆ " + sk.cooldown / 20 + "s");
                g.drawString(font, info, rx + 20, ry + 9, 0x9090A8);
            } else {
                int need = (i + 1) * 10;
                g.drawString(font, Component.translatable("screen.soulcontinent.ring_locked", i + 1, need), rx + 20, ry + 4, 0x555566);
            }
            ry += 22;
        }

        g.drawCenteredString(font, Component.translatable("screen.soulcontinent.keys"), width / 2, y0 + ph - 12, 0x7070A0);
        super.render(g, mx, my, partial);
    }

    private void line(GuiGraphics g, int x, int y, String key, String value, int color) {
        g.drawString(font, Component.translatable(key), x, y, 0x9A90B8);
        g.drawString(font, value, x + 95, y, color);
    }
}
