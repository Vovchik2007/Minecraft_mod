package com.soulcontinent.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.soulcontinent.SoulContinent;
import com.soulcontinent.soul.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/** HUD мастера души: ранг, сила души, опыт, 9 колец с выбранным навыком и перезарядкой. */
public class SoulHud implements IGuiOverlay {
    public static final ResourceLocation RING_ICON = SoulContinent.id("textures/gui/ring_icon.png");

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partial, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        SoulData d = SoulCapability.get(mc.player);
        Font font = mc.font;

        if (d.awakeningTicks > 0) {
            Component txt = Component.translatable("hud.soulcontinent.awakening");
            g.drawCenteredString(font, txt, w / 2, h / 2 - 40, 0xC9A8FF);
            return;
        }
        if (!d.awakened) return;

        int x = 6, y = h - 62;
        // Ранг и уровень
        RankInfo rank = d.rank();
        Component title = Component.literal("").append(rank.name()).append(" · " + d.level);
        g.drawString(font, title, x, y, rank.color(), true);
        g.drawString(font, d.soul.displayName(), x, y + 10, d.soul.color, true);

        // Сила души (мана)
        int bw = 100;
        int max = Math.max(1, d.maxMana());
        float mana = d.mana / max;
        g.fill(x - 1, y + 21, x + bw + 1, y + 28, 0xAA000000);
        g.fillGradient(x, y + 22, x + (int) (bw * mana), y + 27, 0xFF7FD8FF, 0xFF2A5BD8);
        g.drawString(font, String.format("%d/%d", (int) d.mana, max), x + bw + 4, y + 20, 0x9FD8FF, true);

        // Опыт силы души
        float xp = (float) Mth.clamp(d.xp / d.xpToNext(), 0, 1);
        g.fill(x - 1, y + 29, x + bw + 1, y + 32, 0xAA000000);
        g.fill(x, y + 30, x + (int) (bw * xp), y + 31, d.atBottleneck() ? 0xFFFFB020 : 0xFFE8E8FF);
        if (d.atBottleneck()) g.drawString(font, Component.translatable("hud.soulcontinent.need_ring"), x + bw + 4, y + 28, 0xFFB020, true);

        // Кольца
        int ry = y + 36;
        for (int i = 0; i < SoulData.MAX_RINGS; i++) {
            int rx = x + i * 18;
            boolean has = i < d.rings.size();
            int col = has ? RingAge.color(d.rings.get(i)) : 0x333333;
            int glow = has ? RingAge.glowColor(d.rings.get(i)) : 0x555555;
            if (has && i == d.selected) g.fill(rx - 2, ry - 2, rx + 18, ry + 18, 0x88FFFFFF);
            tint(glow, has ? 1f : 0.35f);
            g.blit(RING_ICON, rx, ry, 0, 0, 16, 16, 32, 16);
            tint(col, has ? 1f : 0.35f);
            g.blit(RING_ICON, rx, ry, 16, 0, 16, 16, 32, 16);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            if (has && d.cooldowns[i] > 0) {
                SkillEffect sk = d.soul.skill(i);
                float cd = sk == null ? 0 : (float) d.cooldowns[i] / sk.cooldown;
                g.fill(rx, ry + (int) (16 * (1 - cd)), rx + 16, ry + 16, 0xAA000000);
            }
            if (has) g.drawString(font, String.valueOf(i + 1), rx + 11, ry + 9, 0xFFFFFF, true);
        }
        if (!d.rings.isEmpty()) {
            int idx = Math.min(d.selected, d.rings.size() - 1);
            SkillEffect sk = d.soul.skill(idx);
            Component name = Component.literal("[" + (idx + 1) + "] ").append(d.soul.skillName(idx, d.ringAspect(idx)));
            int c = d.released ? RingAge.glowColor(d.ringAge(idx)) : 0x888888;
            g.drawString(font, name, x, ry - 46 - 10, c, true);
            if (sk != null) g.drawString(font, Component.translatable("hud.soulcontinent.cost", sk.cost(idx)), x + font.width(name) + 6, ry - 56, 0x7FB8FF, true);
        }

        // Кости души: выбранная способность и перезарядка
        if (!d.bones.isEmpty()) {
            SoulBoneType[] owned = d.bones.keySet().toArray(new SoulBoneType[0]);
            SoulBoneType bt = owned[Math.floorMod(d.selectedBone, owned.length)];
            int cd = d.boneCooldowns[bt.ordinal()];
            Component bc = Component.literal("[B] ").append(Component.translatable("boneskill.soulcontinent." + bt.id))
                    .append(cd > 0 ? Component.literal(String.format(" %.0fs", cd / 20f)) : Component.literal(""));
            g.drawString(font, bc, x + 170, ry + 4, cd > 0 ? 0x888888 : 0xFFD27A, true);
        }

        // Состояния
        int sy = y - 12;
        if (d.released) { g.drawString(font, Component.translatable("hud.soulcontinent.released"), x, sy, d.soul.color, true); sy -= 10; }
        if (d.trueBodyTicks > 0) { g.drawString(font, Component.translatable("hud.soulcontinent.true_body", d.trueBodyTicks / 20), x, sy, 0xFFD700, true); sy -= 10; }
        if (d.domainTicks > 0) { g.drawString(font, Component.translatable("hud.soulcontinent.domain", d.domainTicks / 20), x, sy, 0xC090FF, true); sy -= 10; }
        if (d.meditating) { g.drawString(font, Component.translatable("hud.soulcontinent.meditating"), x, sy, 0x9FE8FF, true); }

        // Поглощение кольца — по центру экрана
        if (d.isAbsorbing() && d.absorbDuration > 0) {
            float p = (float) d.absorbTicks / d.absorbDuration;
            int cw = 160, cx = w / 2 - cw / 2, cy = h / 2 + 30;
            int glow = RingAge.glowColor(d.absorbAge);
            g.drawCenteredString(font, Component.translatable("hud.soulcontinent.absorbing", RingAge.format(d.absorbAge)), w / 2, cy - 12, glow);
            g.fill(cx - 1, cy - 1, cx + cw + 1, cy + 6, 0xCC000000);
            g.fill(cx, cy, cx + (int) (cw * p), cy + 5, 0xFF000000 | glow);
            double risk = (double) d.absorbAge / Math.max(1, d.nextRingLimit());
            if (risk > 1.0) {
                g.drawCenteredString(font, Component.translatable("hud.soulcontinent.danger"), w / 2, cy + 9,
                        (mc.player.tickCount / 5) % 2 == 0 ? 0xFF3030 : 0xFFA0A0);
            }
        }
    }

    private static void tint(int rgb, float a) {
        RenderSystem.setShaderColor(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f, a);
    }
}
