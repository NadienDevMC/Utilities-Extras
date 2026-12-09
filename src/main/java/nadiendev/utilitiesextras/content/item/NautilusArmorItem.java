package nadiendev.utilitiesextras.content.item;

import nadiendev.utilitiesextras.UtilitiesExtras;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** Armadura de nautilus: va en el hueco BODY de la montura. */
public class NautilusArmorItem extends Item {

    private final ResourceLocation texture;

    public NautilusArmorItem(String material, int armor, double toughness, double knockbackResistance,
                             Properties properties) {
        super(properties.stacksTo(1).attributes(attributes(armor, toughness, knockbackResistance)));
        this.texture = UtilitiesExtras.id("textures/entity/equipment/nautilus_body/" + material + ".png");
    }

    public ResourceLocation texture() {
        return texture;
    }

    private static ItemAttributeModifiers attributes(int armor, double toughness, double knockbackResistance) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        add(builder, Attributes.ARMOR, armor);
        add(builder, Attributes.ARMOR_TOUGHNESS, toughness);
        add(builder, Attributes.KNOCKBACK_RESISTANCE, knockbackResistance);
        return builder.build();
    }

    private static void add(ItemAttributeModifiers.Builder builder, Holder<Attribute> attribute, double value) {
        if (value > 0.0D) {
            builder.add(attribute, new AttributeModifier(UtilitiesExtras.id("nautilus_armor"), value,
                    AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.BODY);
        }
    }
}
