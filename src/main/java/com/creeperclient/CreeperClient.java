package com.creeperclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public class CreeperClient implements ClientModInitializer {
    public static final String MOD_ID = "creeperclient";

    /** Verde creeper y borde negro (ARGB). */
    private static final int CREEPER_GREEN = 0xFF4CE04C;
    private static final int OUTLINE_BLACK = 0xFF000000;

    private static Identifier tex(String name) {
        return Identifier.fromNamespaceAndPath(MOD_ID, "textures/gui/" + name + ".png");
    }

    // Logo de bloques 3D (166x20)
    private static final Identifier LOGO = tex("logo");
    private static final int LOGO_W = 166, LOGO_H = 20;
    // Creeper de caricatura (36x36)
    private static final Identifier MASCOT = tex("mascot");
    private static final int MASCOT_SIZE = 36;
    // Creeper asomándose por la pared (32x32)
    private static final Identifier WALL = tex("wall");
    private static final int WALL_SIZE = 32;
    // Creeper pixelado animado: hoja vertical de 8 cuadros de 40x40
    private static final Identifier ANIM = tex("creeper_anim");
    private static final int ANIM_SIZE = 40, ANIM_FRAMES = 8, ANIM_FRAME_MS = 140;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(MOD_ID, "hud"),
                CreeperClient::renderHud);
    }

    private static void image(GuiGraphicsExtractor g, Identifier tex, int x, int y, int w, int h) {
        g.blit(RenderPipelines.GUI_TEXTURED, tex, x, y, 0f, 0f, w, h, w, h);
    }

    private static void renderHud(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        Font font = mc.font;
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();

        // Arriba a la izquierda: mascota + logo + FPS + coordenadas
        int x = 6, y = 6;
        image(graphics, MASCOT, x, y, MASCOT_SIZE, MASCOT_SIZE);
        int tx = x + MASCOT_SIZE + 4;
        image(graphics, LOGO, tx, y, LOGO_W, LOGO_H);
        outlinedText(graphics, font, mc.getFps() + " FPS", tx, y + LOGO_H + 4);
        outlinedText(graphics, font, String.format("XYZ: %.0f / %.0f / %.0f",
                mc.player.getX(), mc.player.getY(), mc.player.getZ()), tx, y + LOGO_H + 16);

        // Arriba a la derecha: creeper en la pared
        image(graphics, WALL, sw - WALL_SIZE - 6, 6, WALL_SIZE, WALL_SIZE);

        // Abajo a la derecha: creeper pixelado animado
        int frame = (int) ((System.currentTimeMillis() / ANIM_FRAME_MS) % ANIM_FRAMES);
        graphics.blit(RenderPipelines.GUI_TEXTURED, ANIM,
                sw - ANIM_SIZE - 6, sh - ANIM_SIZE - 6,
                0f, (float) (frame * ANIM_SIZE), ANIM_SIZE, ANIM_SIZE,
                ANIM_SIZE, ANIM_SIZE, ANIM_SIZE, ANIM_SIZE * ANIM_FRAMES);
    }

    /** Texto verde con borde negro de 1 px (8 direcciones). */
    private static void outlinedText(GuiGraphicsExtractor g, Font font, String text, int x, int y) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0) {
                    g.text(font, text, x + dx, y + dy, OUTLINE_BLACK, false);
                }
            }
        }
        g.text(font, text, x, y, CREEPER_GREEN, false);
    }
}
