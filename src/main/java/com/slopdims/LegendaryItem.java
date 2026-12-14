package com.slopdims;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Item whose displayed name uses the mod's custom Legendary rarity color.
 * Minecraft's built-in rarity enum has no Legendary tier, so the red styling
 * is applied to the item's hover/display name directly.
 */
public class LegendaryItem extends Item {
    public LegendaryItem(final Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(final ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.RED);
    }
}
