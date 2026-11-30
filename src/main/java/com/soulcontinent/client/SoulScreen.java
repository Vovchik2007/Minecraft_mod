package com.soulcontinent.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.soulcontinent.entity.Mutation;
import com.soulcontinent.soul.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Экран мастера души (K): душа и форма, полная статистика тела, кольца с навыками и кости души.
 * Наведи курсор на кольцо или кость — появится подробное описание: что делает навык, особый эффект стихии
 * зверя, сила мутации и что кольцо даёт телу.
 */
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
        Player pl = mc.player;
        SoulData d = SoulCapability.get(pl);
        int pw = Math.min(460, width - 12), ph = Math.min(300, height - 12);
        int x0 = (width - pw) / 2, y0 = (height - ph) / 2;
        g.fillGradient(x0, y0, x0 + pw, y0 + ph, 0xF0141020, 0xF0201830);
        int frame = d.awakened ? (0xFF000000 | d.soul.color) : 0xFF6A5A8A;
        g.fill(x0, y0, x0 + pw, y0 + 1, frame);
        g.fill(x0, y0 + ph - 1, x0 + pw, y0 + ph, frame);
        g.fill(x0, y0, x0 + 1, y0 + ph, frame);
        g.fill(x0 + pw - 1, y0, x0 + pw, y0 + ph, frame);
        g.drawCenteredString(font, title.copy().withStyle(ChatFormatting.BOLD), width / 2, y0 + 5, 0xE8D8FF);

        if (!d.awakened) {
            g.drawCenteredString(font, Component.translatable("screen.soulcontinent.not_awakened"), width / 2, y0 + ph / 2 - 10, 0xAAAAAA);
            g.drawCenteredString(font, Component.translatable("screen.soulcontinent.find_altar"), width / 2, y0 + ph / 2 + 4, 0x8888AA);
            super.render(g, mx, my, partial);
            return;
        }

        List<Component> tooltip = null;
        int lx = x0 + 8, ly = y0 + 18;
        RankInfo rank = d.rank();
        g.drawString(font, d.soul.displayName().copy().withStyle(ChatFormatting.BOLD), lx, ly, d.soul.color);
        g.drawString(font, d.soul.rank().displayName().copy().withStyle(st -> st.withColor(d.soul.rank().color)).append(" · ")
                .append(Component.translatable("kind.soulcontinent." + d.soul.kind.name().toLowerCase(Locale.ROOT)))
                .append(" · ").append(Component.translatable("screen.soulcontinent.form", d.formStage())), lx, ly + 10, 0xA0A0C0);
        int y = ly + 23;
        y = line(g, lx, y, "screen.soulcontinent.rank", rank.name().getString(), rank.color());
        y = line(g, lx, y, "screen.soulcontinent.level", d.level + " / 100", 0xFFFFFF);
        y = line(g, lx, y, "screen.soulcontinent.innate", d.innate + " / 10", d.innate >= 10 ? 0xFFD700 : 0x9FD8FF);
        y = line(g, lx, y, "screen.soulcontinent.mana", (int) d.mana + " / " + d.maxMana(), 0x7FB8FF);
        y = line(g, lx, y, "screen.soulcontinent.xp", String.format("%.0f / %.0f", d.xp, d.xpToNext()), 0xE0E0FF);
        y = line(g, lx, y, "screen.soulcontinent.limit", RingAge.format(d.nextRingLimit())
                + (d.breakthroughTicks > 0 ? " ⚡" + d.breakthroughTicks / 20 + "s" : ""), d.breakthroughTicks > 0 ? 0xC070FF : 0xFFB040);
        y = line(g, lx, y, "screen.soulcontinent.tempering", String.valueOf(d.bodyTempering), 0xFF8080);
        y = line(g, lx, y, "screen.soulcontinent.kills", String.valueOf(d.kills), 0xC0C0C0);
        long years = 0;
        for (int a : d.rings) years += a;
        y = line(g, lx, y, "screen.soulcontinent.total_years", RingAge.format((int) Math.min(Integer.MAX_VALUE, years)), 0xFFD27A);
        // Характеристики тела (с учётом колец, костей и формы)
        y += 3;
        g.drawString(font, Component.translatable("screen.soulcontinent.body").withStyle(ChatFormatting.AQUA), lx, y, 0x7FE8FF);
        y += 11;
        y = line(g, lx, y, "screen.soulcontinent.stat_hp", String.format("%.0f", pl.getMaxHealth()), 0xFF6060);
        y = line(g, lx, y, "screen.soulcontinent.stat_atk", String.format("%.1f", pl.getAttributeValue(Attributes.ATTACK_DAMAGE)), 0xFFA040);
        y = line(g, lx, y, "screen.soulcontinent.stat_arm", String.format("%.1f / %.1f", pl.getAttributeValue(Attributes.ARMOR), pl.getAttributeValue(Attributes.ARMOR_TOUGHNESS)), 0xA0C0FF);
        y = line(g, lx, y, "screen.soulcontinent.stat_spd", String.format("%.0f%%", pl.getAttributeValue(Attributes.MOVEMENT_SPEED) / 0.1 * 100), 0x80FFB0);
        y = line(g, lx, y, "screen.soulcontinent.stat_kb", String.format("%.0f%%", pl.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) * 100), 0xC0B090);
        int formHoverTop = ly + 10;
        if (mx >= lx && mx < lx + 180 && my >= formHoverTop && my < formHoverTop + 10) tooltip = formTooltip(d);

        // Кости души
        int bx = x0 + 8, by = y + 4;
        g.drawString(font, Component.translatable("screen.soulcontinent.bones").withStyle(ChatFormatting.GOLD), bx, by, 0xFFD700);
        by += 11;
        for (SoulBoneType t : SoulBoneType.values()) {
            if (by > y0 + ph - 22) break;
            SoulData.Bone bone = d.bones.get(t);
            Component name = Component.translatable("bone.soulcontinent." + t.id);
            if (bone != null) {
                g.drawString(font, Component.literal("◆ ").append(name).append(" · " + RingAge.format(bone.age())), bx, by, RingAge.glowColor(bone.age()));
            } else {
                g.drawString(font, Component.literal("◇ ").append(name), bx, by, 0x555566);
            }
            if (mx >= bx && mx < bx + 190 && my >= by && my < by + 9) tooltip = boneTooltip(t, bone);
            by += 10;
        }

        // Кольца и навыки
        int rx = x0 + pw / 2 + 2, ry = y0 + 18;
        g.drawString(font, Component.translatable("screen.soulcontinent.rings").withStyle(ChatFormatting.LIGHT_PURPLE), rx, ry, 0xD0A0FF);
        g.drawString(font, Component.translatable("screen.soulcontinent.hover"), rx, ry + 9, 0x6A6A88);
        ry += 21;
        int step = Math.max(22, Math.min(28, (y0 + ph - 16 - ry) / SoulData.MAX_RINGS));
        for (int i = 0; i < SoulData.MAX_RINGS; i++) {
            boolean has = i < d.rings.size();
            int age = has ? d.rings.get(i) : 0;
            int glow = has ? RingAge.glowColor(age) : 0x444455;
            Mutation mu = has ? d.ringMutation(i) : Mutation.NONE;
            RenderSystem.setShaderColor(((glow >> 16) & 255) / 255f, ((glow >> 8) & 255) / 255f, (glow & 255) / 255f, has ? 1 : 0.4f);
            g.blit(SoulHud.RING_ICON, rx, ry, 0, 0, 16, 16, 32, 16);
            int core = has ? (mu != Mutation.NONE ? mu.color : RingAge.color(age)) : 0x222233;
            RenderSystem.setShaderColor(((core >> 16) & 255) / 255f, ((core >> 8) & 255) / 255f, (core & 255) / 255f, has ? 1 : 0.4f);
            g.blit(SoulHud.RING_ICON, rx, ry, 16, 0, 16, 16, 32, 16);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            if (has) {
                SkillEffect sk = d.soul.skill(i);
                MutableComponent nm = Component.literal((i + 1) + ". ").append(d.soul.skillName(i, d.ringAspect(i)));
                if (mu != Mutation.NONE) nm.append(Component.literal(" ✦").withStyle(s -> s.withColor(mu.color)));
                g.drawString(font, nm, rx + 20, ry, glow);
                Component info = Component.literal(RingAge.format(age) + " ").append(Component.translatable("beast.soulcontinent.years_short"))
                        .append(" · ").append(Component.translatable("effect.soulcontinent." + sk.id()))
                        .append(" · " + sk.cost(i) + "◆ " + sk.cooldown / 20 + "s");
                g.drawString(font, info, rx + 20, ry + 9, 0x9090A8);
                if (mx >= rx && mx < x0 + pw - 4 && my >= ry - 1 && my < ry + step - 2) tooltip = ringTooltip(d, i);
            } else {
                int need = (i + 1) * 10;
                g.drawString(font, Component.translatable("screen.soulcontinent.ring_locked", i + 1, need), rx + 20, ry + 4, 0x555566);
            }
            ry += step;
        }

        g.drawCenteredString(font, Component.translatable("screen.soulcontinent.keys"), width / 2, y0 + ph - 11, 0x7070A0);
        super.render(g, mx, my, partial);
        if (tooltip != null) g.renderComponentTooltip(font, tooltip, mx, my);
    }

    private List<Component> ringTooltip(SoulData d, int i) {
        List<Component> t = new ArrayList<>();
        int age = d.rings.get(i);
        SkillEffect sk = d.soul.skill(i);
        Aspect asp = d.ringAspect(i);
        Mutation mu = d.ringMutation(i);
        int glow = RingAge.glowColor(age);
        t.add(d.soul.skillName(i, asp).copy().withStyle(s -> s.withColor(glow).withBold(true)));
        t.add(Component.translatable("screen.soulcontinent.tt_ring", i + 1, RingAge.format(age),
                Component.translatable("beast.soulcontinent." + "years_short")).withStyle(ChatFormatting.GRAY));
        if (d.ringDivine(i))
            t.add(Component.translatable("screen.soulcontinent.tt_divine", Component.translatable("god.soulcontinent." + d.ringSpeciesAt(i).substring(4))).withStyle(ChatFormatting.GOLD));
        else
            t.add(Component.translatable("screen.soulcontinent.tt_from", Component.translatable("entity.soulcontinent." + com.soulcontinent.entity.BeastSpecies.byId(d.ringSpeciesAt(i)).id))
                    .withStyle(ChatFormatting.DARK_GRAY));
        t.add(Component.empty());
        t.add(Component.translatable("screen.soulcontinent.tt_action").withStyle(ChatFormatting.GOLD));
        t.add(Component.literal("  ").append(Component.translatable("effect.soulcontinent." + sk.id() + ".desc")).withStyle(ChatFormatting.WHITE));
        SkillMod mod = d.soul.mod(i);
        if (mod != null) {
            t.add(Component.translatable("screen.soulcontinent.tt_mod").append(mod.displayName()).withStyle(ChatFormatting.LIGHT_PURPLE));
            t.add(Component.literal("  ").append(mod.description()).withStyle(ChatFormatting.GRAY));
        }
        if (i == 8) t.add(Component.translatable("screen.soulcontinent.tt_ultimate").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        t.add(Component.translatable("screen.soulcontinent.tt_cost", sk.cost(i), sk.cooldown / 20).withStyle(ChatFormatting.AQUA));
        t.add(Component.empty());
        t.add(Component.translatable("screen.soulcontinent.tt_aspect").append(asp.displayName()).withStyle(s -> s.withColor(asp.color)));
        t.add(Component.literal("  ").append(Component.translatable("aspect.soulcontinent." + asp.id() + ".desc")).withStyle(ChatFormatting.GRAY));
        if (mu != Mutation.NONE) {
            t.add(Component.translatable("screen.soulcontinent.tt_mutation").append(mu.displayName()).withStyle(s -> s.withColor(mu.color).withBold(true)));
            t.add(Component.literal("  ").append(Component.translatable("mutation.soulcontinent." + mu.id() + ".desc")).withStyle(ChatFormatting.GRAY));
            t.add(Component.literal("  ").append(Component.translatable("screen.soulcontinent.tt_mult", String.format("×%.1f", mu.ringMult))).withStyle(ChatFormatting.GRAY));
        }
        double pw = RingAge.power(age) * mu.ringMult;
        t.add(Component.empty());
        t.add(Component.translatable("screen.soulcontinent.tt_body").withStyle(ChatFormatting.GREEN));
        t.add(Component.translatable("screen.soulcontinent.tt_stats",
                String.format("%.1f", 1.6 * pw), String.format("%.1f", 0.35 * pw), String.format("%.1f", 0.45 * pw), 6 * (int) Math.round(RingAge.power(age)))
                .withStyle(ChatFormatting.GREEN));
        return t;
    }

    private List<Component> boneTooltip(SoulBoneType type, SoulData.Bone bone) {
        List<Component> t = new ArrayList<>();
        t.add(Component.translatable("bone.soulcontinent." + type.id).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        if (bone == null) {
            t.add(Component.translatable("screen.soulcontinent.tt_bone_empty").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            t.add(Component.translatable("screen.soulcontinent.tt_from", Component.translatable("entity.soulcontinent." + com.soulcontinent.entity.BeastSpecies.byId(bone.species()).id))
                    .append(" · " + RingAge.format(bone.age())).withStyle(ChatFormatting.GRAY));
        }
        t.add(Component.translatable("tooltip.soulcontinent.bone." + type.id).withStyle(ChatFormatting.GREEN));
        t.add(Component.translatable("boneskill.soulcontinent." + type.id).withStyle(ChatFormatting.AQUA));
        return t;
    }

    private List<Component> formTooltip(SoulData d) {
        List<Component> t = new ArrayList<>();
        t.add(Component.translatable("screen.soulcontinent.form", d.formStage()).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
        for (int s = 2; s <= 10; s++) {
            String k = "screen.soulcontinent.form_" + s;
            if (!net.minecraft.client.resources.language.I18n.exists(k)) continue;
            boolean has = d.formStage() >= s;
            t.add(Component.literal(has ? "✔ " : "· ").append(Component.translatable(k)).withStyle(has ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        }
        return t;
    }

    private int line(GuiGraphics g, int x, int y, String key, String value, int color) {
        g.drawString(font, Component.translatable(key), x, y, 0x9A90B8);
        g.drawString(font, value, x + 110, y, color);
        return y + 10;
    }
}
