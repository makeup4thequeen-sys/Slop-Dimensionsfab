package com.slopdims.storage;

import com.slopdims.SlopDims;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class TripleChestBlockEntity extends BaseContainerBlockEntity {
    public static final int STORAGE_SIZE = 162;
    private NonNullList<ItemStack> items =
        NonNullList.withSize(STORAGE_SIZE, ItemStack.EMPTY);

    public TripleChestBlockEntity(BlockPos pos, BlockState state) {
        super(SlopDims.TRIPLE_CHEST_ENTITY, pos, state);
    }

    @Override
    public int getContainerSize() {
        return STORAGE_SIZE;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.slopdims.triple_chest");
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> newItems) {
        items = newItems;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, items);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
    }

    @Override
    protected AbstractContainerMenu createMenu(int syncId, Inventory inventory) {
        return new ChestMenu(MenuType.GENERIC_9x6, syncId, inventory,
            new TripleChestPageContainer(this), 6);
    }

    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory inventory, Player player) {
        return createMenu(syncId, inventory);
    }
}
