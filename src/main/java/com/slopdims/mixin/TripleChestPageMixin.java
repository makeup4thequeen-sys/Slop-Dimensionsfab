package com.slopdims.mixin;

import com.slopdims.storage.TripleChestPageContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerMenu.class)
public abstract class TripleChestPageMixin {
    @Inject(method = "clickMenuButton", at = @At("HEAD"), cancellable = true)
    private void slopdims$changeTripleChestPage(Player player, int buttonId,
                                                CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ChestMenu chestMenu
                && chestMenu.getContainer() instanceof TripleChestPageContainer pages
                && buttonId >= 0 && buttonId <= 2) {
            pages.setPage(buttonId);
            ((AbstractContainerMenu) (Object) this).broadcastChanges();
            cir.setReturnValue(true);
        }
    }
}
