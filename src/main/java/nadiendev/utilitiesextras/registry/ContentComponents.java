package nadiendev.utilitiesextras.registry;

import com.mojang.serialization.Codec;
import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.item.SpearTargetRef;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ContentComponents {

    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, UtilitiesExtras.MOD_ID);

    /** Ticks acumulados en la Temporal Bottle. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STORED_TIME =
            COMPONENTS.registerComponentType("stored_time",
                    builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

/** Ticks acumulados en total por la Temporal Bottle. */
public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TOTAL_TIME =
        COMPONENTS.registerComponentType("total_time",
                builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Modo elegido en las lanzas de Avaritia. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SPEAR_MODE =
            COMPONENTS.registerComponentType("spear_mode_index",
                    builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Estocadas a distancia que le quedan a la lanza crystal. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SPEAR_THRUSTS =
            COMPONENTS.registerComponentType("spear_thrusts",
                    builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Tick de mundo en que termina la recarga de la lanza crystal. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> SPEAR_RECHARGE =
            COMPONENTS.registerComponentType("spear_recharge",
                    builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    /** Objetivo marcado por la lanza infinity. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SpearTargetRef>> SPEAR_TARGET =
            COMPONENTS.registerComponentType("spear_target",
                    builder -> builder.persistent(SpearTargetRef.CODEC)
                            .networkSynchronized(ByteBufCodecs.fromCodec(SpearTargetRef.CODEC)));

    private ContentComponents() {
    }
}
