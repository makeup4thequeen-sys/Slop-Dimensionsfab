package com.slopdims.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.util.ARGB;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import com.slopdims.SlopDims;
import com.slopdims.SlopCreatures;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

public final class SlopDimsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // SCP-426 rewrites the carrier's own outgoing chat into the toaster's first-person voice.
        ClientSendMessageEvents.MODIFY_CHAT.register(message -> {
            final var player = Minecraft.getInstance().player;
            if (player == null || !player.getInventory().contains(new ItemStack(SlopDims.SCP_426))) {
                return message;
            }
            return message
                .replaceAll("(?i)\\b(a|an|the|my)\\s+toasters?\\b", "me")
                .replaceAll("(?i)\\btoasters?\\b", "me");
        });
        FluidRenderingRegistry.register(
            SlopDims.ALPHA_LAVA_STILL,
            SlopDims.ALPHA_LAVA_FLOWING,
            new FluidModel.Unbaked(
                new Material(SlopDims.id("block/alpha_lava")),
                new Material(SlopDims.id("block/alpha_lava")),
                new Material(SlopDims.id("block/alpha_lava")),
                BlockTintSources.constant(ARGB.opaque(0xFFFFFF))
            )
        );
        for (int style = 0; style <= 11; style++) {
            final int selectedStyle = style;
            ModelLayerRegistry.registerModelLayer(SlopCreatureModel.layer(style),
                () -> SlopCreatureModel.createLayer(selectedStyle));
        }
        EntityRenderers.register(SlopCreatures.PETAL_STALKER, c -> new SlopCreatureRenderer(c, 0));
        EntityRenderers.register(SlopCreatures.THORNBACK, c -> new SlopCreatureRenderer(c, 1));
        EntityRenderers.register(SlopCreatures.NECTAR_WISP, c -> new SlopCreatureRenderer(c, 2));
        EntityRenderers.register(SlopCreatures.BRIARLING, c -> new SlopCreatureRenderer(c, 3));
        EntityRenderers.register(SlopCreatures.ROSEGUARD, c -> new SlopCreatureRenderer(c, 4));
        EntityRenderers.register(SlopCreatures.STATIC_HOUND, c -> new SlopCreatureRenderer(c, 5));
        EntityRenderers.register(SlopCreatures.GLITCH_MITE, c -> new SlopCreatureRenderer(c, 6));
        EntityRenderers.register(SlopCreatures.NULL_WALKER, c -> new SlopCreatureRenderer(c, 7));
        EntityRenderers.register(SlopCreatures.FRACTURE_BRUTE, c -> new SlopCreatureRenderer(c, 8));
        EntityRenderers.register(SlopCreatures.ERROR_WRAITH, c -> new SlopCreatureRenderer(c, 9));
        EntityRenderers.register(SlopCreatures.SPINE_FLOATER, c -> new SlopCreatureRenderer(c, 10));
        EntityRenderers.register(SlopCreatures.SHELDON, c -> new SlopCreatureRenderer(c, 11));
        // Three page controls are added only to the Triple Chest's vanilla chest screen.
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof ContainerScreen containerScreen)
                    || !"Triple Chest".equals(screen.getTitle().getString())) {
                return;
            }
            int left = (scaledWidth - 176) / 2;
            int top = (scaledHeight - 222) / 2;
            for (int page = 0; page < 3; page++) {
                final int selectedPage = page;
                Screens.getWidgets(screen).add(Button.builder(
                    net.minecraft.network.chat.Component.literal(Integer.toString(page + 1)),
                    button -> {
                        if (client.gameMode != null) {
                            client.gameMode.handleInventoryButtonClick(
                                containerScreen.getMenu().containerId, selectedPage);
                        }
                    }).bounds(left + 106 + page * 23, top + 4, 21, 17).build());
            }
        });
        GeigerCounterClient.initialize();
        WallyCutscene.init();
        EntityRenderers.register(SlopCreatures.NETHERRACK_CREEPER, NetherrackCreeperRenderer::new);
    }
}
