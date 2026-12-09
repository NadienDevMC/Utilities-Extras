package nadiendev.utilitiesextras.content.client;

import nadiendev.utilitiesextras.content.ContentConfig;
import nadiendev.utilitiesextras.content.item.InfinitySpearItem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

/** Con la muerte instantánea, la línea de daño de la lanza infinity dice "Infinito" en arcoíris. */
final class InfinitySpearTooltip {

    private static final ChatFormatting[] RAINBOW = {ChatFormatting.RED, ChatFormatting.GOLD,
            ChatFormatting.YELLOW, ChatFormatting.GREEN, ChatFormatting.AQUA, ChatFormatting.BLUE,
            ChatFormatting.LIGHT_PURPLE};

    private InfinitySpearTooltip() {
    }

    static void onTooltip(ItemTooltipEvent event) {
        if (!(event.getItemStack().getItem() instanceof InfinitySpearItem)
                || !ContentConfig.flag(ContentConfig.INFINITY_SPEAR_KILLS)) {
            return;
        }
        String attribute = I18n.get(Attributes.ATTACK_DAMAGE.value().getDescriptionId());
        List<Component> lines = event.getToolTip();
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).getString().contains(attribute)) {
                lines.set(i, Component.literal(" ").append(rainbow(I18n.get("item.utilitiesextras.infinity")))
                        .append(" " + attribute));
                return;
            }
        }
    }

    private static MutableComponent rainbow(String text) {
        MutableComponent result = Component.empty();
        int shift = (int) (System.currentTimeMillis() / 100L % RAINBOW.length);
        for (int i = 0; i < text.length(); i++) {
            result.append(Component.literal(String.valueOf(text.charAt(i)))
                    .withStyle(RAINBOW[(i + shift) % RAINBOW.length]));
        }
        return result;
    }
}
