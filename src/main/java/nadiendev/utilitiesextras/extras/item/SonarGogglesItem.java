package nadiendev.utilitiesextras.extras.item;

import nadiendev.utilitiesextras.extras.ExtrasFeature;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SonarGogglesItem extends ExtrasItem implements Equipable {

    public SonarGogglesItem(Properties properties) {
        super(ExtrasFeature.SONAR_GOGGLES, properties);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return swapWithEquipmentSlot(this, level, player, hand);
    }
}
