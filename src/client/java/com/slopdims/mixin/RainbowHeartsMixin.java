package com.slopdims.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tints filled health hearts according to the player's maximum-health row count. */
@Mixin(Hud.class)
public abstract class RainbowHeartsMixin {
    private static int slopdims$heartColor = 0xFFFF3030;
    private static boolean slopdims$tintThisHeart;

    @Inject(method = "extractHearts", at = @At("HEAD"))
    private void slopdims$chooseRainbowTier(GuiGraphicsExtractor graphics,
            net.minecraft.world.entity.player.Player player,
            int xLeft, int yLineBase, int healthRowHeight, int heartOffsetIndex,
            float maxHealth, int currentHealth, int oldHealth, int absorption,
            boolean blink, CallbackInfo ci) {
        int rows = Math.max(1, (int) Math.ceil(maxHealth / 20.0F));
        slopdims$heartColor = switch (Math.min(rows, 7)) {
            case 1 -> 0xFFFF3030;
            case 2 -> 0xFFFF9500;
            case 3 -> 0xFFFFFF20;
            case 4 -> 0xFF35D04A;
            case 5 -> 0xFF258CFF;
            case 6 -> 0xFF4B0082;
            default -> 0xFFB040E8;
        };
    }

    @Inject(method = "extractHeart", at = @At("HEAD"))
    private void slopdims$checkHeartType(GuiGraphicsExtractor graphics, @Coerce Object type,
            int x, int y, boolean hardcore, boolean blinking, boolean half, CallbackInfo ci) {
        String name = String.valueOf(type);
        slopdims$tintThisHeart = !name.equals("CONTAINER") && !name.equals("ABSORBING");
    }

    @Redirect(method = "extractHeart",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void slopdims$tintFilledHearts(GuiGraphicsExtractor graphics, @Coerce Object pipeline,
            Identifier sprite, int x, int y, int width, int height) {
        try {
            if (slopdims$tintThisHeart) {
                for (java.lang.reflect.Method method : graphics.getClass().getMethods()) {
                    Class<?>[] parameters = method.getParameterTypes();
                    if (method.getName().equals("blitSprite") && parameters.length == 7
                            && parameters[1] == Identifier.class
                            && parameters[2] == int.class && parameters[3] == int.class
                            && parameters[4] == int.class && parameters[5] == int.class
                            && parameters[6] == int.class) {
                        method.invoke(graphics, pipeline, sprite, x, y, width, height, slopdims$heartColor);
                        return;
                    }
                }
            }
            for (java.lang.reflect.Method method : graphics.getClass().getMethods()) {
                Class<?>[] parameters = method.getParameterTypes();
                if (method.getName().equals("blitSprite") && parameters.length == 6
                        && parameters[1] == Identifier.class
                        && parameters[2] == int.class && parameters[3] == int.class
                        && parameters[4] == int.class && parameters[5] == int.class) {
                    method.invoke(graphics, pipeline, sprite, x, y, width, height);
                    return;
                }
            }
            throw new IllegalStateException("No compatible GuiGraphicsExtractor.blitSprite overload found");
        } catch (ReflectiveOperationException exception) {
            throw new RuntimeException("Unable to render tinted heart", exception);
        }
    }
}
