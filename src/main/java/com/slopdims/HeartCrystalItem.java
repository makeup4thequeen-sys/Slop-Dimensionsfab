package com.slopdims;

import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A consumable crystal that permanently adds one heart to maximum health. */
public final class HeartCrystalItem extends Item {
    public HeartCrystalItem(final Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            final AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth != null) {
                final Identifier modifierId = Identifier.fromNamespaceAndPath(
                    SlopDims.MOD_ID, "heart_crystal_" + UUID.randomUUID());
                maxHealth.addPermanentModifier(new AttributeModifier(modifierId, 2.0, Operation.ADD_VALUE));
                player.setHealth(player.getHealth() + 2.0F);
                player.sendSystemMessage(Component.literal("Heart Crystal used! Maximum health increased by 1 heart."));
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
