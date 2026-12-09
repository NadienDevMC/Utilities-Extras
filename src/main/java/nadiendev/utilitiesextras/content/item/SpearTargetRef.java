package nadiendev.utilitiesextras.content.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

import java.util.UUID;

/** Objetivo marcado que recuerda la lanza infinity, con su último chunk conocido. */
public record SpearTargetRef(UUID target, UUID owner, ResourceLocation dimension,
                             int chunkX, int chunkZ, long expiresAt) {

    public static final Codec<SpearTargetRef> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("target").forGetter(SpearTargetRef::target),
            UUIDUtil.CODEC.fieldOf("owner").forGetter(SpearTargetRef::owner),
            ResourceLocation.CODEC.fieldOf("dimension").forGetter(SpearTargetRef::dimension),
            Codec.INT.fieldOf("chunk_x").forGetter(SpearTargetRef::chunkX),
            Codec.INT.fieldOf("chunk_z").forGetter(SpearTargetRef::chunkZ),
            Codec.LONG.fieldOf("expires_at").forGetter(SpearTargetRef::expiresAt)
    ).apply(instance, SpearTargetRef::new));

    static SpearTargetRef of(LivingEntity target, UUID owner, long expiresAt) {
        return new SpearTargetRef(target.getUUID(), owner, target.level().dimension().location(),
                target.chunkPosition().x, target.chunkPosition().z, expiresAt);
    }

    boolean ownedBy(UUID player, long gameTime) {
        return owner.equals(player) && expiresAt > gameTime;
    }
}
