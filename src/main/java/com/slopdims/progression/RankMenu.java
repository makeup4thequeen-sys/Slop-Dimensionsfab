package com.slopdims.progression;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class RankMenu extends ChestMenu {
    private static final int[] RANK_SLOTS = {0, 1, 2, 3, 4, 9, 10, 11, 12, 13};
    private static final Item[] ICONS = {
        Items.COPPER_INGOT, Items.IRON_INGOT, Items.GOLD_INGOT,
        Items.DIAMOND, Items.EMERALD_BLOCK, Items.OBSIDIAN,
        Items.NETHERITE_INGOT, Items.AMETHYST_BLOCK, Items.NETHER_STAR,
        Items.DRAGON_EGG
    };
    private static final String[] NAMES = {
        "Copper", "Silver", "Gold", "Diamond", "Emerald Elite",
        "Obsidian", "Netherite", "Celestial", "Ascendant", "Slop Legend"
    };
    private final SimpleContainer rankItems;

    public RankMenu(int syncId, Inventory inventory, Player player) {
        this(syncId, inventory, new SimpleContainer(27), player);
    }

    private RankMenu(int syncId, Inventory inventory, SimpleContainer container, Player player) {
        super(MenuType.GENERIC_9x3, syncId, inventory, container, 3);
        this.rankItems = container;
        refresh(player instanceof ServerPlayer serverPlayer ? EmeraldPrestige.getRank(serverPlayer) : 0);
    }

    private void refresh(int currentRank) {
        for (int i = 0; i < RANK_SLOTS.length; i++) {
            ItemStack stack = new ItemStack(i < currentRank ? Items.LIME_STAINED_GLASS_PANE : ICONS[i]);
            String name = i < currentRank
                ? NAMES[i] + " — OWNED"
                : NAMES[i] + " — " + EmeraldPrestige.getRankCost(i + 1) + " emeralds";
            stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
            rankItems.setItem(RANK_SLOTS[i], stack);
        }
        for (int i = 18; i < 26; i++) {
            ItemStack filler = new ItemStack(Items.GRAY_STAINED_GLASS_PANE);
            filler.set(DataComponents.CUSTOM_NAME, Component.literal(" "));
            rankItems.setItem(i, filler);
        }
        ItemStack status = new ItemStack(Items.BOOK);
        status.set(DataComponents.CUSTOM_NAME,
            Component.literal("Current rank: " + EmeraldPrestige.getRankName(currentRank)));
        rankItems.setItem(26, status);
        rankItems.setChanged();
    }

    @Override
    public void clicked(int slotId, int button, ContainerInput input, Player player) {
        if (slotId >= 0 && slotId < 27) {
            int rankIndex = -1;
            for (int i = 0; i < RANK_SLOTS.length; i++) {
                if (RANK_SLOTS[i] == slotId) {
                    rankIndex = i;
                    break;
                }
            }
            if (rankIndex >= 0 && button == 0 && input == ContainerInput.PICKUP
                    && player instanceof ServerPlayer serverPlayer) {
                EmeraldPrestige.purchase(serverPlayer, rankIndex + 1);
                refresh(EmeraldPrestige.getRank(serverPlayer));
            }
            return;
        }
        super.clicked(slotId, button, input, player);
    }
}
