package com.slopdims.client.controlify;

import com.slopdims.SlopDims;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.api.action.ActionAccessor;
import dev.isxander.controlify.api.action.ActionEvents;
import dev.isxander.controlify.api.action.ActionSpec;
import dev.isxander.controlify.api.action.BuiltinActionLayers;
import dev.isxander.controlify.api.controller.Controller;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Steam Deck / controller actions for the Shrine Scroll ability selector.
 * Defaults: D-pad up/down to cycle, south button to confirm, east button to
 * close. Players can rebind every action in Controlify's controls settings.
 */
public final class ShrineScrollControlify {
    private static final Component CATEGORY =
        Component.translatable("slopdims.category.shrine_scroll");

    private static ActionAccessor PREVIOUS;
    private static ActionAccessor NEXT;
    private static ActionAccessor CONFIRM;
    private static ActionAccessor CANCEL;

    private ShrineScrollControlify() {
    }

    public static void registerActions() {
        ActionEvents.REGISTER_ACTIONS.subscribeForever(registry -> {
            PREVIOUS = registry.register(ActionSpec.builder()
                .id(SlopDims.id("shrine_scroll_previous"))
                .category(CATEGORY)
                .layer(BuiltinActionLayers.REGULAR_SCREEN)
                .build());
            NEXT = registry.register(ActionSpec.builder()
                .id(SlopDims.id("shrine_scroll_next"))
                .category(CATEGORY)
                .layer(BuiltinActionLayers.REGULAR_SCREEN)
                .build());
            CONFIRM = registry.register(ActionSpec.builder()
                .id(SlopDims.id("shrine_scroll_confirm"))
                .category(CATEGORY)
                .layer(BuiltinActionLayers.REGULAR_SCREEN)
                .build());
            CANCEL = registry.register(ActionSpec.builder()
                .id(SlopDims.id("shrine_scroll_cancel"))
                .category(CATEGORY)
                .layer(BuiltinActionLayers.REGULAR_SCREEN)
                .build());
        });
    }

    public static void tick(Minecraft minecraft) {
        if (!(minecraft.gui.screen() instanceof ShrineScrollControlTarget target)) {
            return;
        }

        Controller controller = ControlifyApi.get().getCurrentController().orElse(null);
        if (controller == null || PREVIOUS == null || NEXT == null
                || CONFIRM == null || CANCEL == null) {
            return;
        }

        if (PREVIOUS.on(controller).pulse().consumeAllPulses()) {
            target.slopdims$previousAbility();
        }
        if (NEXT.on(controller).pulse().consumeAllPulses()) {
            target.slopdims$nextAbility();
        }
        if (CONFIRM.on(controller).pulse().consumeAllPulses()) {
            target.slopdims$confirmAbility();
        }
        if (CANCEL.on(controller).pulse().consumeAllPulses()) {
            target.slopdims$cancelAbility();
        }
    }
}
