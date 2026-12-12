package com.slopdims;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Shared AI base for Slop Dimensions' original, separately registered creatures. */
public final class SlopCreature extends Monster {
    private final int creatureStyle;
    private final ServerBossEvent bossBar = new ServerBossEvent(java.util.UUID.randomUUID(), Component.literal("Spine Floater"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);

    public SlopCreature(EntityType<? extends SlopCreature> type, Level level, int creatureStyle) {
        super(type, level);
        this.creatureStyle = creatureStyle;
        this.xpReward = creatureStyle == 11 ? 0 : creatureStyle == 10 ? 80 : creatureStyle >= 5 ? 12 : 8;
        if (creatureStyle == 10) setNoGravity(true);
        if (creatureStyle == 11) {
            setPersistenceRequired();
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (creatureStyle != 11) return super.mobInteract(player, hand);
        if (level().isClientSide()) return InteractionResult.SUCCESS;
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.getServer().getCommands().performPrefixedCommand(
                serverLevel.getServer().createCommandSourceStack(),
                "execute as " + player.getStringUUID() + " run advancement grant @s only slopdims:jumble/bazinga");
        }
        final int price = 8;
        if (player.getInventory().countItem(Items.EMERALD) < price) {
            player.sendSystemMessage(Component.literal("Sheldon: Eight emeralds. I do not negotiate with inferior currency."));
            return InteractionResult.SUCCESS;
        }
        int remaining = price;
        for (int slot = 0; slot < player.getInventory().getContainerSize() && remaining > 0; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.is(Items.EMERALD)) continue;
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            remaining -= taken;
        }
        ItemStack train = new ItemStack(SlopDims.MODEL_TRAIN);
        player.getInventory().placeItemBackInInventory(train, Prediction.SERVER_ONLY);
        level().playSound(null, blockPosition(), SlopDims.BAZINGA_SOUND, SoundSource.NEUTRAL, 1.0F, 1.0F);
        player.sendSystemMessage(Component.literal("Sheldon: A precision-engineered model train. Bazinga!"));
        return InteractionResult.SUCCESS;
    }

    public int getCreatureStyle() {
        return creatureStyle;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        if (creatureStyle == 11) {
            goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.35));
            goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
            goalSelector.addGoal(7, new RandomLookAroundGoal(this));
            return;
        }
        goalSelector.addGoal(2, new MeleeAttackGoal(this, creatureStyle == 10 ? 1.28 : 1.12 + (creatureStyle % 3) * 0.08, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static AttributeSupplier.Builder attributes(double health, double speed, double damage, double armor) {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, health)
            .add(Attributes.MOVEMENT_SPEED, speed)
            .add(Attributes.ATTACK_DAMAGE, damage)
            .add(Attributes.ARMOR, armor)
            .add(Attributes.FOLLOW_RANGE, 28.0);
    }
}
