package com.slopdims;

import java.util.Random;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

/** Generates a small Jumblewood village at fixed world-seed positions in The Jumble. */
public final class SheldonVillage {
    private static final ResourceKey<Level> JUMBLE =
        ResourceKey.create(Registries.DIMENSION, SlopDims.id("jumble"));
    private static final int CELL_SIZE = 768;
    private static final int GENERATE_RADIUS = 120;
    private static final int DISCOVER_RADIUS = 24;
    private static final String DISCOVERY_TAG = "slopdims_bazinga_discovered";

    private SheldonVillage() {}

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(SheldonVillage::tick);
    }

    private static void tick(MinecraftServer server) {
        if (server.getTickCount() % 20 != 0) return;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!(player.level() instanceof ServerLevel level) || level.dimension() != JUMBLE) continue;

            int cellX = Math.floorDiv(player.blockPosition().getX(), CELL_SIZE);
            int cellZ = Math.floorDiv(player.blockPosition().getZ(), CELL_SIZE);

            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    Candidate village = candidate(level, cellX + dx, cellZ + dz);
                    double offsetX = player.getX() - (village.x + 0.5);
                    double offsetZ = player.getZ() - (village.z + 0.5);
                    double distanceSquared = offsetX * offsetX + offsetZ * offsetZ;
                    if (distanceSquared > GENERATE_RADIUS * GENERATE_RADIUS) continue;

                    if (!level.hasChunkAt(new BlockPos(village.x, player.blockPosition().getY(), village.z))) continue;

                    int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, village.x, village.z);
                    int markerY = findMarkerY(level, village.x, village.z, surfaceY);
                    int floorY;
                    if (markerY == Integer.MIN_VALUE) {
                        BlockState ground = level.getBlockState(new BlockPos(village.x, surfaceY - 1, village.z));
                        if (ground.isAir() || !ground.getFluidState().isEmpty()) continue;
                        floorY = surfaceY - 1;
                        buildVillage(level, village.x, village.z, floorY);
                    } else {
                        floorY = markerY + 1;
                    }

                    ensureSheldon(level, village.x, village.z, floorY + 1);

                    if (distanceSquared <= DISCOVER_RADIUS * DISCOVER_RADIUS
                        && !player.getTags().contains(DISCOVERY_TAG)) {
                        player.addTag(DISCOVERY_TAG);
                        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                            "execute as " + player.getStringUUID()
                                + " at @s run advancement grant @s only slopdims:jumble/bazinga");
                        player.sendSystemMessage(Component.literal("Discovered Sheldon Village! Bazinga!"));
                    }
                }
            }
        }
    }

    private static Candidate candidate(ServerLevel level, int cellX, int cellZ) {
        long seed = level.getSeed()
            ^ ((long) cellX * 341873128712L)
            ^ ((long) cellZ * 132897987541L)
            ^ 0x5E1D0A11L;
        Random random = new Random(seed);
        int x = cellX * CELL_SIZE + 96 + random.nextInt(CELL_SIZE - 192);
        int z = cellZ * CELL_SIZE + 96 + random.nextInt(CELL_SIZE - 192);
        return new Candidate(x, z);
    }

    private static int findMarkerY(ServerLevel level, int x, int z, int surfaceY) {
        for (int y = surfaceY - 6; y <= surfaceY + 2; y++) {
            if (level.getBlockState(new BlockPos(x, y, z)).is(Blocks.STRUCTURE_VOID)) return y;
        }
        return Integer.MIN_VALUE;
    }

    private static void buildVillage(ServerLevel level, int x, int z, int floorY) {
        BlockState planks = SlopDims.JUMBLEWOOD_PLANKS.defaultBlockState();
        BlockState logs = SlopDims.JUMBLEWOOD_LOG.defaultBlockState();
        BlockState stripped = SlopDims.STRIPPED_JUMBLEWOOD_LOG.defaultBlockState();
        BlockState xLogs = logs.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        BlockState zLogs = logs.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);

        for (int dx = -14; dx <= 14; dx++) {
            for (int dz = -14; dz <= 14; dz++) {
                for (int dy = 1; dy <= 6; dy++) {
                    BlockPos clear = new BlockPos(x + dx, floorY + dy, z + dz);
                    if (!level.getBlockState(clear).isAir()) {
                        level.setBlock(clear, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
                level.setBlock(new BlockPos(x + dx, floorY, z + dz), planks, 3);
                if (dx % 7 == 0 && dz % 7 == 0) {
                    for (int down = 1; down <= 8; down++) {
                        BlockPos support = new BlockPos(x + dx, floorY - down, z + dz);
                        BlockState existing = level.getBlockState(support);
                        if (!existing.isAir() && existing.getFluidState().isEmpty()) break;
                        level.setBlock(support, stripped, 3);
                    }
                }
            }
        }

        for (int step = -12; step <= 12; step++) {
            for (int width = -1; width <= 1; width++) {
                level.setBlock(new BlockPos(x + step, floorY, z + width), xLogs, 3);
                level.setBlock(new BlockPos(x + width, floorY, z + step), zLogs, 3);
            }
        }

        for (int sideX : new int[]{-1, 1}) {
            for (int sideZ : new int[]{-1, 1}) {
                int houseX = x + sideX * 9;
                int houseZ = z + sideZ * 9;
                buildHouse(level, houseX, houseZ, floorY);
                for (int step = 0; step <= 9; step++) {
                    level.setBlock(new BlockPos(x + sideX * step, floorY, z + sideZ * 6), xLogs, 3);
                    level.setBlock(new BlockPos(x + sideX * 6, floorY, z + sideZ * step), zLogs, 3);
                }
            }
        }

        for (int dx : new int[]{-5, 5}) {
            for (int dz : new int[]{-5, 5}) {
                for (int dy = 1; dy <= 3; dy++) {
                    level.setBlock(new BlockPos(x + dx, floorY + dy, z + dz), stripped, 3);
                }
                level.setBlock(new BlockPos(x + dx, floorY + 4, z + dz), Blocks.LANTERN.defaultBlockState(), 3);
            }
        }
        level.setBlock(new BlockPos(x, floorY + 1, z - 5), logs, 3);
        level.setBlock(new BlockPos(x, floorY + 2, z - 5), logs, 3);
        level.setBlock(new BlockPos(x, floorY + 3, z - 5), Blocks.BELL.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x, floorY - 1, z), Blocks.STRUCTURE_VOID.defaultBlockState(), 3);
    }

    private static void buildHouse(ServerLevel level, int centerX, int centerZ, int floorY) {
        BlockState planks = SlopDims.JUMBLEWOOD_PLANKS.defaultBlockState();
        BlockState logs = SlopDims.JUMBLEWOOD_LOG.defaultBlockState();
        BlockState glass = Blocks.GLASS_PANE.defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                level.setBlock(new BlockPos(centerX + dx, floorY, centerZ + dz), planks, 3);
                for (int dy = 1; dy <= 4; dy++) {
                    boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                    BlockPos wall = new BlockPos(centerX + dx, floorY + dy, centerZ + dz);
                    if (!edge) {
                        level.setBlock(wall, Blocks.AIR.defaultBlockState(), 3);
                    } else if (Math.abs(dx) == 3 && Math.abs(dz) == 3) {
                        level.setBlock(wall, logs, 3);
                    } else if (dz == -3 && dx == 0 && dy <= 2) {
                        level.setBlock(wall, Blocks.AIR.defaultBlockState(), 3);
                    } else if (dy == 2 && ((dx == 0 && Math.abs(dz) == 3) || (dz == 0 && Math.abs(dx) == 3))) {
                        level.setBlock(wall, glass, 3);
                    } else {
                        level.setBlock(wall, planks, 3);
                    }
                }
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                BlockPos roof = new BlockPos(centerX + dx, floorY + 5, centerZ + dz);
                level.setBlock(roof, Math.abs(dx) == 3 || Math.abs(dz) == 3 ? logs : planks, 3);
            }
        }
    }

    private static void ensureSheldon(ServerLevel level, int x, int z, int spawnY) {
        AABB area = new AABB(x - 3, spawnY - 1, z - 3, x + 4, spawnY + 4, z + 4);
        boolean present = !level.getEntitiesOfClass(SlopCreature.class, area,
            entity -> entity.getCreatureStyle() == 11).isEmpty();
        if (present) return;
        SlopCreature sheldon = new SlopCreature(SlopCreatures.SHELDON, level, 11);
        sheldon.snapTo(x + 0.5, spawnY, z + 0.5, 0.0F, 0.0F);
        sheldon.setCustomName(Component.literal("Sheldon"));
        sheldon.setCustomNameVisible(true);
        sheldon.setPersistenceRequired();
        level.addFreshEntity(sheldon);
    }

    private record Candidate(int x, int z) {}
}
