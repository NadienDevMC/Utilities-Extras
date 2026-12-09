package nadiendev.utilitiesextras.content.item;

import nadiendev.utilitiesextras.registry.ContentComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.spearcore.init.SpearStats;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Marca, anula el escudo y hace daño de vacío según la armadura del objetivo.
 * Modos: normal, fragmentación (área) y "siete entradas, siete salidas" (14 estocadas a distancia
 * y un minuto de recarga).
 */
public class CrystalSpearItem extends AvaritiaSpearItem {

    private static final int SHATTER = 1;
    private static final int SEVENFOLD = 2;
    private static final List<String> MODES = List.of("normal", "shatter", "sevenfold");
    private static final int MAX_THRUSTS = 14;
    private static final int RECHARGE_TICKS = 60 * 20;

    public CrystalSpearItem(SpearStats.Stats stats, Properties properties) {
        super(stats, properties);
    }

    @Override
    protected List<String> modes() {
        return MODES;
    }

    @Override
    protected void onModeChanged(ItemStack stack, Level level) {
        recharge(stack, level.getGameTime());
    }

    @Override
    protected InteractionResultHolder<ItemStack> useMode(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (mode(stack) != SEVENFOLD) {
            return super.useMode(level, player, hand);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            sevenfold(serverPlayer, hand, stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void sevenfold(ServerPlayer player, InteractionHand hand, ItemStack stack) {
        long now = player.level().getGameTime();
        recharge(stack, now);
        long endsAt = stack.getOrDefault(ContentComponents.SPEAR_RECHARGE.get(), 0L);
        if (endsAt > now) {
            message(player, "crystal_spear.cooldown", (endsAt - now + 19L) / 20L);
            return;
        }
        int thrusts = stack.getOrDefault(ContentComponents.SPEAR_THRUSTS.get(), MAX_THRUSTS);
        LivingEntity target = SpearThrust.randomTarget(player);
        if (target == null) {
            message(player, "crystal_spear.no_target");
        } else if (!SpearThrust.moveTo(player, target)) {
            message(player, "crystal_spear.target_unavailable");
        } else if (SpearThrust.stab(player, hand, target)) {
            stack.set(ContentComponents.SPEAR_THRUSTS.get(), thrusts - 1);
            if (thrusts <= 1) {
                stack.set(ContentComponents.SPEAR_RECHARGE.get(), now + RECHARGE_TICKS);
                message(player, "crystal_spear.exhausted", RECHARGE_TICKS / 20);
            }
        }
    }

    private static void recharge(ItemStack stack, long now) {
        Long endsAt = stack.get(ContentComponents.SPEAR_RECHARGE.get());
        if (endsAt != null && endsAt <= now) {
            stack.remove(ContentComponents.SPEAR_RECHARGE.get());
            stack.remove(ContentComponents.SPEAR_THRUSTS.get());
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide) {
            recharge(stack, level.getGameTime());
        }
    }

    @Override
    protected void onSpearHit(ServerLevel level, ItemStack stack, LivingEntity target, Player player) {
        if (!target.isAlive()) {
            return;
        }
        boolean newlyMarked = !SpearMarks.isMarkedBy(target, player);
        SpearMarks.apply(target, player);
        if (newlyMarked) {
            message(player, "spear_marked", target.getDisplayName());
        }
        if (target instanceof ServerPlayer other && other.isUsingItem()) {
            other.getCooldowns().addCooldown(other.getUseItem().getItem(), 1200);
            other.stopUsingItem();
            level.broadcastEntityEvent(other, (byte) 30);
        }
        float attack = attackDamage(player);
        DamageSource voidDamage = level.damageSources().fellOutOfWorld();
        target.invulnerableTime = 0;
        target.hurt(voidDamage, armorBonus(attack, target) * SpearThrust.multiplier(target));
        level.sendParticles(ParticleTypes.ENCHANTED_HIT, target.getX(), target.getY(0.5D), target.getZ(),
                8, 0.5D, 0.5D, 0.5D, 0.1D);
        if (mode(stack) == SHATTER) {
            for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class,
                    target.getBoundingBox().inflate(3.0D),
                    entity -> entity != target && entity != player && entity.isAlive())) {
                other.invulnerableTime = 0;
                other.hurt(voidDamage, armorBonus(attack * 0.5F, other));
            }
        }
    }

    private static float armorBonus(float base, LivingEntity target) {
        return base * (1.0F + target.getArmorValue() * 0.025F
                + (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS) * 0.04F);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (mode(stack) == SEVENFOLD) {
            tooltip.add(Component.translatable("item.utilitiesextras.crystal_spear.thrusts",
                            stack.getOrDefault(ContentComponents.SPEAR_THRUSTS.get(), MAX_THRUSTS))
                    .withStyle(ChatFormatting.AQUA));
        }
    }
}
