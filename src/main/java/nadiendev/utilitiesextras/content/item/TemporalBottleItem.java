package nadiendev.utilitiesextras.content.item;

import nadiendev.utilitiesextras.content.ContentConfig;
import nadiendev.utilitiesextras.content.TimeBottleRules;
import nadiendev.utilitiesextras.content.entity.TemporalAcceleratorEntity;
import nadiendev.utilitiesextras.registry.ContentComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Acumula tiempo mientras se lleva encima y lo gasta acelerando un bloque.
 * Lógica adaptada de Time In A Bottle (MIT), ver META-INF/LICENSE-time-in-a-bottle.txt.
 */
public class TemporalBottleItem extends Item {

    private static final int SECOND = 20;
    /** Tono del arpa por nivel (x2, x4, x8...): do, re, mi, fa, sol, la, si, do, re, mi, fa. */
    private static final float[] PITCHES = {
            0.707107F, 0.793701F, 0.890899F, 0.943874F, 1.059463F, 1.189207F,
            1.334840F, 1.414214F, 1.587401F, 1.781797F, 1.887749F};

    public TemporalBottleItem(Properties properties) {
        super(properties);
    }

    private static int stored(ItemStack stack) {
        return stack.getOrDefault(ContentComponents.STORED_TIME.get(), 0);
    }

    private static int total(ItemStack stack) {
        return stack.getOrDefault(ContentComponents.TOTAL_TIME.get(), 0);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !ContentConfig.flag(ContentConfig.TEMPORAL_BOTTLE)) {
            return;
        }
        if (level.getGameTime() % SECOND == 0) {
            int max = ContentConfig.TEMPORAL_BOTTLE_MAX_STORED_TIME.get();
            if (stored(stack) < max) {
                stack.set(ContentComponents.STORED_TIME.get(), Math.min(max, stored(stack) + SECOND));
            }
            if (total(stack) < max) {
                stack.set(ContentComponents.TOTAL_TIME.get(), Math.min(max, total(stack) + SECOND));
            }
        }
        // Cada 10 s: si el jugador lleva otra botella con más tiempo, esta se vacía.
        if (level.getGameTime() % (SECOND * 10) == 0 && entity instanceof Player player) {
            Inventory inventory = player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack other = inventory.getItem(i);
                if (other != stack && other.is(this) && stored(stack) < stored(other)) {
                    stack.set(ContentComponents.STORED_TIME.get(), 0);
                }
            }
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (player == null || !ContentConfig.flag(ContentConfig.TEMPORAL_BOTTLE)
                || !TimeBottleRules.allows(state)
                || !(state.isRandomlyTicking() || state.hasBlockEntity())) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (!level.mayInteract(player, pos)) {
            return InteractionResult.FAIL;
        }
        List<TemporalAcceleratorEntity> current = level.getEntitiesOfClass(TemporalAcceleratorEntity.class,
                new AABB(pos), entity -> entity.blockPosition().equals(pos));
        TemporalAcceleratorEntity accelerator = current.isEmpty() ? null : current.getFirst();
        int duration = ContentConfig.TEMPORAL_BOTTLE_USE_SECONDS.get() * SECOND;
        int rate = 1;
        if (accelerator != null) {
            if (accelerator.rate() >= 1 << (ContentConfig.TEMPORAL_BOTTLE_MAX_RATE_POWER.get() - 1)) {
                return InteractionResult.CONSUME;
            }
            rate = accelerator.rate() * 2;
        }
        int cost = rate <= 1 ? duration : rate / 2 * duration;
        ItemStack stack = context.getItemInHand();
        if (!player.isCreative()) {
            if (stored(stack) < cost) {
                return InteractionResult.CONSUME;
            }
            stack.set(ContentComponents.STORED_TIME.get(), stored(stack) - cost);
        }
        if (accelerator == null) {
            serverLevel.addFreshEntity(new TemporalAcceleratorEntity(serverLevel, pos, duration));
        } else {
            // Subir de nivel devuelve la mitad del tiempo ya consumido.
            accelerator.addTime((duration - accelerator.remaining()) / 2);
            accelerator.setRate(rate);
        }
        int note = Math.min(Integer.numberOfTrailingZeros(rate), PITCHES.length - 1);
        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.BLOCKS, 0.5F, PITCHES[note]);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(time("item.utilitiesextras.temporal_bottle.stored", stored(stack))
                .withStyle(ChatFormatting.GREEN));
        tooltip.add(time("item.utilitiesextras.temporal_bottle.total", total(stack))
                .withStyle(ChatFormatting.GRAY));
    }

    private static MutableComponent time(String key, int ticks) {
        int seconds = ticks / SECOND;
        return Component.translatable(key, String.format("%02d", seconds / 3600),
                String.format("%02d", seconds / 60 % 60), String.format("%02d", seconds % 60));
    }
}
