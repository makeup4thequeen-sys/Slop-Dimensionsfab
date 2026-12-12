package com.slopdims.storage;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The 54 visible slots are a live window over one of the Triple Chest's three pages. */
public final class TripleChestPageContainer extends SimpleContainer {
    private final TripleChestBlockEntity chest;
    private int page;

    public TripleChestPageContainer(TripleChestBlockEntity chest) {
        super(54);
        this.chest = chest;
    }

    public void setPage(int page) {
        this.page = Math.max(0, Math.min(2, page));
    }

    public int getPage() {
        return page;
    }

    private int index(int slot) {
        return page * 54 + slot;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot < 0 || slot >= 54 ? ItemStack.EMPTY : chest.getItem(index(slot));
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return slot < 0 || slot >= 54 ? ItemStack.EMPTY : chest.removeItem(index(slot), amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return slot < 0 || slot >= 54 ? ItemStack.EMPTY : chest.removeItemNoUpdate(index(slot));
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot >= 0 && slot < 54) {
            chest.setItem(index(slot), stack);
        }
    }

    @Override
    public void setChanged() {
        chest.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return chest.stillValid(player);
    }
}
