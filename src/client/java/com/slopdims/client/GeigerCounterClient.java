package com.slopdims.client;

import com.slopdims.SlopDims;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

public final class GeigerCounterClient {
    private static final int RADIUS = 8;
    private static final ResourceKey<net.minecraft.world.level.biome.Biome> BASALT_DELTAS =
        ResourceKey.create(Registries.BIOME, Identifier.withDefaultNamespace("basalt_deltas"));
    private static int ticks;
    private static int signal;

    private GeigerCounterClient() {}

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null
                    || (!client.player.getMainHandItem().is(SlopDims.GEIGER_COUNTER)
                    && !client.player.getOffhandItem().is(SlopDims.GEIGER_COUNTER))) {
                signal = 0;
                ticks = 0;
                return;
            }
            ticks++;
            if (ticks % 10 == 0) signal = measure(client.level, client.player.blockPosition(), client.player.getInventory());
            if (signal <= 0) return;
            final int interval = Math.max(2, 18 - Math.min(signal, 8) * 2);
            if (ticks % interval == 0) {
                final float pitch = 0.75F + Math.min(signal, 10) * 0.075F;
                client.player.playSound(SoundEvents.LEVER_CLICK, 0.38F, pitch);
            }
        });
    }

    private static int measure(final net.minecraft.client.multiplayer.ClientLevel level,
                               final BlockPos origin, final net.minecraft.world.entity.player.Inventory inventory) {
        int reading = 0;
        if (level.getBiome(origin).is(BASALT_DELTAS)) reading += 4;
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int y = -RADIUS; y <= RADIUS; y++) {
                for (int z = -RADIUS; z <= RADIUS; z++) {
                    final int distance = x * x + y * y + z * z;
                    if (distance > RADIUS * RADIUS) continue;
                    final BlockPos pos = origin.offset(x, y, z);
                    if (isRadioactive(BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).getPath())) {
                        reading += Math.max(1, 5 - (int)(Math.sqrt(distance) / 2.0));
                        if (reading >= 12) return 12;
                    }
                }
            }
        }
        int carriedSources = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            final ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty() && isRadioactiveItem(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath())) {
                carriedSources += Math.min(3, stack.getCount());
                if (carriedSources >= 3) break;
            }
        }
        reading += carriedSources * 2;
        return Math.min(reading, 12);
    }

    private static boolean isRadioactive(final String path) {
        if (path.contains("redstone")) return true;
        return switch (path) {
            case "basalt", "polished_basalt", "smooth_basalt",
                 "granite", "polished_granite", "diorite", "polished_diorite",
                 "red_terracotta", "orange_terracotta",
                 "piston", "sticky_piston", "observer", "dispenser", "dropper",
                 "tnt", "target", "lever", "tripwire_hook", "daylight_detector",
                 "stone_button", "oak_button", "stone_pressure_plate",
                 "heavy_weighted_pressure_plate", "light_weighted_pressure_plate" -> true;
            default -> false;
        };
    }

    private static boolean isRadioactiveItem(final String path) {
        if (path.contains("redstone")) return true;
        return switch (path) {
            case "piston", "sticky_piston", "observer", "dispenser", "dropper",
                 "tnt", "target", "lever", "tripwire_hook", "daylight_detector",
                 "stone_button", "oak_button", "stone_pressure_plate",
                 "heavy_weighted_pressure_plate", "light_weighted_pressure_plate" -> true;
            default -> false;
        };
    }
}
