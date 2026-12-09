package nadiendev.utilitiesextras.content.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.spearcore.init.SpearSounds;
import net.minecraft.spearcore.init.SpearStats;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Aspecto ígneo X; daño extra según cuántos arden cerca y prende al objetivo y alrededores.
 * Modo estallido: si el objetivo ya ardía, explota.
 */
public class BlazeSpearItem extends AvaritiaSpearItem {

    private static final int FIRE_ASPECT = 10;
    private static final List<String> MODES = List.of("normal", "blast");

    public BlazeSpearItem(SpearStats.Stats stats, Properties properties) {
        super(stats, properties);
    }

    @Override
    protected List<String> modes() {
        return MODES;
    }

    @Override
    public int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
        int level = super.getEnchantmentLevel(stack, enchantment);
        return enchantment.is(Enchantments.FIRE_ASPECT) ? Math.max(level, FIRE_ASPECT) : level;
    }

    @Override
    public ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
        ItemEnchantments.Mutable all = new ItemEnchantments.Mutable(super.getAllEnchantments(stack, lookup));
        lookup.get(Enchantments.FIRE_ASPECT).ifPresent(fire -> all.upgrade(fire, FIRE_ASPECT));
        return all.toImmutable();
    }

    @Override
    protected void onSpearHit(ServerLevel level, ItemStack stack, LivingEntity target, Player player) {
        if (!target.isAlive()) {
            return;
        }
        int burning = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(8.0D),
                entity -> entity.isAlive() && entity.getRemainingFireTicks() > 0).size();
        float damage = attackDamage(player) * (1.0F + 0.5F * burning);
        DamageSource source = SpearDamage.infinity(player);
        target.setInvulnerable(false);
        target.invulnerableTime = 0;
        target.hurt(source, damage);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SpearSounds.ITEM_SPEAR_HIT.get(),
                player.getSoundSource(), 1.0F, 1.2F);
        level.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY(0.5D), target.getZ(), 10,
                target.getBbWidth() / 2.0D, target.getBbHeight() / 2.0D, target.getBbWidth() / 2.0D, 0.05D);
        boolean wasBurning = target.getRemainingFireTicks() > 0;
        target.setRemainingFireTicks(300);
        level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(3.0D),
                        entity -> entity != target && entity != player && entity.isAlive())
                .forEach(entity -> entity.setRemainingFireTicks(200));
        if (mode(stack) == 1 && wasBurning) {
            float radius = Math.min(6.0F, 3.0F * (1.0F + 0.15F * burning));
            level.explode(player, source, new ExplosionDamageCalculator() {
                @Override
                public float getEntityDamageAmount(Explosion explosion, Entity entity) {
                    return damage;
                }
            }, target.getX(), target.getY(), target.getZ(), radius, false, Level.ExplosionInteraction.MOB);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        builtIn(context, tooltip, Enchantments.FIRE_ASPECT, FIRE_ASPECT);
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
