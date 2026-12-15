package com.slopdims.client.controlify;

import dev.isxander.controlify.api.ControlifyEntrypoint;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/**
 * Optional Controlify integration. Controlify alone loads this entrypoint,
 * so Slop Dimensions remains usable when Controlify is not installed.
 */
public final class SlopDimsControlifyEntrypoint implements ControlifyEntrypoint {
    @Override
    public void onControlifyInitialize() {
        ShrineScrollControlify.registerActions();
        ClientTickEvents.END_CLIENT_TICK.register(ShrineScrollControlify::tick);
    }
}
