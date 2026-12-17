package com.slopdims;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Mythic relic that temporarily awakens Sukuna's overwhelming combat power. */
public final class ShrineScrollItem extends Item {
    private static final int POWER_DURATION = 20 * 60 * 10;

    public ShrineScrollItem(final Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(final ItemStack stack) {
        return super.getName(stack).copy()
            .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
    }

    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        final ItemStack stack = player.getItemInHand(hand);

        player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, POWER_DURATION, 4));
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, POWER_DURATION, 2));
        player.addEffect(new MobEffectInstance(MobEffects.SPEED, POWER_DURATION, 1));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, POWER_DURATION, 1));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, POWER_DURATION, 0));
        player.sendSystemMessage(Component.literal(
            "The Shrine Scroll awakens your cursed power. Strength V, Resistance III, Speed II, Regeneration II and Fire Resistance granted for 10 minutes."
        ).withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));

        if (player instanceof ServerPlayer) {
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
