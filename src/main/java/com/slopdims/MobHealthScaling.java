package com.slopdims;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Applies a persistent 100x maximum-health modifier to every mob. */
public final class MobHealthScaling {
    private static final Identifier HEALTH_MODIFIER =
        Identifier.fromNamespaceAndPath(SlopDims.MOD_ID, "mob_health_x100");

    private MobHealthScaling() {}

    public static void initialize() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (!(entity instanceof Mob mob)) return;

            AttributeInstance maxHealth = mob.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth == null || maxHealth.hasModifier(HEALTH_MODIFIER)) return;

            float originalHealth = mob.getHealth();
            maxHealth.addPermanentModifier(new AttributeModifier(
                HEALTH_MODIFIER, 99.0D, Operation.ADD_MULTIPLIED_BASE));
            mob.setHealth(Math.min(originalHealth * 100.0F, mob.getMaxHealth()));
        });
    }
}
