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
    private static final Item[] ICONS = {
        Items.COPPER_INGOT, Items.IRON_INGOT, Items.GOLD_INGOT,
        Items.DIAMOND, Items.EMERALD_BLOCK
    };
    private static final String[] NAMES = {
        "Copper", "Silver", "Gold", "Diamond", "Emerald Elite"
    };
    private static final int[] COSTS = {100, 200, 350, 600, 1000};
    private final SimpleContainer rankItems;

    public RankMenu(int syncId, Inventory inventory, Player player) {
        this(syncId, inventory, new SimpleContainer(9), player);
    }

    private RankMenu(int syncId, Inventory inventory, SimpleContainer container, Player player) {
        super(MenuType.GENERIC_9x1, syncId, inventory, container, 1);
        this.rankItems = container;
        refresh(player instanceof ServerPlayer serverPlayer ? EmeraldPrestige.getRank(serverPlayer) : 0);
    }

    private void refresh(int currentRank) {
        for (int i = 0; i < 5; i++) {
            ItemStack stack = new ItemStack(i < currentRank ? Items.STAINED_GLASS_PANE.lime() : ICONS[i]);
            String name = i < currentRank
                ? NAMES[i] + " — OWNED"
                : NAMES[i] + " — " + COSTS[i] + " emeralds";
            stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
            rankItems.setItem(i, stack);
        }
        for (int i = 5; i < 8; i++) {
            ItemStack filler = new ItemStack(Items.STAINED_GLASS_PANE.gray());
            filler.set(DataComponents.CUSTOM_NAME, Component.literal(" "));
            rankItems.setItem(i, filler);
        }
        ItemStack status = new ItemStack(Items.BOOK);
        status.set(DataComponents.CUSTOM_NAME,
            Component.literal("Current rank: " + EmeraldPrestige.getRankName(currentRank)));
        rankItems.setItem(8, status);
        rankItems.setChanged();
    }

    @Override
    public void clicked(int slotId, int button, ContainerInput input, Player player) {
        if (slotId >= 0 && slotId < 9) {
            if (slotId < 5 && button == 0 && input == ContainerInput.PICKUP
                    && player instanceof ServerPlayer serverPlayer) {
                EmeraldPrestige.purchase(serverPlayer, slotId + 1);
                refresh(EmeraldPrestige.getRank(serverPlayer));
            }
            return;
        }
        super.clicked(slotId, button, input, player);
    }
}
