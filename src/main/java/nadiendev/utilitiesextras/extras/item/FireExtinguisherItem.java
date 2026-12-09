package nadiendev.utilitiesextras.extras.item;

import nadiendev.utilitiesextras.extras.ExtrasConfig;
import nadiendev.utilitiesextras.extras.ExtrasFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;

/** Apaga el fuego y a las criaturas alrededor del punto al que miras. */
public class FireExtinguisherItem extends ExtrasItem {

    public FireExtinguisherItem(Properties properties) {
        super(ExtrasFeature.FIRE_EXTINGUISHER, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!feature.enabled() || !player.mayBuild()) {
            return InteractionResultHolder.pass(stack);
        }
        if (level instanceof ServerLevel server) {
            int radius = ExtrasConfig.EXTINGUISHER_RADIUS.get();
            BlockPos center = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE).getBlockPos();
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius),
                    center.offset(radius, radius, radius))) {
                if (level.getBlockState(pos).getBlock() instanceof BaseFireBlock && level.mayInteract(player, pos)) {
                    level.removeBlock(pos, false);
                }
            }
            AABB area = new AABB(center).inflate(radius);
            for (Entity entity : level.getEntitiesOfClass(LivingEntity.class, area.minmax(player.getBoundingBox()))) {
                entity.clearFire();
            }
            server.sendParticles(ParticleTypes.CLOUD, center.getX() + 0.5D, center.getY() + 0.5D,
                    center.getZ() + 0.5D, 80, radius * 0.5D, radius * 0.3D, radius * 0.5D, 0.02D);
            level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.0F, 1.0F);
            player.getCooldowns().addCooldown(this, 20);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
