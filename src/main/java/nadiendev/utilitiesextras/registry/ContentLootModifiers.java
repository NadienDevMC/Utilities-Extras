package nadiendev.utilitiesextras.registry;

import com.mojang.serialization.MapCodec;
import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.NautilusArmorLootModifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ContentLootModifiers {

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, UtilitiesExtras.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<NautilusArmorLootModifier>>
            NAUTILUS_ARMOR = SERIALIZERS.register("nautilus_armor", () -> NautilusArmorLootModifier.CODEC);

    private ContentLootModifiers() {
    }
}
