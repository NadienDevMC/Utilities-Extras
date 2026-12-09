package nadiendev.utilitiesextras.content.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.UUID;

public record SpearMark(UUID owner, long expiresAt) {

    public static final Codec<SpearMark> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("owner").forGetter(SpearMark::owner),
            Codec.LONG.fieldOf("expires_at").forGetter(SpearMark::expiresAt)
    ).apply(instance, SpearMark::new));
}
