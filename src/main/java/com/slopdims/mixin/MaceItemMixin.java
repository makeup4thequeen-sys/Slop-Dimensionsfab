package com.slopdims.mixin;

import com.slopdims.MaceBoost;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MaceItem.class)
public abstract class MaceItemMixin {
    @Inject(method = "use", at = @At("HEAD"))
    private void slopdims$launchOnRightClick(Level level, Player player,
            InteractionHand hand, CallbackInfo ci) {
        if (!level.isClientSide() && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            MaceBoost.launch(serverPlayer);
        }
    }
}
