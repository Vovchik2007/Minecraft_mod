package com.soulcontinent.client;

import com.mojang.math.Axis;
import com.soulcontinent.SoulContinent;
import com.soulcontinent.world.ContinentMap;
import com.soulcontinent.world.ContinentMapMeta;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Карта Континента Душ (M). Колесо мыши — приближение (до ×24), перетаскивание — сдвиг,
 * C / пробел — к себе. Игроки показаны стрелками по направлению взгляда, ты — золотой стрелкой.
 */
public class ContinentMapScreen extends Screen {
    private static final ResourceLocation MAP = SoulContinent.id("textures/gui/continent_map.png");
    /** Позиции игроков мира от сервера: имя, x, z, поворот. */
    public static List<com.soulcontinent.network.MapPlayersPacket.Entry> PLAYERS = new ArrayList<>();

    private static float zoom = 1f;
    private static float viewX = -1, viewY = -1;
    private boolean dragging;

    public ContinentMapScreen() {
        super(Component.translatable("screen.soulcontinent.map"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private float baseScale() {
        return Math.min((width - 30f) / MapLabels.WIDTH, (height - 46f) / MapLabels.HEIGHT);
    }

    private static float k() {
        return (float) MapLabels.WIDTH / ContinentMapMeta.WIDTH;
    }

    private static float mapX(double worldX) {
        return (float) (worldX / ContinentMap.SCALE + ContinentMapMeta.ORIGIN_X + 0.5) * k();
    }

    private static float mapY(double worldZ) {
        return (float) (worldZ / ContinentMap.SCALE + ContinentMapMeta.ORIGIN_Z + 0.5) * k();
    }

    @Override
    protected void init() {
        if (viewX < 0) centerOnPlayer();
    }

    private void centerOnPlayer() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            viewX = mapX(mc.player.getX());
            viewY = mapY(mc.player.getZ());
        } else {
            viewX = MapLabels.WIDTH / 2f;
            viewY = MapLabels.HEIGHT / 2f;
        }
        clampView();
    }

    private void clampView() {
        viewX = Mth.clamp(viewX, 0, MapLabels.WIDTH);
        viewY = Mth.clamp(viewY, 0, MapLabels.HEIGHT);
        if (zoom <= 1.01f) { viewX = MapLabels.WIDTH / 2f; viewY = MapLabels.HEIGHT / 2f; }
    }

    // Область карты на экране
    private int ax0() { return 15; }
    private int ay0() { return 22; }
    private int ax1() { return width - 15; }
    private int ay1() { return height - 22; }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        float s0 = baseScale() * zoom;
        // точка карты под курсором остаётся на месте
        float cx = (ax0() + ax1()) / 2f, cy = (ay0() + ay1()) / 2f;
        float px = viewX + (float) (mx - cx) / s0, py = viewY + (float) (my - cy) / s0;
        zoom = Mth.clamp(zoom * (delta > 0 ? 1.25f : 0.8f), 1f, 24f);
        float s1 = baseScale() * zoom;
        viewX = px - (float) (mx - cx) / s1;
        viewY = py - (float) (my - cy) / s1;
        clampView();
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) dragging = true;
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = false;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging && zoom > 1.01f) {
            float s = baseScale() * zoom;
            viewX -= (float) dx / s;
            viewY -= (float) dy / s;
            clampView();
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_C || key == GLFW.GLFW_KEY_SPACE) {
            if (zoom < 4) zoom = 4;
            centerOnPlayer();
            return true;
        }
        if (KeyBindings.MAP.matches(key, scan)) {
            onClose();
            return true;
        }
        if (key == GLFW.GLFW_KEY_EQUAL || key == GLFW.GLFW_KEY_KP_ADD) { zoom = Math.min(24, zoom * 1.25f); clampView(); return true; }
        if (key == GLFW.GLFW_KEY_MINUS || key == GLFW.GLFW_KEY_KP_SUBTRACT) { zoom = Math.max(1, zoom * 0.8f); clampView(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g);
        Minecraft mc = Minecraft.getInstance();
        float s = baseScale() * zoom;
        float cx = (ax0() + ax1()) / 2f, cy = (ay0() + ay1()) / 2f;
        // экранные координаты точки карты
        float ox = cx - viewX * s, oy = cy - viewY * s;
        g.fill(ax0() - 3, ay0() - 3, ax1() + 3, ay1() + 3, 0xFF3A2A18);
        g.fill(ax0() - 2, ay0() - 2, ax1() + 2, ay1() + 2, 0xFF1A3048);
        g.enableScissor(ax0(), ay0(), ax1(), ay1());
        g.pose().pushPose();
        g.pose().translate(ox, oy, 0);
        g.pose().scale(s, s, 1);
        g.blit(MAP, 0, 0, MapLabels.WIDTH, MapLabels.HEIGHT, 0, 0, MapLabels.WIDTH, MapLabels.HEIGHT, 512, 512);
        g.pose().popPose();
        // Сетка при сильном приближении (каждые 512 блоков)
        if (zoom >= 6) {
            float step = 512f / ContinentMap.SCALE * k() * s;
            float gx0 = ox + (ContinentMapMeta.ORIGIN_X + 0.5f) * k() * s;
            float gy0 = oy + (ContinentMapMeta.ORIGIN_Z + 0.5f) * k() * s;
            for (float x = gx0 % step; x < width; x += step) g.fill((int) x, ay0(), (int) x + 1, ay1(), 0x30FFFFFF);
            for (float y = gy0 % step; y < height; y += step) g.fill(ax0(), (int) y, ax1(), (int) y + 1, 0x30FFFFFF);
        }
        // Подписи регионов
        for (MapLabels.Label l : MapLabels.LABELS) {
            float lx = ox + l.x() * s, ly = oy + l.y() * s;
            if (lx < ax0() - 60 || lx > ax1() + 60 || ly < ay0() - 10 || ly > ay1() + 10) continue;
            Component c = Component.translatable("region.soulcontinent." + l.key());
            g.pose().pushPose();
            g.pose().translate(lx, ly, 0);
            float ts = (l.big() ? 1.0f : 0.75f) * Math.min(2f, 0.85f + zoom * 0.08f);
            g.pose().scale(ts, ts, 1);
            g.drawCenteredString(font, c, 0, 0, l.big() ? 0xFFF4E0 : 0xE8E0D0);
            g.pose().popPose();
        }
        // Гробницы богов и Остров Бога Моря
        for (int i = 0; i < com.soulcontinent.world.GodTombs.count(); i++) {
            float tx = ox + mapX(com.soulcontinent.world.GodTombs.x(i)) * s, ty = oy + mapY(com.soulcontinent.world.GodTombs.z(i)) * s;
            int col = 0xFF000000 | com.soulcontinent.world.GodTombs.color(com.soulcontinent.world.GodTombs.god(i));
            g.pose().pushPose();
            g.pose().translate(tx, ty, 0);
            g.pose().mulPose(Axis.ZP.rotationDegrees(45));
            g.fill(-4, -4, 4, 4, 0xFF000000);
            g.fill(-3, -3, 3, 3, col);
            g.pose().popPose();
            if (zoom >= 2.5f) g.drawCenteredString(font, Component.translatable("god.soulcontinent." + com.soulcontinent.world.GodTombs.god(i)), (int) tx, (int) ty + 7, col);
        }
        {
            float ix = ox + mapX(com.soulcontinent.world.ContinentLayoutData.SEA_ISLE_X) * s, iy = oy + mapY(com.soulcontinent.world.ContinentLayoutData.SEA_ISLE_Z) * s;
            g.fill((int) ix - 1, (int) iy - 6, (int) ix + 2, (int) iy + 6, 0xFFFFD040);
            g.fill((int) ix - 5, (int) iy - 6, (int) ix + 6, (int) iy - 4, 0xFFFFD040);
            g.fill((int) ix - 5, (int) iy - 9, (int) ix - 3, (int) iy - 4, 0xFFFFD040);
            g.fill((int) ix + 4, (int) iy - 9, (int) ix + 6, (int) iy - 4, 0xFFFFD040);
            if (zoom >= 1.5f) g.drawCenteredString(font, Component.translatable("region.soulcontinent.sea_god_isle"), (int) ix, (int) iy + 8, 0x9FE8FF);
        }
        // Игроки
        String me = mc.player != null ? mc.player.getGameProfile().getName() : "";
        String hover = null;
        for (var pl : PLAYERS) {
            if (pl.name().equals(me)) continue;
            float px = ox + mapX(pl.x()) * s, py = oy + mapY(pl.z()) * s;
            arrow(g, px, py, pl.yaw(), 0xFF40C0FF, 5);
            if (Math.abs(mx - px) < 6 && Math.abs(my - py) < 6) hover = pl.name();
            if (zoom >= 3) g.drawCenteredString(font, pl.name(), (int) px, (int) py - 13, 0x9FE0FF);
        }
        if (mc.player != null) {
            float px = ox + mapX(mc.player.getX()) * s, py = oy + mapY(mc.player.getZ()) * s;
            float yaw = Mth.lerp(partial, mc.player.yRotO, mc.player.getYRot());
            arrow(g, px, py, yaw, 0xFFFFD040, 7);
            g.drawCenteredString(font, Component.translatable("screen.soulcontinent.you"), (int) px, (int) py - 15, 0xFFFFFF);
        }
        g.disableScissor();

        g.drawCenteredString(font, title.copy().withStyle(ChatFormatting.BOLD), width / 2, 6, 0xF0E0C0);
        // Координаты под курсором
        if (mx >= ax0() && mx < ax1() && my >= ay0() && my < ay1()) {
            double wx = (((mx - ox) / s) / k() - ContinentMapMeta.ORIGIN_X - 0.5) * ContinentMap.SCALE;
            double wz = (((my - oy) / s) / k() - ContinentMapMeta.ORIGIN_Z - 0.5) * ContinentMap.SCALE;
            g.drawString(font, String.format("X %d  Z %d", (int) wx, (int) wz), ax0() + 4, ay1() - 12, 0xFFFFFF);
        }
        g.drawString(font, Component.translatable("screen.soulcontinent.map_help", String.format("×%.1f", zoom)), ax0(), height - 14, 0xB0A090);
        super.render(g, mx, my, partial);
        if (hover != null) g.renderTooltip(font, Component.literal(hover), mx, my);
    }

    /** Стрелка по направлению взгляда (yaw Minecraft: 0 = юг/+Z). */
    private static void arrow(GuiGraphics g, float x, float y, float yaw, int color, int size) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(yaw + 180f));
        // остриё смотрит вверх (−Y) до поворота; рисуем треугольник полосками + тёмную обводку
        for (int pass = 0; pass < 2; pass++) {
            int c = pass == 0 ? 0xFF000000 : color;
            int grow = pass == 0 ? 1 : 0;
            for (int i = 0; i <= size * 2; i++) {
                float t = i / (float) (size * 2);
                int half = Math.round(t * size) + grow;
                int yy = -size - grow + i;
                if (i > size * 3 / 2) half = Math.max(1, half - (i - size * 3 / 2) * 2);
                g.fill(-half, yy, half + 1, yy + 1, c);
            }
        }
        g.fill(-1, -size + 2, 2, -size + 4, 0xFFFFFFFF);
        g.pose().popPose();
    }
}
