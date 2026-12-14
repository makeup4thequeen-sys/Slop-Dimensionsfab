package com.slopdims;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Extremely overpowered right-click mace launch and automatic landing wind burst. */
public final class MaceBoost {
    private static final double LAUNCH_VELOCITY = 4.0D; // approximately 100 blocks of rise
    private static final double LANDING_BURST_VELOCITY = 1.65D;
    private static final Set<UUID> PENDING_LANDINGS = new HashSet<>();
    private static final Set<UUID> HAS_BEEN_AIRBORNE = new HashSet<>();

    private MaceBoost() {}

    public static void launch(ServerPlayer player) {
        Vec3 current = player.getDeltaMovement();
        player.setDeltaMovement(current.x, LAUNCH_VELOCITY, current.z);
        player.fallDistance = 0.0F;
        player.hurtMarked = true;
        PENDING_LANDINGS.add(player.getUUID());
        HAS_BEEN_AIRBORNE.remove(player.getUUID());
    }

    public static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID id = player.getUUID();
            if (!PENDING_LANDINGS.contains(id)) continue;

            if (!player.onGround()) {
                HAS_BEEN_AIRBORNE.add(id);
                continue;
            }
            if (!HAS_BEEN_AIRBORNE.remove(id)) continue;

            PENDING_LANDINGS.remove(id);
            windBurst(player);
        }
    }

    private static void windBurst(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 motion = player.getDeltaMovement();
        player.setDeltaMovement(motion.x, LANDING_BURST_VELOCITY, motion.z);
        player.fallDistance = 0.0F;
        player.hurtMarked = true;

        AABB area = player.getBoundingBox().inflate(6.0D, 3.0D, 6.0D);
        for (Entity entity : level.getEntities(player, area, Entity::isAlive)) {
            Vec3 away = entity.position().subtract(player.position());
            Vec3 horizontal = new Vec3(away.x, 0.0D, away.z);
            if (horizontal.lengthSqr() < 0.0001D) horizontal = new Vec3(0.0D, 0.0D, 1.0D);
            horizontal = horizontal.normalize().scale(1.35D);
            entity.push(horizontal.x, 0.85D, horizontal.z);
            entity.hurtMarked = true;
        }

        level.sendParticles(ParticleTypes.GUST_EMITTER_LARGE,
                player.getX(), player.getY() + 0.15D, player.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.playSound(null, player.blockPosition(), SoundEvents.WIND_CHARGE_BURST,
                SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
