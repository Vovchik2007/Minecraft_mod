package com.soulcontinent.client;

import com.soulcontinent.item.PillItem;
import com.soulcontinent.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Трактат алхимика: разворот книги. Первая страница — как варить; дальше по странице на пилюлю
 * с картинками ингредиентов, котла, огня и пилюлями всех пяти рангов.
 */
public class PillBookScreen extends Screen {
    private record Recipe(PillItem.Kind kind, List<ItemStack> need, String noteKey) {}

    private final List<Recipe> recipes = new ArrayList<>();
    private int page;
    private Button prev, next;

    public PillBookScreen() {
        super(Component.translatable("screen.soulcontinent.pill_book"));
        recipes.add(new Recipe(PillItem.Kind.SOUL_POWER, List.of(st(ModItems.MOON_ORCHID.get()), core(0)), "soul_power"));
        recipes.add(new Recipe(PillItem.Kind.RECOVERY, List.of(st(ModItems.BLOOD_GINSENG.get()), st(ModItems.SUN_GRASS.get())), "recovery"));
        recipes.add(new Recipe(PillItem.Kind.BODY_TEMPERING, List.of(st(ModItems.SNOW_CHRYSANTHEMUM.get()), st(ModItems.BEAST_BLOOD.get())), "tempering"));
        recipes.add(new Recipe(PillItem.Kind.MERIDIAN, List.of(st(ModItems.ICE_LOTUS.get()), core(2)), "meridian"));
        recipes.add(new Recipe(PillItem.Kind.BREAKTHROUGH, List.of(st(ModItems.FLAME_LILY.get()), st(ModItems.SKY_PEONY.get()), core(3)), "breakthrough"));
        recipes.add(new Recipe(PillItem.Kind.CLEAR_MIND, List.of(st(ModItems.STAR_MOSS.get()), st(ModItems.INK_SAC_ABYSS.get())), "clear_mind"));
        recipes.add(new Recipe(PillItem.Kind.IRON_SKIN, List.of(st(ModItems.JADE_GINSENG.get()), st(ModItems.SHELL_FRAGMENT.get())), "iron_skin"));
        recipes.add(new Recipe(PillItem.Kind.WIND_STEP, List.of(st(ModItems.WIND_REED.get()), st(ModItems.SPIRIT_FEATHER.get())), "wind_step"));
        recipes.add(new Recipe(PillItem.Kind.MERIDIAN_EXPANSION, List.of(st(ModItems.FROST_CRYSTAL_FLOWER.get()), st(ModItems.CRYSTAL_SHARD.get()), core(2)), "meridian_expansion"));
        recipes.add(new Recipe(PillItem.Kind.BONE_FORGING, List.of(st(ModItems.BEAST_FANG.get()), st(ModItems.SAND_SUNBLOOM.get())), "bone_forging"));
        recipes.add(new Recipe(PillItem.Kind.DIVINE_ESSENCE, List.of(st(ModItems.EIGHT_PETAL_LOTUS.get()), st(ModItems.DRAGON_FERN.get()), core(4)), "divine_essence"));
    }

    private static ItemStack st(net.minecraft.world.item.Item i) {
        return new ItemStack(i);
    }

    private static ItemStack core(int tier) {
        return new ItemStack(ModItems.BEAST_CORES.get(tier).get());
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new PillBookScreen());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int pages() {
        return recipes.size() + 1;
    }

    @Override
    protected void init() {
        int cx = width / 2, by = height / 2 + 92;
        prev = addRenderableWidget(Button.builder(Component.literal("◀"), b -> { page = Math.max(0, page - 1); upd(); }).bounds(cx - 130, by, 24, 20).build());
        next = addRenderableWidget(Button.builder(Component.literal("▶"), b -> { page = Math.min(pages() - 1, page + 1); upd(); }).bounds(cx + 106, by, 24, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose()).bounds(cx - 40, by, 80, 20).build());
        upd();
    }

    private void upd() {
        prev.active = page > 0;
        next.active = page < pages() - 1;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g);
        int cx = width / 2, cy = height / 2;
        int x0 = cx - 140, y0 = cy - 100, x1 = cx + 140, y1 = cy + 88;
        // Пергамент
        g.fill(x0 - 3, y0 - 3, x1 + 3, y1 + 3, 0xFF5A3A1E);
        g.fillGradient(x0, y0, x1, y1, 0xFFF1E3C0, 0xFFE2CC98);
        g.fill(cx - 1, y0, cx + 1, y1, 0x40704A20);
        g.drawCenteredString(font, Component.literal((page + 1) + " / " + pages()), cx, y1 - 10, 0x806040);
        List<Component> tip = null;
        if (page == 0) {
            text(g, Component.translatable("screen.soulcontinent.pill_book").withStyle(ChatFormatting.BOLD), x0 + 8, y0 + 6, 0x6A2A10);
            int y = y0 + 22;
            // Схема: вода + огонь + котёл
            tip = icon(g, new ItemStack(Items.WATER_BUCKET), x0 + 10, y, mx, my, tip);
            text(g, Component.literal("+"), x0 + 30, y + 4, 0x6A4A30);
            tip = icon(g, new ItemStack(Items.CAMPFIRE), x0 + 38, y, mx, my, tip);
            text(g, Component.literal("→"), x0 + 58, y + 4, 0x6A4A30);
            tip = icon(g, new ItemStack(ModItems.ALCHEMY_CAULDRON.get()), x0 + 68, y, mx, my, tip);
            y += 22;
            for (int i = 1; i <= 6; i++) {
                y = wrap(g, Component.translatable("book.soulcontinent.intro_" + i), x0 + 8, y, 125, 0x3A2A1A) + 3;
            }
            // Правая страница: ранги
            int ry = y0 + 8;
            text(g, Component.translatable("book.soulcontinent.grades").withStyle(ChatFormatting.BOLD), cx + 8, ry, 0x6A2A10);
            ry += 14;
            for (int gr = 0; gr < 5; gr++) {
                ItemStack pill = PillItem.create(PillItem.Kind.SOUL_POWER, gr, 1);
                tip = icon(g, pill, cx + 8, ry, mx, my, tip);
                text(g, Component.translatable("pill.soulcontinent.grade." + gr).append(String.format("  ×%.1f", PillItem.GRADE_MULT[gr])), cx + 28, ry + 4, darker(PillItem.GRADE_COLORS[gr]));
                ry += 19;
            }
            ry += 2;
            ry = wrap(g, Component.translatable("book.soulcontinent.quality"), cx + 8, ry, 124, 0x3A2A1A) + 4;
            for (int t = 0; t < 5; t++) tip = icon(g, core(t), cx + 8 + t * 20, ry, mx, my, tip);
            wrap(g, Component.translatable("book.soulcontinent.quality_2"), cx + 8, ry + 20, 124, 0x3A2A1A);
        } else {
            Recipe r = recipes.get(page - 1);
            ItemStack pillStack = PillItem.create(r.kind, 4, 1);
            text(g, new ItemStack(pillItem(r.kind)).getHoverName().copy().withStyle(ChatFormatting.BOLD), x0 + 8, y0 + 6, darker(r.kind.color));
            int y = y0 + 24;
            text(g, Component.translatable("book.soulcontinent.ingredients"), x0 + 8, y, 0x6A4A30);
            y += 12;
            int x = x0 + 10;
            for (int i = 0; i < r.need.size(); i++) {
                if (i > 0) { text(g, Component.literal("+"), x - 7, y + 4, 0x6A4A30); }
                tip = icon(g, r.need.get(i), x, y, mx, my, tip);
                x += 26;
            }
            text(g, Component.literal("→"), x - 4, y + 4, 0x6A4A30);
            tip = icon(g, new ItemStack(ModItems.ALCHEMY_CAULDRON.get()), x + 8, y, mx, my, tip);
            y += 24;
            y = wrap(g, Component.translatable("book.soulcontinent.r." + r.noteKey), x0 + 8, y, 125, 0x3A2A1A) + 4;
            wrap(g, Component.translatable("book.soulcontinent.r." + r.noteKey + ".extra"), x0 + 8, y, 125, 0x7A4A2A);
            // Правая страница: результат всех рангов
            int ry = y0 + 8;
            text(g, Component.translatable("book.soulcontinent.result").withStyle(ChatFormatting.BOLD), cx + 8, ry, 0x6A2A10);
            ry += 14;
            g.pose().pushPose();
            g.pose().translate(cx + 50, ry, 0);
            g.pose().scale(2.5f, 2.5f, 1f);
            g.renderItem(pillStack, 0, 0);
            g.pose().popPose();
            if (mx >= cx + 50 && mx < cx + 90 && my >= ry && my < ry + 40) tip = getTooltipFromItem(minecraft, pillStack);
            ry += 46;
            for (int gr = 0; gr < 5; gr++) tip = icon(g, PillItem.create(r.kind, gr, 1), cx + 10 + gr * 24, ry, mx, my, tip);
            ry += 22;
            wrap(g, Component.translatable("tooltip.soulcontinent.pill." + r.kind.name().toLowerCase(java.util.Locale.ROOT)), cx + 8, ry, 124, 0x3A2A1A);
        }
        super.render(g, mx, my, partial);
        if (tip != null) g.renderComponentTooltip(font, tip, mx, my);
    }

    private static net.minecraft.world.item.Item pillItem(PillItem.Kind k) {
        return PillItem.create(k, 0, 1).getItem();
    }

    private List<Component> icon(GuiGraphics g, ItemStack s, int x, int y, int mx, int my, List<Component> tip) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0x30603A10);
        g.renderItem(s, x, y);
        if (mx >= x && mx < x + 16 && my >= y && my < y + 16) return getTooltipFromItem(minecraft, s);
        return tip;
    }

    private void text(GuiGraphics g, Component c, int x, int y, int color) {
        g.drawString(font, c, x, y, color, false);
    }

    private int wrap(GuiGraphics g, Component c, int x, int y, int w, int color) {
        for (var line : font.split(c, w)) {
            g.drawString(font, line, x, y, color, false);
            y += 9;
        }
        return y;
    }

    private static int darker(int c) {
        int r = ((c >> 16) & 255) * 6 / 10, gg = ((c >> 8) & 255) * 6 / 10, b = (c & 255) * 6 / 10;
        return (r << 16) | (gg << 8) | b;
    }
}
