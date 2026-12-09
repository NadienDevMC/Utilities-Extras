package nadiendev.utilitiesextras.content.item;

import nadiendev.utilitiesextras.content.ContentConfig;
import nadiendev.utilitiesextras.registry.ContentComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.spearcore.init.SpearStats;
import net.minecraft.spearcore.item.ConfiguredSpearItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Base de las lanzas de Re:Avaritia (ver META-INF/LICENSE-re-avaritia.txt) sobre Spear Core, que pone
 * la estocada, la carga, las animaciones y Lunge. Aquí solo van los efectos propios: agachado + clic
 * derecho cambia de modo. Su velocidad de ataque es la del material, como en el original.
 */
public abstract class AvaritiaSpearItem extends ConfiguredSpearItem {

    protected final SpearStats.Stats stats;
    private final ResourceLocation repair;

    protected AvaritiaSpearItem(SpearStats.Stats stats, Properties properties) {
        super(stats, properties);
        this.stats = stats;
        this.repair = ResourceLocation.fromNamespaceAndPath("avaritia", stats.materialName());
    }

    protected static boolean enabled() {
        return ContentConfig.flag(ContentConfig.AVARITIA_SPEARS);
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        for (ItemAttributeModifiers.Entry entry : super.getDefaultAttributeModifiers(stack).modifiers()) {
            AttributeModifier modifier = entry.modifier();
            if (entry.attribute().equals(Attributes.ATTACK_SPEED)) {
                modifier = new AttributeModifier(BASE_ATTACK_SPEED_ID, stats.attackDamageBonus(),
                        AttributeModifier.Operation.ADD_VALUE);
            }
            builder.add(entry.attribute(), modifier, entry.slot());
        }
        return builder.build();
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack material) {
        return material.is(BuiltInRegistries.ITEM.get(repair));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return false;
    }

    /** Nombres de los modos; el primero es el normal. */
    protected abstract List<String> modes();

    protected int mode(ItemStack stack) {
        return Math.floorMod(stack.getOrDefault(ContentComponents.SPEAR_MODE.get(), 0), modes().size());
    }

    private Component modeLine(ItemStack stack) {
        return Component.translatable("item.utilitiesextras.spear_mode",
                Component.translatable("item.utilitiesextras.spear_mode." + modes().get(mode(stack))));
    }

    /** Se llama al cambiar de modo, solo en el servidor. */
    protected void onModeChanged(ItemStack stack, Level level) {
    }

    /** Qué hace el clic derecho sin agacharse; por defecto, cargar. */
    protected InteractionResultHolder<ItemStack> useMode(Level level, Player player, InteractionHand hand) {
        return super.use(level, player, hand);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!enabled()) {
            return super.use(level, player, hand);
        }
        if (!player.isShiftKeyDown()) {
            return useMode(level, player, hand);
        }
        if (!level.isClientSide) {
            stack.set(ContentComponents.SPEAR_MODE.get(), (mode(stack) + 1) % modes().size());
            onModeChanged(stack, level);
            player.displayClientMessage(modeLine(stack), true);
        }
        player.swing(hand);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Spear Core lo llama tras cada estocada o golpe de carga que hace daño. */
    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (enabled() && attacker instanceof Player player && attacker.level() instanceof ServerLevel level) {
            onSpearHit(level, stack, target, player);
        }
        return true;
    }

    /** Efecto propio de cada lanza al golpear. Solo servidor. */
    protected abstract void onSpearHit(ServerLevel level, ItemStack stack, LivingEntity target, Player player);

    protected static void message(Player player, String key, Object... args) {
        player.displayClientMessage(Component.translatable("item.utilitiesextras." + key, args), true);
    }

    protected static float attackDamage(LivingEntity attacker) {
        return (float) attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    /** Línea de un encantamiento que la lanza trae de serie. */
    protected static void builtIn(TooltipContext context, List<Component> tooltip,
                                  ResourceKey<Enchantment> key, int level) {
        if (context.registries() != null) {
            context.registries().lookupOrThrow(Registries.ENCHANTMENT).get(key)
                    .ifPresent(holder -> tooltip.add(Enchantment.getFullname(holder, level)));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
        tooltip.add(modeLine(stack).copy().withStyle(ChatFormatting.GOLD));
    }
}
