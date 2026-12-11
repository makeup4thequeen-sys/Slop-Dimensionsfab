package com.slopdims;

import java.util.Random;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Creates deterministic dungeon sites as players explore the two Slop dimensions. */
public final class SlopDungeons {
    private static final ResourceKey<Level> JUMBLE =
        ResourceKey.create(Registries.DIMENSION, SlopDims.id("jumble"));
    private static final ResourceKey<Level> BLOSSOMLANDS =
        ResourceKey.create(Registries.DIMENSION, SlopDims.id("blossomlands"));
    private static final int CELL_SIZE = 768;
    private static final int GENERATE_RADIUS = 120;

    private SlopDungeons() {}

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(SlopDungeons::tick);
    }

    private static void tick(MinecraftServer server) {
        if (server.getTickCount() % 20 != 0) return;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!(player.level() instanceof ServerLevel level)) continue;
            boolean jumble = level.dimension() == JUMBLE;
            boolean blossom = level.dimension() == BLOSSOMLANDS;
            if (!jumble && !blossom) continue;

            int cellX = Math.floorDiv(player.blockPosition().getX(), CELL_SIZE);
            int cellZ = Math.floorDiv(player.blockPosition().getZ(), CELL_SIZE);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    Candidate candidate = candidate(level, cellX + dx, cellZ + dz, jumble);
                    double ox = player.getX() - (candidate.x + 0.5);
                    double oz = player.getZ() - (candidate.z + 0.5);
                    if (ox * ox + oz * oz > GENERATE_RADIUS * GENERATE_RADIUS) continue;

                    BlockPos chunkProbe = new BlockPos(candidate.x, player.blockPosition().getY(), candidate.z);
                    if (!level.hasChunkAt(chunkProbe)) continue;

                    int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        candidate.x, candidate.z) - 1;
                    int floorY = jumble && candidate.underground
                        ? Math.min(surfaceY - 12, 12 + candidate.random.nextInt(24))
                        : surfaceY;
                    if (floorY < level.getMinY() + 8) continue;

                    BlockPos marker = new BlockPos(candidate.x, floorY - 1, candidate.z);
                    if (level.getBlockState(marker).is(Blocks.STRUCTURE_VOID)) continue;
                    build(level, candidate.x, candidate.z, floorY, jumble);
                }
            }
        }
    }

    private static Candidate candidate(ServerLevel level, int cellX, int cellZ, boolean jumble) {
        long seed = level.getSeed()
            ^ ((long) cellX * 341873128712L)
            ^ ((long) cellZ * 132897987541L)
            ^ (jumble ? 0x4A554D424C45444CL : 0x424C4F4F4D444E47L);
        Random random = new Random(seed);
        int x = cellX * CELL_SIZE + 128 + random.nextInt(CELL_SIZE - 256);
        int z = cellZ * CELL_SIZE + 128 + random.nextInt(CELL_SIZE - 256);
        boolean underground = jumble && random.nextBoolean();
        return new Candidate(x, z, underground, random);
    }

    private static void build(ServerLevel level, int x, int z, int floorY, boolean jumble) {
        BlockState floor = jumble ? Blocks.DEEPSLATE_BRICKS.defaultBlockState()
            : Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState wall = jumble ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState()
            : Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        BlockState trim = jumble ? Blocks.POLISHED_DEEPSLATE.defaultBlockState()
            : Blocks.CHERRY_PLANKS.defaultBlockState();
        BlockState ceiling = jumble ? Blocks.DEEPSLATE_TILES.defaultBlockState()
            : Blocks.PINK_TERRACOTTA.defaultBlockState();

        // Clear the room volume first. Underground variants become a sealed chamber;
        // surface variants become a squat, roofed ruin with an open entrance.
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                for (int dy = 1; dy <= 6; dy++) {
                    BlockPos inside = new BlockPos(x + dx, floorY + dy, z + dz);
                    level.setBlock(inside, Blocks.AIR.defaultBlockState(), 3);
                }
                level.setBlock(new BlockPos(x + dx, floorY, z + dz), floor, 3);
                level.setBlock(new BlockPos(x + dx, floorY + 6, z + dz), ceiling, 3);
            }
        }

        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                if (Math.abs(dx) != 7 && Math.abs(dz) != 7) continue;
                for (int dy = 1; dy <= 5; dy++) {
                    boolean doorway = !jumble && dz == -7 && Math.abs(dx) <= 1 && dy <= 3;
                    if (!doorway) {
                        level.setBlock(new BlockPos(x + dx, floorY + dy, z + dz), wall, 3);
                    }
                }
            }
        }

        // Reinforce the corners and add a recognizable central path.
        for (int dx : new int[]{-7, 7}) {
            for (int dz : new int[]{-7, 7}) {
                for (int dy = 1; dy <= 5; dy++) {
                    level.setBlock(new BlockPos(x + dx, floorY + dy, z + dz), trim, 3);
                }
            }
        }
        for (int step = -4; step <= 4; step++) {
            level.setBlock(new BlockPos(x + step, floorY, z), trim, 3);
            level.setBlock(new BlockPos(x, floorY, z + step), trim, 3);
        }

        // Place a vanilla dungeon loot chest so the normal dungeon loot pool is used.
        BlockPos chest = new BlockPos(x + 3, floorY + 1, z + 3);
        level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 3);
        RandomizableContainer.setBlockEntityLootTable(
            level, level.getRandom(), chest, net.minecraft.world.level.storage.loot.BuiltInLootTables.SIMPLE_DUNGEON);

        // Invisible marker below the floor prevents repeat generation in this cell.
        level.setBlock(new BlockPos(x, floorY - 1, z), Blocks.STRUCTURE_VOID.defaultBlockState(), 3);
    }

    private record Candidate(int x, int z, boolean underground, Random random) {}
}
