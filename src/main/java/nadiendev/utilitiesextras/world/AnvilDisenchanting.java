package nadiendev.utilitiesextras.world;

import java.util.ArrayList;
import java.util.List;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

public final class AnvilDisenchanting {

    public static final TagKey<Block> BASE_BLOCKS =
            TagKey.create(Registries.BLOCK, UtilitiesExtras.id("anvil_disenchanting"));

    private AnvilDisenchanting() {
    }

    public static void onAnvilLanded(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)
                || !WorldServerConfig.enabled(WorldServerConfig.ANVIL_DISENCHANTING)
                || !level.getBlockState(pos.below()).is(BASE_BLOCKS)) {
            return;
        }
        ItemEntity target = null;
        List<ItemEntity> books = new ArrayList<>();
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos), Entity::isAlive)) {
            ItemStack stack = entity.getItem();
            if (stack.is(Items.BOOK)) {
                books.add(entity);
            } else if (!stack.is(Items.ENCHANTED_BOOK) && stack.getMaxStackSize() == 1
                    && !stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty()) {
                if (target != null) {
                    return;
                }
                target = entity;
            }
        }
        if (target == null || books.isEmpty()) {
            return;
        }

        ItemStack item = target.getItem().copy();
        ItemEnchantments enchantments = item.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        ItemEnchantments.Mutable remaining = new ItemEnchantments.Mutable(enchantments);
        List<Holder<Enchantment>> moved = new ArrayList<>();
        int bookIndex = 0;
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            while (bookIndex < books.size() && books.get(bookIndex).getItem().isEmpty()) {
                bookIndex++;
            }
            if (bookIndex >= books.size()) {
                break;
            }
            ItemEntity book = books.get(bookIndex);
            ItemStack stack = book.getItem().copy();
            stack.shrink(1);
            book.setItem(stack);
            if (stack.isEmpty()) {
                book.discard();
            }
            ItemStack result = EnchantedBookItem.createForEnchantment(
                    new EnchantmentInstance(entry.getKey(), entry.getIntValue()));
            ItemEntity drop = new ItemEntity(level, target.getX(), target.getY(), target.getZ(), result, 0, 0, 0);
            drop.setDefaultPickUpDelay();
            level.addFreshEntity(drop);
            moved.add(entry.getKey());
        }
        if (moved.isEmpty()) {
            return;
        }
        remaining.removeIf(moved::contains);
        EnchantmentHelper.setEnchantments(item, remaining.toImmutable());
        target.setItem(item);

        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 1.0F, 0.8F);
        serverLevel.sendParticles(ParticleTypes.ENCHANT,
                pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 60, 0.4, 0.3, 0.4, 0.5);
    }
}
