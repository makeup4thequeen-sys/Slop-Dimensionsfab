package com.slopdims;

import java.math.BigInteger;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Admin-gated weapon whose configured damage is represented with arbitrary-
 * precision integers. The attack attribute is only a vanilla display/weapon
 * baseline; the authoritative damage comparison happens here on the server.
 */
public final class BigDamageWeaponItem extends Item {
    public static final BigInteger MAX_SIGNED_LONG = BigInteger.valueOf(Long.MAX_VALUE);
    /** One trevigintillion (short scale): 10^72. */
    public static final BigInteger TREY_VIGINTILLION = BigInteger.TEN.pow(72);

    private final BigInteger damage;
    private final boolean celestial;

    public BigDamageWeaponItem(final Properties properties, final BigInteger damage, final boolean celestial) {
        super(properties);
        if (damage == null || damage.signum() <= 0) {
            throw new IllegalArgumentException("Big damage must be positive");
        }
        this.damage = damage;
        this.celestial = celestial;
    }

    public BigInteger getBigDamage() {
        return damage;
    }

    @Override
    public Component getName(final ItemStack stack) {
        final Component base = super.getName(stack);
        if (celestial) {
            return Component.literal("✦ ").withStyle(ChatFormatting.AQUA)
                .append(base.copy().withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD))
                .append(Component.literal(" ✦").withStyle(ChatFormatting.AQUA));
        }
        return base.copy().withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
    }

    /**
     * Server-authoritative melee hit. Minecraft 26.3 uses a void hit hook and
     * requires the ServerLevel when killing an entity. Only server operators
     * in Creative can activate these weapons.
     */
    @Override
    public void hurtEnemy(final ItemStack stack, final LivingEntity target, final LivingEntity attacker) {
        if (!(attacker instanceof ServerPlayer player)
                || !(attacker.level() instanceof ServerLevel level)) {
            return;
        }
        if (!player.getAbilities().instabuild
                || !level.getServer().getPlayerList().isOp(new NameAndId(player.getGameProfile()))) {
            return;
        }

        final BigInteger currentHealth = BigInteger.valueOf((long) Math.ceil(target.getHealth()));
        if (damage.compareTo(currentHealth) >= 0) {
            target.kill(level);
        }
    }
}
