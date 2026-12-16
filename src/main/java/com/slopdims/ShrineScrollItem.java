package com.slopdims;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The sealed Mythic relic hidden in Jujutsu Tech's underground archive.
 * Its name uses the project's deep-crimson Mythic rarity styling.
 */
public final class ShrineScrollItem extends Item {
    public ShrineScrollItem(final Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(final ItemStack stack) {
        return super.getName(stack).copy()
            .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
    }
}
