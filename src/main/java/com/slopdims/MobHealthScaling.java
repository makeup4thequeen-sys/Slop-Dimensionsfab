package com.slopdims;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Applies the global 100x mob-health modifier once per mob and persists its marker. */
public final class MobHealthScaling {
    private static final String SCALED_TAG = "slopdims_health_x100";

    private MobHealthScaling() {}

    public static void initialize() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (!(entity instanceof Mob mob) || mob.getTags().contains(SCALED_TAG)) return;

            AttributeInstance maxHealth = mob.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth == null) return;

            double originalMax = maxHealth.getBaseValue();
            if (originalMax <= 0.0D) return;

            float originalHealth = mob.getHealth();
            maxHealth.setBaseValue(originalMax * 100.0D);
            mob.setHealth(Math.min(originalHealth * 100.0F, mob.getMaxHealth()));
            mob.addTag(SCALED_TAG);
        });
    }
}
