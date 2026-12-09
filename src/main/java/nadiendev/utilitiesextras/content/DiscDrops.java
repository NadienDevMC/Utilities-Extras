package nadiendev.utilitiesextras.content;

import nadiendev.utilitiesextras.registry.ContentDisc;
import nadiendev.utilitiesextras.registry.ContentItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import javax.annotation.Nullable;
import java.util.List;

/** Qué mob suelta cada disco; la usan los drops y la categoría de JEI. */
public final class DiscDrops {

    public record Drop(ItemLike disc, EntityType<?> mob, @Nullable VillagerProfession profession, boolean vanilla) {

        public boolean enabled() {
            return ContentConfig.flag(vanilla ? ContentConfig.VANILLA_DISC_DROPS : ContentConfig.MUSIC_DISC_DROPS);
        }

        boolean matches(LivingEntity entity) {
            return entity.getType() == mob && (profession == null
                    || entity instanceof Villager villager && villager.getVillagerData().getProfession() == profession);
        }
    }

    public static final List<Drop> ALL = List.of(
            own(ContentDisc.MANTECA, EntityType.BAT),
            own(ContentDisc.LA_MUJER_DEL_PELOTERO, EntityType.SLIME),
            own(ContentDisc.PUCHO_LOCO, EntityType.BLAZE),
            own(ContentDisc.SOS_UN_BOTON, EntityType.PILLAGER),
            own(ContentDisc.LA_MARCA_DE_LA_GORRA, EntityType.IRON_GOLEM),
            own(ContentDisc.QUIEREN_BAJARME, EntityType.PHANTOM),
            new Drop(ContentItems.discs().get(ContentDisc.YO_USO_VISERA.ordinal()), EntityType.VILLAGER,
                    VillagerProfession.FARMER, false),
            // Discos vanilla que ningún mob soltaba (el resto sale de creepers).
            vanilla(Items.MUSIC_DISC_PIGSTEP, EntityType.PIGLIN_BRUTE),
            vanilla(Items.MUSIC_DISC_OTHERSIDE, EntityType.ENDERMAN),
            vanilla(Items.MUSIC_DISC_RELIC, EntityType.HUSK),
            vanilla(Items.MUSIC_DISC_5, EntityType.WARDEN),
            vanilla(Items.MUSIC_DISC_PRECIPICE, EntityType.BREEZE),
            vanilla(Items.MUSIC_DISC_CREATOR, EntityType.BOGGED),
            vanilla(Items.MUSIC_DISC_CREATOR_MUSIC_BOX, EntityType.WITCH));

    private DiscDrops() {
    }

    private static Drop own(ContentDisc disc, EntityType<?> mob) {
        return new Drop(ContentItems.discs().get(disc.ordinal()), mob, null, false);
    }

    private static Drop vanilla(ItemLike disc, EntityType<?> mob) {
        return new Drop(disc, mob, null, true);
    }
}
