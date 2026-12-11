package com.slopdims;

import java.util.List;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;

/** Entity registrations and dimension-aware natural spawning for all Slop creatures. */
public final class SlopCreatures {
    private SlopCreatures() {}

    public static final EntityType<SlopCreature> PETAL_STALKER = register("petal_stalker", 0.8F, 1.65F, 0, 24, 0.28, 4, 1);
    public static final EntityType<SlopCreature> THORNBACK = register("thornback", 1.25F, 1.15F, 1, 34, 0.22, 6, 5);
    public static final EntityType<SlopCreature> NECTAR_WISP = register("nectar_wisp", 0.7F, 1.0F, 2, 18, 0.34, 3, 0);
    public static final EntityType<SlopCreature> BRIARLING = register("briarling", 0.65F, 0.9F, 3, 16, 0.31, 3, 0);
    public static final EntityType<SlopCreature> ROSEGUARD = register("roseguard", 1.1F, 2.1F, 4, 48, 0.20, 8, 8);

    public static final EntityType<SlopCreature> STATIC_HOUND = register("static_hound", 1.0F, 0.9F, 5, 30, 0.36, 5, 1);
    public static final EntityType<SlopCreature> GLITCH_MITE = register("glitch_mite", 0.55F, 0.7F, 6, 12, 0.42, 2, 0);
    public static final EntityType<SlopCreature> NULL_WALKER = register("null_walker", 0.9F, 2.0F, 7, 42, 0.24, 7, 4);
    public static final EntityType<SlopCreature> FRACTURE_BRUTE = register("fracture_brute", 1.5F, 2.8F, 8, 64, 0.18, 10, 10);
    public static final EntityType<SlopCreature> ERROR_WRAITH = register("error_wraith", 0.85F, 1.9F, 9, 26, 0.32, 6, 2);

    public static final EntityType<SlopCreature> SPINE_FLOATER = register("spine_floater", 2.0F, 3.4F, 10, 260, 0.26, 16, 12);
    public static final EntityType<SlopCreature> SHELDON = register("sheldon", 1.1F, 1.8F, 11, 20, 0.18, 0, 0, MobCategory.CREATURE);
    public static final EntityType<Creeper> NETHERRACK_CREEPER = registerNetherrackCreeper();

    private static EntityType<Creeper> registerNetherrackCreeper() {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, SlopDims.id("netherrack_creeper"));
        EntityType<Creeper> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
            EntityType.Builder.<Creeper>of(Creeper::new, MobCategory.MONSTER)
                .sized(0.6F, 1.7F).clientTrackingRange(8).notInPeaceful().build(key));
        FabricDefaultAttributeRegistry.register(type, Creeper.createAttributes());
        return type;
    }

    private static EntityType<SlopCreature> register(String name, float width, float height, int style,
                                                       double health, double speed, double damage, double armor) {
        return register(name, width, height, style, health, speed, damage, armor, MobCategory.MONSTER);
    }

    private static EntityType<SlopCreature> register(String name, float width, float height, int style,
                                                       double health, double speed, double damage, double armor,
                                                       MobCategory category) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, SlopDims.id(name));
        EntityType<SlopCreature> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
            EntityType.Builder.<SlopCreature>of((entityType, level) -> new SlopCreature(entityType, level, style), category)
                .sized(width, height).clientTrackingRange(10).build(key));
        FabricDefaultAttributeRegistry.register(type, SlopCreature.attributes(health, speed, damage, armor));
        return type;
    }

    private static final List<EntityType<SlopCreature>> BLOSSOM_MOBS =
        List.of(PETAL_STALKER, THORNBACK, NECTAR_WISP, BRIARLING, ROSEGUARD);
    private static final List<EntityType<SlopCreature>> JUMBLE_MOBS =
        List.of(STATIC_HOUND, GLITCH_MITE, NULL_WALKER, FRACTURE_BRUTE, ERROR_WRAITH);
    private static final ResourceKey<Level> BLOSSOMLANDS =
        ResourceKey.create(Registries.DIMENSION, SlopDims.id("blossomlands"));
    private static final ResourceKey<Level> JUMBLE =
        ResourceKey.create(Registries.DIMENSION, SlopDims.id("jumble"));

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(SlopCreatures::spawnDimensionCreatures);
    }

    private static void spawnDimensionCreatures(MinecraftServer server) {
        int tick = server.getTickCount();
        if (tick % 200 != 0) return;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!(player.level() instanceof ServerLevel level)) continue;
            if (level.dimension() == Level.NETHER && level.getRandom().nextInt(4) == 0
                && level.getEntitiesOfClass(Creeper.class, player.getBoundingBox().inflate(40), mob -> mob.getType() == NETHERRACK_CREEPER).size() < 5) {
                spawnNetherrackCreeper(level, player);
            }
            boolean blossom = level.dimension() == BLOSSOMLANDS;
            boolean jumble = level.dimension() == JUMBLE;
            if (!blossom && !jumble) continue;

            if (level.getRandom().nextInt(4) == 0) {
                List<EntityType<SlopCreature>> pool = blossom ? BLOSSOM_MOBS : JUMBLE_MOBS;
                if (level.getEntitiesOfClass(SlopCreature.class, player.getBoundingBox().inflate(40),
                    mob -> mob.getCreatureStyle() < 10).size() < 8) {
                    EntityType<SlopCreature> chosen = pool.get(level.getRandom().nextInt(pool.size()));
                    spawnNearPlayer(level, player, chosen, pool.indexOf(chosen) + (blossom ? 0 : 5));
                }
            }

            // The Spine Floater is a rare boss encounter, and can only appear in The Jumble.
            if (jumble && tick % 1200 == 0 && level.getRandom().nextInt(5) == 0
                && level.getEntitiesOfClass(SlopCreature.class, player.getBoundingBox().inflate(96),
                    mob -> mob.getCreatureStyle() == 10).isEmpty()) {
                spawnNearPlayer(level, player, SPINE_FLOATER, 10);
            }
        }
    }

    private static void spawnNetherrackCreeper(ServerLevel level, ServerPlayer player) {
        int x = player.blockPosition().getX() + level.getRandom().nextInt(25) - 12;
        int z = player.blockPosition().getZ() + level.getRandom().nextInt(25) - 12;
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos pos = new BlockPos(x, y, z);
        if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()) return;
        Creeper creeper = NETHERRACK_CREEPER.create(level, EntitySpawnReason.NATURAL);
        if (creeper == null) return;
        creeper.snapTo(x + 0.5, y, z + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(creeper);
    }

    private static void spawnNearPlayer(ServerLevel level, ServerPlayer player,
                                        EntityType<SlopCreature> type, int style) {
        int x = player.blockPosition().getX() + level.getRandom().nextInt(25) - 12;
        int z = player.blockPosition().getZ() + level.getRandom().nextInt(25) - 12;
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos pos = new BlockPos(x, y, z);
        if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()) return;
        SlopCreature creature = new SlopCreature(type, level, style);
        creature.snapTo(x + 0.5, y, z + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(creature);
    }
}
