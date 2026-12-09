package nadiendev.utilitiesextras.registry;

import nadiendev.utilitiesextras.UtilitiesExtras;
import nadiendev.utilitiesextras.content.item.SpearMark;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.UUID;

public final class ContentAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, UtilitiesExtras.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SpearMark>> SPEAR_MARK =
            ATTACHMENTS.register("spear_mark", () -> AttachmentType
                    .builder(() -> new SpearMark(new UUID(0L, 0L), 0L))
                    .serialize(SpearMark.CODEC)
                    .build());

    private ContentAttachments() {
    }
}
