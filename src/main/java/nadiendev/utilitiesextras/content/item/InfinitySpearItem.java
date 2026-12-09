package nadiendev.utilitiesextras.content.item;

import nadiendev.utilitiesextras.content.ContentConfig;
import nadiendev.utilitiesextras.registry.ContentComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.spearcore.init.SpearStats;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Botín X, mata de un golpe y marca. Modos: normal, embestida (Lunge X sin gastar comida) y estocada
 * a distancia (salta al objetivo marcado, aunque su chunk esté descargado, o a uno cercano).
 */
public class InfinitySpearItem extends AvaritiaSpearItem {

    private static final ResourceKey<Enchantment> LUNGE_KEY = ResourceKey.create(Registries.ENCHANTMENT,
            ResourceLocation.fromNamespaceAndPath("spearcore", "lunge"));
    private static final int LUNGE = 1;
    private static final int LONG_RANGE = 2;
    private static final List<String> MODES = List.of("normal", "lunge", "long_range");
    private static final int LOOTING_LEVEL = 10;
    private static final int LUNGE_LEVEL = 10;
    private static final List<PendingThrust> PENDING = new ArrayList<>();

    public InfinitySpearItem(SpearStats.Stats stats, Properties properties) {
        super(stats, properties.component(DataComponents.UNBREAKABLE, new Unbreakable(false)));
    }

    @Override
    protected List<String> modes() {
        return MODES;
    }

    @Override
    public int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
        int level = super.getEnchantmentLevel(stack, enchantment);
        if (enchantment.is(Enchantments.LOOTING)) {
            return Math.max(level, LOOTING_LEVEL);
        }
        return enchantment.is(LUNGE_KEY) && mode(stack) == LUNGE ? Math.max(level, LUNGE_LEVEL) : level;
    }

    @Override
    public ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
        ItemEnchantments.Mutable all = new ItemEnchantments.Mutable(super.getAllEnchantments(stack, lookup));
        lookup.get(Enchantments.LOOTING).ifPresent(looting -> all.upgrade(looting, LOOTING_LEVEL));
        if (mode(stack) == LUNGE) {
            lookup.get(LUNGE_KEY).ifPresent(lunge -> all.upgrade(lunge, LUNGE_LEVEL));
        }
        return all.toImmutable();
    }

    @Override
    protected InteractionResultHolder<ItemStack> useMode(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (mode(stack) != LONG_RANGE) {
            return super.useMode(level, player, hand);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            longRange(serverPlayer, hand, stack);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void longRange(ServerPlayer player, InteractionHand hand, ItemStack stack) {
        ServerLevel level = player.serverLevel();
        SpearTargetRef marked = stack.get(ContentComponents.SPEAR_TARGET.get());
        if (marked != null && !marked.ownedBy(player.getUUID(), level.getGameTime())) {
            stack.remove(ContentComponents.SPEAR_TARGET.get());
            marked = null;
        }
        if (marked != null) {
            if (!marked.dimension().equals(level.dimension().location())) {
                message(player, "infinity_spear.target_unavailable");
                return;
            }
            Entity entity = level.getEntity(marked.target());
            if (entity == null) {
                // Su chunk está descargado: se carga y se ataca cuando aparezca la entidad.
                ChunkPos chunk = new ChunkPos(marked.chunkX(), marked.chunkZ());
                BlockPos pos = chunk.getMiddleBlockPosition(0);
                level.getChunkSource().addRegionTicket(TicketType.PORTAL, chunk, 3, pos);
                player.getCooldowns().addCooldown(this, 10);
                PENDING.add(new PendingThrust(player, hand, stack, marked, level.getServer().getTickCount() + 60));
                return;
            }
            if (entity instanceof LivingEntity living && SpearThrust.isEligible(player, living)
                    && SpearMarks.isMarkedBy(living, player)) {
                attack(player, hand, living);
                return;
            }
            stack.remove(ContentComponents.SPEAR_TARGET.get());
        }
        LivingEntity target = SpearThrust.randomTarget(player);
        if (target == null) {
            message(player, "infinity_spear.no_target");
        } else {
            attack(player, hand, target);
        }
    }

    private static void attack(ServerPlayer player, InteractionHand hand, LivingEntity target) {
        if (target.level() != player.level() || !SpearThrust.moveTo(player, target)) {
            message(player, "infinity_spear.target_unavailable");
            return;
        }
        SpearThrust.stab(player, hand, target);
    }

    public static void serverTick(ServerTickEvent.Post event) {
        if (!PENDING.isEmpty()) {
            MinecraftServer server = event.getServer();
            PENDING.removeIf(pending -> pending.run(server));
        }
    }

    private record PendingThrust(ServerPlayer player, InteractionHand hand, ItemStack stack,
                                 SpearTargetRef target, int deadline) {

        /** Devuelve true cuando ya no hay que seguir esperando. */
        boolean run(MinecraftServer server) {
            if (player.isRemoved() || player.getItemInHand(hand) != stack
                    || !target.equals(stack.get(ContentComponents.SPEAR_TARGET.get()))
                    || !target.dimension().equals(player.level().dimension().location())) {
                return true;
            }
            Entity entity = player.serverLevel().getEntity(target.target());
            if (entity instanceof LivingEntity living && SpearThrust.isEligible(player, living)
                    && SpearMarks.isMarkedBy(living, player)) {
                attack(player, hand, living);
                return true;
            }
            if (entity == null && server.getTickCount() < deadline) {
                return false;
            }
            stack.remove(ContentComponents.SPEAR_TARGET.get());
            message(player, "infinity_spear.target_unavailable");
            return true;
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity owner, int slot, boolean selected) {
        SpearTargetRef marked = stack.get(ContentComponents.SPEAR_TARGET.get());
        if (marked == null || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!(owner instanceof Player player) || !marked.ownedBy(player.getUUID(), level.getGameTime())) {
            stack.remove(ContentComponents.SPEAR_TARGET.get());
            return;
        }
        if (!marked.dimension().equals(level.dimension().location())
                || !(serverLevel.getEntity(marked.target()) instanceof LivingEntity target)) {
            return;
        }
        SpearMark mark = SpearMarks.active(target);
        if (!SpearThrust.isEligible(player, target) || mark == null || !mark.owner().equals(player.getUUID())) {
            stack.remove(ContentComponents.SPEAR_TARGET.get());
            return;
        }
        SpearTargetRef fresh = SpearTargetRef.of(target, player.getUUID(), mark.expiresAt());
        if (!fresh.equals(marked)) {
            stack.set(ContentComponents.SPEAR_TARGET.get(), fresh);
        }
    }

    @Override
    protected void onSpearHit(ServerLevel level, ItemStack stack, LivingEntity target, Player player) {
        if (target.isAlive()) {
            boolean newlyMarked = !SpearMarks.isMarkedBy(target, player);
            SpearMark mark = SpearMarks.apply(target, player);
            stack.set(ContentComponents.SPEAR_TARGET.get(),
                    SpearTargetRef.of(target, player.getUUID(), mark.expiresAt()));
            if (newlyMarked) {
                message(player, "spear_marked", target.getDisplayName());
            }
        }
        if (target instanceof Player other && wearsInfinityArmor(other)) {
            level.explode(player, other.getX(), other.getY(), other.getZ(), 25.0F, Level.ExplosionInteraction.MOB);
            return;
        }
        DamageSource source = SpearDamage.infinity(player);
        boolean endless = ContentConfig.flag(ContentConfig.INFINITY_SPEAR_KILLS);
        float damage = endless ? Float.MAX_VALUE : stats.attackDamageBonus() * SpearThrust.multiplier(target);
        target.invulnerableTime = 0;
        if (target instanceof WitherBoss wither) {
            wither.setInvulnerableTicks(0);
        }
        if (target instanceof EnderDragon dragon) {
            dragon.hurt(dragon.head, source, damage);
        } else {
            target.hurt(source, damage);
            if (endless && !target.isRemoved() && !target.isDeadOrDying()
                    && !(target instanceof Player survivor && survivor.isCreative())) {
                target.setHealth(0.0F);
                target.die(source);
            }
        }
    }

    private static boolean wearsInfinityArmor(Player player) {
        return Stream.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)
                .allMatch(slot -> {
                    ResourceLocation id = BuiltInRegistries.ITEM.getKey(player.getItemBySlot(slot).getItem());
                    return id.getNamespace().equals("avaritia") && id.getPath().startsWith("infinity_");
                });
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (!entity.isInvulnerable()) {
            entity.setInvulnerable(true);
            entity.setUnlimitedLifetime();
        }
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        builtIn(context, tooltip, Enchantments.LOOTING, LOOTING_LEVEL);
        if (mode(stack) == LUNGE) {
            builtIn(context, tooltip, LUNGE_KEY, LUNGE_LEVEL);
        }
        super.appendHoverText(stack, context, tooltip, flag);
        if (mode(stack) == LONG_RANGE) {
            tooltip.add(Component.translatable("item.utilitiesextras.infinity_spear.long_range")
                    .withStyle(ChatFormatting.AQUA));
        }
    }
}
