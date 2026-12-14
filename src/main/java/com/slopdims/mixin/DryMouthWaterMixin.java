package com.slopdims.mixin;

import com.slopdims.SlopDims;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Removes Dry Mouth only when an actual water potion finishes being consumed. */
@Mixin(Item.class)
public abstract class DryMouthWaterMixin {
    @Inject(method = "finishUsingItem", at = @At("HEAD"))
    private void slopdims$drinkWaterToCancelDryMouth(final ItemStack stack, final Level level,
            final LivingEntity entity, final CallbackInfoReturnable<ItemStack> cir) {
        if (level.isClientSide() || (Object) this != Items.POTION
                || !entity.hasEffect(SlopDims.DRY_MOUTH)) {
            return;
        }

        final PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents != null && contents.potion().filter(potion -> potion.is(Potions.WATER)).isPresent()) {
            entity.removeEffect(SlopDims.DRY_MOUTH);
        }
    }
}
