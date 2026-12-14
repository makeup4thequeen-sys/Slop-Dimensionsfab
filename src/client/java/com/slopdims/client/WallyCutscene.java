package com.slopdims.client;

import com.mojang.brigadier.Command;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.CommonColors;
import net.minecraft.world.level.Level;

import com.slopdims.SlopDims;

/**
 * A short fullscreen "speedster running" cutscene made from a GIF (51 frames, 100 ms each).
 * Plays when you arrive in The Jumble, or any time with the client command /wally.
 */
public final class WallyCutscene {
    private static final int FRAME_COUNT = 51;
    private static final long FRAME_MILLIS = 100L;
    private static final int SRC_WIDTH = 220;
    private static final int SRC_HEIGHT = 167;

    private static final Identifier[] FRAMES = new Identifier[FRAME_COUNT];
    private static final ResourceKey<Level> JUMBLE = ResourceKey.create(Registries.DIMENSION, SlopDims.id("jumble"));

    /** Start time in milliseconds, or -1 when nothing is playing. */
    private static long startedAt = -1L;
    private static ResourceKey<Level> lastDimension;

    static {
        for (int i = 0; i < FRAME_COUNT; i++) {
            FRAMES[i] = SlopDims.id(String.format("textures/gui/wally/f%02d.png", i));
        }
    }

    private WallyCutscene() {
    }

    public static void init() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.SUBTITLES, SlopDims.id("wally_cutscene"),
            WallyCutscene::extract);

        ClientTickEvents.END_CLIENT_TICK.register(WallyCutscene::tick);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
            dispatcher.register(ClientCommands.literal("wally").executes(context -> {
                start();
                return Command.SINGLE_SUCCESS;
            })));
    }

    public static void start() {
        startedAt = System.currentTimeMillis();
        final Minecraft client = Minecraft.getInstance();
        client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.TRIDENT_RIPTIDE_3, 1.0F));
    }

    private static void tick(final Minecraft client) {
        if (client.level == null) {
            lastDimension = null;
            return;
        }
        final ResourceKey<Level> dimension = client.level.dimension();
        if (lastDimension != null && dimension != lastDimension && dimension == JUMBLE) {
            start();
        }
        lastDimension = dimension;
    }

    private static void extract(final GuiGraphicsExtractor graphics, final DeltaTracker deltaTracker) {
        if (startedAt < 0L) {
            return;
        }
        final long elapsed = System.currentTimeMillis() - startedAt;
        final int index = (int) (elapsed / FRAME_MILLIS);
        if (index >= FRAME_COUNT) {
            startedAt = -1L;
            return;
        }
        final int width = graphics.guiWidth();
        final int height = graphics.guiHeight();
        graphics.blit(RenderPipelines.GUI_TEXTURED, FRAMES[index], 0, 0, 0.0F, 0.0F, width, height,
            SRC_WIDTH, SRC_HEIGHT, SRC_WIDTH, SRC_HEIGHT);

        // cinema bars and a caption
        final int bar = height / 8;
        graphics.fill(0, 0, width, bar, 0xFF000000);
        graphics.fill(0, height - bar, width, height, 0xFF000000);
        graphics.centeredText(Minecraft.getInstance().font, "Wally West is running...", width / 2,
            height - bar / 2 - 4, CommonColors.WHITE);
    }
}
