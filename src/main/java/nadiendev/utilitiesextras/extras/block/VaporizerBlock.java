package nadiendev.utilitiesextras.extras.block;

import com.mojang.serialization.MapCodec;
import nadiendev.utilitiesextras.extras.ExtrasFeature;
import nadiendev.utilitiesextras.registry.ExtrasBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class VaporizerBlock extends BaseEntityBlock {

    public static final MapCodec<VaporizerBlock> CODEC = simpleCodec(VaporizerBlock::new);

    public VaporizerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<VaporizerBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VaporizerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                          BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ExtrasBlocks.VAPORIZER_ENTITY.get(), VaporizerBlockEntity::serverTick);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        PotionContents potion = stack.get(DataComponents.POTION_CONTENTS);
        if (!ExtrasFeature.POTION_VAPORIZER.enabled() || potion == null || !(stack.is(Items.POTION)
                || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION))) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof VaporizerBlockEntity vaporizer) {
            if (!vaporizer.load(potion)) {
                player.displayClientMessage(Component.translatable("message.utilitiesextras.vaporizer_rejected"), true);
                return ItemInteractionResult.CONSUME;
            }
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
            level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof VaporizerBlockEntity vaporizer) {
            player.displayClientMessage(Component.translatable("message.utilitiesextras.vaporizer_charge",
                    vaporizer.charge() / 20), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
