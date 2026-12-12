package com.slopdims.mixin;

import com.slopdims.progression.EmeraldPrestige;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerExperienceMixin {
    @ModifyVariable(method = "giveExperiencePoints", at = @At("HEAD"), argsOnly = true)
    private int slopdims$applyEmeraldPrestigeXpBonus(int amount) {
        return EmeraldPrestige.boostExperience((ServerPlayer) (Object) this, amount);
    }
}
