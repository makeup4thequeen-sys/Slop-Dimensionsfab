package com.slopdims;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.advancements.AdvancementHolder;

/** Endgame mob-health scaling, unlocked by the Hellsteel Endgame advancement. */
public final class MobHealthScaling {
    private static final Identifier ADVANCEMENT_ID =
        Identifier.fromNamespaceAndPath(SlopDims.MOD_ID, "endgame");
    private static final Identifier HEALTH_MODIFIER =
        Identifier.fromNamespaceAndPath(SlopDims.MOD_ID, "mob_health_x100");
    private static boolean activated;
    private static int scanTicks;

    private MobHealthScaling() {}

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(MobHealthScaling::tick);
    }

    private static void tick(final MinecraftServer server) {
        if (!activated) {
            final AdvancementHolder advancement = server.getAdvancements().get(ADVANCEMENT_ID);
            if (advancement == null) return;

            for (var player : server.getPlayerList().getPlayers()) {
                if (player.getAdvancements().getOrStartProgress(advancement).isDone()) {
                    activated = true;
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "NOW THIS IS ENDGAME: Every mob now has 100x health."
                    ).withStyle(net.minecraft.ChatFormatting.DARK_RED, net.minecraft.ChatFormatting.BOLD));
                    scanAllLoadedMobs(server);
                    return;
                }
            }
            return;
        }

        // Fabric API's entity-load event is unavailable in this project's API version.
        // A periodic scan also catches mobs that spawn after the advancement is unlocked.
        if (++scanTicks >= 20) {
            scanTicks = 0;
            scanAllLoadedMobs(server);
        }
    }

    private static void scanAllLoadedMobs(final MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof Mob mob) apply(mob);
            }
        }
    }

    private static void apply(final Mob mob) {
        AttributeInstance maxHealth = mob.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null || maxHealth.hasModifier(HEALTH_MODIFIER)) return;

        float oldHealth = mob.getHealth();
        maxHealth.addPermanentModifier(new AttributeModifier(
            HEALTH_MODIFIER, 99.0D, Operation.ADD_MULTIPLIED_BASE));
        mob.setHealth(Math.min(oldHealth * 100.0F, mob.getMaxHealth()));
    }
}
