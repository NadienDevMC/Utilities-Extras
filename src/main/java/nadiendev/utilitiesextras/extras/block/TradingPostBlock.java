package nadiendev.utilitiesextras.extras.block;

import nadiendev.utilitiesextras.extras.ExtrasConfig;
import nadiendev.utilitiesextras.extras.ExtrasFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Comercia con los aldeanos cercanos desde un solo sitio; agachado se pasa al siguiente. */
public class TradingPostBlock extends Block {

    private static final Map<Player, Integer> SELECTED = new WeakHashMap<>();

    public TradingPostBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!ExtrasFeature.TRADING_POST.enabled()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        List<Villager> villagers = level.getEntitiesOfClass(Villager.class,
                        new AABB(pos).inflate(ExtrasConfig.TRADING_POST_RADIUS.get()),
                        villager -> villager.isAlive() && !villager.isBaby() && !villager.isSleeping()
                                && !villager.getOffers().isEmpty()).stream()
                .sorted(Comparator.comparing(Villager::getUUID))
                .toList();
        if (villagers.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.utilitiesextras.no_villagers"), true);
            return InteractionResult.CONSUME;
        }
        int index = SELECTED.getOrDefault(player, 0) + (player.isSecondaryUseActive() ? 1 : 0);
        index %= villagers.size();
        SELECTED.put(player, index);
        Villager villager = villagers.get(index);
        if (player.isSecondaryUseActive()) {
            player.displayClientMessage(Component.translatable("message.utilitiesextras.villager_selected",
                    index + 1, villagers.size(), villager.getDisplayName()), true);
        } else if (villager.getTradingPlayer() == null) {
            RemoteMerchant merchant = new RemoteMerchant(villager);
            villager.setTradingPlayer(player);
            merchant.openTradingScreen(player, villager.getDisplayName(), villager.getVillagerData().getLevel());
        } else {
            player.displayClientMessage(Component.translatable("message.utilitiesextras.villager_busy"), true);
        }
        return InteractionResult.CONSUME;
    }
}
