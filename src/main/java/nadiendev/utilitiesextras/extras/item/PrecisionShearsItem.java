package nadiendev.utilitiesextras.extras.item;

import nadiendev.utilitiesextras.extras.ExtrasConfig;
import nadiendev.utilitiesextras.extras.ExtrasFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;

/** Clic derecho: recoge el bloque entero (como con toque de seda) directo al inventario. */
public class PrecisionShearsItem extends ExtrasItem {

    public PrecisionShearsItem(Properties properties) {
        super(ExtrasFeature.PRECISION_SHEARS, properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack shears, UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        float hardness = state.getDestroySpeed(level, pos);
        if (player == null || !feature.enabled() || !player.mayBuild() || player.getCooldowns().isOnCooldown(this)
                || state.hasBlockEntity() || hardness < 0.0F
                || hardness > ExtrasConfig.PRECISION_SHEARS_HARDNESS.get()) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        if (!level.mayInteract(player, pos) || CommonHooks.fireBlockBreak(server,
                serverPlayer.gameMode.getGameModeForPlayer(), serverPlayer, pos, state).isCanceled()) {
            return InteractionResult.FAIL;
        }
        ItemStack tool = new ItemStack(Items.NETHERITE_PICKAXE);
        tool.enchant(server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SILK_TOUCH), 1);
        for (ItemStack drop : Block.getDrops(state, server, pos, null, player, tool)) {
            if (!player.getInventory().add(drop)) {
                Block.popResource(server, pos, drop);
            }
        }
        level.destroyBlock(pos, false, player);
        player.getCooldowns().addCooldown(this, ExtrasConfig.PRECISION_SHEARS_COOLDOWN.get());
        return InteractionResult.SUCCESS;
    }
}
