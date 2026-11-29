package com.soulcontinent.client;

import com.soulcontinent.SoulContinent;
import com.soulcontinent.world.ContinentMap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Карта Континента Душ (M): регионы, ярусы зверей, положение игрока. */
public class ContinentMapScreen extends Screen {
    private static final ResourceLocation MAP = SoulContinent.id("textures/gui/continent_map.png");

    public ContinentMapScreen() {
        super(Component.translatable("screen.soulcontinent.map"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g);
        int tw = MapLabels.WIDTH, th = MapLabels.HEIGHT;
        float scale = Math.min((width - 30f) / tw, (height - 40f) / th);
        int w = (int) (tw * scale), h = (int) (th * scale);
        int x0 = (width - w) / 2, y0 = (height - h) / 2 + 6;
        g.fill(x0 - 3, y0 - 3, x0 + w + 3, y0 + h + 3, 0xFF3A2A18);
        g.fill(x0 - 2, y0 - 2, x0 + w + 2, y0 + h + 2, 0xFFC8A870);
        g.blit(MAP, x0, y0, w, h, 0, 0, tw, th, 512, 512);
        g.drawCenteredString(font, title.copy().withStyle(ChatFormatting.BOLD), width / 2, y0 - 14, 0xF0E0C0);

        for (MapLabels.Label l : MapLabels.LABELS) {
            int lx = x0 + (int) (l.x() * scale), ly = y0 + (int) (l.y() * scale);
            Component c = Component.translatable("region.soulcontinent." + l.key());
            g.pose().pushPose();
            g.pose().translate(lx, ly, 0);
            float s = l.big() ? 1.0f : 0.75f;
            g.pose().scale(s, s, 1);
            g.drawCenteredString(font, c, 0, 0, l.big() ? 0xFFF4E0 : 0xE8E0D0);
            g.pose().popPose();
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            var key = mc.level.getBiome(mc.player.blockPosition()).unwrapKey();
            boolean onContinent = key.isPresent() && key.get().location().getNamespace().equals(SoulContinent.MODID);
            if (onContinent) {
                float k = (float) tw / com.soulcontinent.world.ContinentMapMeta.WIDTH;
                float px = (float) (mc.player.getX() / ContinentMap.SCALE + com.soulcontinent.world.ContinentMapMeta.ORIGIN_X + 0.5) * k * scale;
                float pz = (float) (mc.player.getZ() / ContinentMap.SCALE + com.soulcontinent.world.ContinentMapMeta.ORIGIN_Z + 0.5) * k * scale;
                int ix = x0 + (int) px, iz = y0 + (int) pz;
                boolean blink = (mc.player.tickCount / 6) % 2 == 0;
                g.fill(ix - 3, iz - 3, ix + 3, iz + 3, 0xFF000000);
                g.fill(ix - 2, iz - 2, ix + 2, iz + 2, blink ? 0xFFFF3030 : 0xFFFFFFFF);
                g.drawCenteredString(font, Component.translatable("screen.soulcontinent.you"), ix, iz - 12, 0xFFFFFF);
            } else {
                g.drawCenteredString(font, Component.translatable("screen.soulcontinent.not_on_continent"), width / 2, y0 + h + 6, 0xC0A080);
            }
        }
        // Легенда ярусов
        g.drawString(font, Component.translatable("screen.soulcontinent.legend"), x0, y0 + h + 6, 0xB0A090);
        super.render(g, mx, my, partial);
    }
}
