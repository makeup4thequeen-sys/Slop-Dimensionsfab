package com.slopdims;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Edible Popeyes biscuit that leaves the eater with the Dry Mouth effect. */
public final class PopeyesBiscuitItem extends Item {
    public PopeyesBiscuitItem(final Item.Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(final ItemStack stack, final Level level, final LivingEntity entity) {
        final ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide()) {
            entity.addEffect(new MobEffectInstance(SlopDims.DRY_MOUTH, 20 * 45, 0));
        }
        return result;
    }
}
