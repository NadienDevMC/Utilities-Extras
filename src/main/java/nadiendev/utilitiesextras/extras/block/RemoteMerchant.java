package nadiendev.utilitiesextras.extras.block;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.jetbrains.annotations.Nullable;

/** El aldeano visto desde el puesto: el menú no depende de la distancia hasta él. */
public record RemoteMerchant(Villager villager) implements Merchant {

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        villager.setTradingPlayer(player);
    }

    @Override
    public @Nullable Player getTradingPlayer() {
        return villager.getTradingPlayer();
    }

    @Override
    public MerchantOffers getOffers() {
        return villager.getOffers();
    }

    @Override
    public void overrideOffers(MerchantOffers offers) {
        villager.overrideOffers(offers);
    }

    @Override
    public void notifyTrade(MerchantOffer offer) {
        villager.notifyTrade(offer);
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {
        villager.notifyTradeUpdated(stack);
    }

    @Override
    public int getVillagerXp() {
        return villager.getVillagerXp();
    }

    @Override
    public void overrideXp(int xp) {
        villager.overrideXp(xp);
    }

    @Override
    public boolean showProgressBar() {
        return villager.showProgressBar();
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return villager.getNotifyTradeSound();
    }

    @Override
    public boolean canRestock() {
        return villager.canRestock();
    }

    @Override
    public boolean isClientSide() {
        return villager.isClientSide();
    }
}
