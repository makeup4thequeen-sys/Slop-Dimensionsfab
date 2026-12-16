package com.slopdims;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A small floating island made of Alpha blocks, high above The Jumble.
 *
 * It is built the first time a player is in The Jumble. If the grass block in the middle
 * is already there, nothing happens, so it is only ever built once per world.
 * Find it with: /execute in slopdims:jumble run tp @s 128 272 128
 */
final class AlphaIsland {
    static final int CENTER_X = 128;
    static final int CENTER_Z = 128;
    /** Y of the grass surface. */
    static final int SURFACE_Y = 270;

    private static final int RADIUS = 11;
    private static final int CLEAR_RADIUS = 14;
    private static final int FLAGS = Block.UPDATE_CLIENTS;

    /** The server this has already been checked for, so a new world in the same session is checked again. */
    private static MinecraftServer checkedFor;

    private AlphaIsland() {
    }

    static void tick(final MinecraftServer server) {
        if (server.getTickCount() % 20 != 0) return;
        ServerLevel jumbleLevel = server.getLevel(SlopDims.JUMBLE);
        if (jumbleLevel != null) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (player.level() == jumbleLevel
                    && player.blockPosition().distSqr(new BlockPos(CENTER_X, SURFACE_Y, CENTER_Z)) <= 18 * 18) {
                    final var advancement = server.getAdvancements().get(SlopDims.id("jumble/this_is_very_familiar"));
                    if (advancement != null) {
                        player.getAdvancements().award(advancement, "discovered");
                    }
                }
            }
        }
        if (checkedFor == server) return;
        boolean someoneInJumble = false;
        for (final ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.level().dimension() == SlopDims.JUMBLE) {
                someoneInJumble = true;
                break;
            }
        }
        if (!someoneInJumble) {
            return;
        }
        final ServerLevel level = server.getLevel(SlopDims.JUMBLE);
        if (level == null) {
            return;
        }
        checkedFor = server;
        if (level.getBlockState(new BlockPos(CENTER_X, SURFACE_Y, CENTER_Z)).is(SlopDims.ALPHA_GRASS)) {
            return;
        }
        build(level);
    }

    private static void build(final ServerLevel level) {
        // Make sure the chunks exist before placing blocks in them.
        for (int cx = (CENTER_X - 18) >> 4; cx <= (CENTER_X + 18) >> 4; cx++) {
            for (int cz = (CENTER_Z - 18) >> 4; cz <= (CENTER_Z + 18) >> 4; cz++) {
                level.getChunk(cx, cz);
            }
        }

        // Carve out any mountain that is in the way.
        final BlockState air = Blocks.AIR.defaultBlockState();
        for (int dx = -CLEAR_RADIUS; dx <= CLEAR_RADIUS; dx++) {
            for (int dz = -CLEAR_RADIUS; dz <= CLEAR_RADIUS; dz++) {
                if (dx * dx + dz * dz > CLEAR_RADIUS * CLEAR_RADIUS) {
                    continue;
                }
                for (int y = SURFACE_Y - 14; y <= SURFACE_Y + 14; y++) {
                    final BlockPos pos = new BlockPos(CENTER_X + dx, y, CENTER_Z + dz);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, air, FLAGS);
                    }
                }
            }
        }

        final BlockState grass = SlopDims.ALPHA_GRASS.defaultBlockState();
        final BlockState dirt = SlopDims.ALPHA_DIRT.defaultBlockState();
        final BlockState stone = SlopDims.ALPHA_COBBLESTONE.defaultBlockState();

        // The island: grass on top, three layers of dirt, and a cobblestone keel underneath.
        for (int dx = -RADIUS - 3; dx <= RADIUS + 3; dx++) {
            for (int dz = -RADIUS - 3; dz <= RADIUS + 3; dz++) {
                final double dist = Math.sqrt(dx * dx + dz * dz);
                final double theta = Math.atan2(dz, dx);
                final double edge = RADIUS + 1.5 * Math.sin(3 * theta) + Math.cos(5 * theta);
                if (dist > edge) {
                    continue;
                }
                set(level, dx, 0, dz, grass);
                for (int y = 1; y <= 3; y++) {
                    set(level, dx, -y, dz, dirt);
                }
                final int keel = (int) Math.round((edge - dist) * 0.9);
                for (int y = 4; y < 4 + keel; y++) {
                    set(level, dx, -y, dz, stone);
                }
            }
        }

        tree(level, -5, 3, 5);
        tree(level, 4, -6, 6);
        hut(level, 2, 1);
    }

    /** A classic blobby Alpha tree. (x, z) are offsets from the island centre. */
    private static void tree(final ServerLevel level, final int x, final int z, final int height) {
        final BlockState wood = SlopDims.ALPHA_WOOD.defaultBlockState();
        final BlockState leaf = SlopDims.ALPHA_LEAF.defaultBlockState();
        final int top = height;
        // leaves first, so the trunk always wins where they overlap
        for (int dy = top - 2; dy <= top + 1; dy++) {
            final int r = dy >= top ? 1 : 2;
            for (int lx = -r; lx <= r; lx++) {
                for (int lz = -r; lz <= r; lz++) {
                    final boolean corner = Math.abs(lx) == r && Math.abs(lz) == r;
                    if (corner && (r == 1 || ((lx + lz + dy) & 1) == 0)) {
                        continue; // trim some corners so it is not a perfect cube
                    }
                    setIfAir(level, x + lx, dy, z + lz, leaf);
                }
            }
        }
        for (int dy = 1; dy <= top; dy++) {
            set(level, x, dy, z, wood);
        }
    }

    /** A 5x5 cobblestone hut with wooden corner posts and an open doorway facing the middle of the island. */
    private static void hut(final ServerLevel level, final int x0, final int z0) {
        final BlockState wood = SlopDims.ALPHA_WOOD.defaultBlockState();
        final BlockState stone = SlopDims.ALPHA_COBBLESTONE.defaultBlockState();
        final BlockState air = Blocks.AIR.defaultBlockState();
        for (int dx = 0; dx < 5; dx++) {
            for (int dz = 0; dz < 5; dz++) {
                final boolean edge = dx == 0 || dx == 4 || dz == 0 || dz == 4;
                final boolean corner = (dx == 0 || dx == 4) && (dz == 0 || dz == 4);
                for (int y = 1; y <= 3; y++) {
                    if (corner) {
                        set(level, x0 + dx, y, z0 + dz, wood);
                    } else if (edge) {
                        set(level, x0 + dx, y, z0 + dz, stone);
                    } else {
                        set(level, x0 + dx, y, z0 + dz, air);
                    }
                }
                set(level, x0 + dx, 4, z0 + dz, stone); // roof
            }
        }
        // doorway on the west wall, windows in the other three
        set(level, x0, 1, z0 + 2, air);
        set(level, x0, 2, z0 + 2, air);
        set(level, x0 + 4, 2, z0 + 2, air);
        set(level, x0 + 2, 2, z0, air);
        set(level, x0 + 2, 2, z0 + 4, air);
    }

    private static void set(final ServerLevel level, final int dx, final int dy, final int dz, final BlockState state) {
        level.setBlock(new BlockPos(CENTER_X + dx, SURFACE_Y + dy, CENTER_Z + dz), state, FLAGS);
    }

    private static void setIfAir(final ServerLevel level, final int dx, final int dy, final int dz, final BlockState state) {
        final BlockPos pos = new BlockPos(CENTER_X + dx, SURFACE_Y + dy, CENTER_Z + dz);
        if (level.getBlockState(pos).isAir()) {
            level.setBlock(pos, state, FLAGS);
        }
    }
}
