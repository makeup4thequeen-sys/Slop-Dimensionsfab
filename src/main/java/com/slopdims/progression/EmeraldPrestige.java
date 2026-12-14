package com.slopdims.progression;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.slopdims.SlopDims;
import com.slopdims.storage.TripleChestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public final class EmeraldPrestige {
    private static final String OBJECTIVE_NAME = "slopdims_rank";
    private static final int[] COSTS = {0, 100, 200, 350, 600, 1000, 1750, 3000, 5000, 8000, 12000};
    private static final String[] NAMES = {
        "Basic", "Copper", "Silver", "Gold", "Diamond", "Emerald Elite",
        "Obsidian", "Netherite", "Celestial", "Ascendant", "Slop Legend"
    };
    private static final Identifier HEALTH_MODIFIER = Identifier.fromNamespaceAndPath(SlopDims.MOD_ID, "prestige_health");
    private static final Identifier SPEED_MODIFIER = Identifier.fromNamespaceAndPath(SlopDims.MOD_ID, "prestige_speed");
    private static final Map<UUID, Integer> APPLIED_RANKS = new HashMap<>();

    private EmeraldPrestige() {}

    private static Objective objective(MinecraftServer server) {
        Scoreboard scoreboard = server.getScoreboard();
        Objective objective = scoreboard.getObjective(OBJECTIVE_NAME);
        if (objective == null) {
            objective = scoreboard.addObjective(
                OBJECTIVE_NAME,
                ObjectiveCriteria.DUMMY,
                Component.literal("Emerald Prestige"),
                ObjectiveCriteria.RenderType.INTEGER,
                false,
                null
            );
        }
        return objective;
    }

    public static int getRank(ServerPlayer player) {
        Objective objective = objective(player.level().getServer());
        ScoreAccess score = player.level().getServer().getScoreboard()
            .getOrCreatePlayerScore(player, objective);
        return Math.max(0, Math.min(NAMES.length - 1, score.get()));
    }

    public static String getRankName(int rank) {
        return NAMES[Math.max(0, Math.min(NAMES.length - 1, rank))];
    }

    public static int getRankCost(int rank) {
        return COSTS[Math.max(1, Math.min(COSTS.length - 1, rank))];
    }

    public static int boostExperience(ServerPlayer player, int amount) {
        int rank = getRank(player);
        if (amount <= 0 || rank == 0) return amount;
        return Math.max(amount, Math.round(amount * (1.0F + rank * 0.05F)));
    }

    public static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            applyPerksIfNeeded(player);
        }
    }

    private static void applyPerksIfNeeded(ServerPlayer player) {
        int rank = getRank(player);
        AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        boolean hasHealth = health != null && health.hasModifier(HEALTH_MODIFIER);
        boolean hasSpeed = speed != null && speed.hasModifier(SPEED_MODIFIER);
        Integer last = APPLIED_RANKS.get(player.getUUID());
        if (last != null && last == rank
                && (rank < 3 || hasHealth)
                && (rank < 4 || hasSpeed)) {
            return;
        }

        if (health != null) {
            health.removeModifier(HEALTH_MODIFIER);
            // Each prestige milestone adds its reward to all earlier milestones.
            double bonus = (rank >= 3 ? 2.0 : 0.0)
                + (rank >= 5 ? 4.0 : 0.0)
                + (rank >= 7 ? 6.0 : 0.0)
                + (rank >= 10 ? 8.0 : 0.0);
            if (bonus > 0) {
                health.addPermanentModifier(new AttributeModifier(
                    HEALTH_MODIFIER, bonus, Operation.ADD_VALUE));
            }
        }
        if (speed != null) {
            speed.removeModifier(SPEED_MODIFIER);
            // Movement-speed rewards from each milestone stack together.
            double bonus = (rank >= 4 ? 0.03 : 0.0)
                + (rank >= 5 ? 0.06 : 0.0)
                + (rank >= 8 ? 0.09 : 0.0)
                + (rank >= 10 ? 0.12 : 0.0);
            if (bonus > 0) {
                speed.addPermanentModifier(new AttributeModifier(
                    SPEED_MODIFIER, bonus, Operation.ADD_MULTIPLIED_BASE));
            }
        }
        APPLIED_RANKS.put(player.getUUID(), rank);
    }

    public static boolean purchase(ServerPlayer player, int requestedRank) {
        int currentRank = getRank(player);
        if (requestedRank != currentRank + 1 || requestedRank < 1 || requestedRank >= NAMES.length) {
            player.sendSystemMessage(Component.literal(
                "You must purchase ranks in order. Your current rank is " + getRankName(currentRank) + "."));
            return false;
        }

        int cost = COSTS[requestedRank];
        List<Container> nearbyChests = findNearbyChests(player);
        int available = player.getInventory().countItem(Items.EMERALD);
        for (Container chest : nearbyChests) {
            available += chest.countItem(Items.EMERALD);
        }
        if (available < cost) {
            player.sendSystemMessage(Component.literal(
                "You need " + cost + " emeralds. You have " + available
                    + " in your inventory and nearby chests."));
            return false;
        }

        int remaining = removeEmeralds(player.getInventory(), cost);
        for (Container chest : nearbyChests) {
            if (remaining <= 0) break;
            remaining = removeEmeralds(chest, remaining);
        }
        if (remaining != 0) {
            player.sendSystemMessage(Component.literal("The emerald payment could not be completed."));
            return false;
        }

        Objective objective = objective(player.level().getServer());
        player.level().getServer().getScoreboard()
            .getOrCreatePlayerScore(player, objective).set(requestedRank);
        applyPerksIfNeeded(player);
        player.sendSystemMessage(Component.literal(
            "Emerald Prestige upgraded: " + getRankName(requestedRank) + "!"));
        return true;
    }

    private static List<Container> findNearbyChests(ServerPlayer player) {
        List<Container> result = new ArrayList<>();
        ServerLevel level = player.level();
        BlockPos center = player.blockPosition();
        for (int x = -8; x <= 8; x++) {
            for (int y = -4; y <= 4; y++) {
                for (int z = -8; z <= 8; z++) {
                    BlockPos pos = center.offset(x, y, z);
                    if (!level.isLoaded(pos)) continue;
                    BlockEntity blockEntity = level.getBlockEntity(pos);
                    if (blockEntity instanceof ChestBlockEntity
                            || blockEntity instanceof TripleChestBlockEntity) {
                        result.add((Container) blockEntity);
                    }
                }
            }
        }
        return result;
    }

    private static int removeEmeralds(Container container, int amount) {
        int remaining = amount;
        for (int i = 0; i < container.getContainerSize() && remaining > 0; i++) {
            ItemStack stack = container.getItem(i);
            if (stack.is(Items.EMERALD)) {
                int removed = Math.min(remaining, stack.getCount());
                stack.shrink(removed);
                remaining -= removed;
                if (stack.isEmpty()) container.setItem(i, ItemStack.EMPTY);
                container.setChanged();
            }
        }
        return remaining;
    }
}
