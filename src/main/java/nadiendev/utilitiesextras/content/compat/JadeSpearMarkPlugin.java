package nadiendev.utilitiesextras.content.compat;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.item.SpearMarks;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/** Muestra en Jade cuánto le queda a la marca de las lanzas de Avaritia. */
@WailaPlugin
public class JadeSpearMarkPlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(Provider.INSTANCE, LivingEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(Provider.INSTANCE, LivingEntity.class);
    }

    private enum Provider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
        INSTANCE;

        private static final String KEY = "utilitiesextras:spear_mark";

        @Override
        public void appendServerData(CompoundTag data, EntityAccessor accessor) {
            if (accessor.getEntity() instanceof LivingEntity target) {
                long ticks = SpearMarks.remainingTicks(target);
                if (ticks > 0) {
                    data.putLong(KEY, ticks);
                }
            }
        }

        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            if (accessor.getServerData().contains(KEY)) {
                tooltip.add(Component.translatable("item.utilitiesextras.spear_marked.jade",
                        (accessor.getServerData().getLong(KEY) + 19L) / 20L).withStyle(ChatFormatting.RED));
            }
        }

        @Override
        public ResourceLocation getUid() {
            return UtilitiesExtras.id("spear_mark");
        }
    }
}
