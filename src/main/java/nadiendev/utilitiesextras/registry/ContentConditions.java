package nadiendev.utilitiesextras.registry;

import com.mojang.serialization.MapCodec;
import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.ContentFeatureCondition;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ContentConditions {

    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, UtilitiesExtras.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<ContentFeatureCondition>> FEATURE =
            CONDITIONS.register("content_feature", () -> ContentFeatureCondition.CODEC);

    private ContentConditions() {
    }
}
