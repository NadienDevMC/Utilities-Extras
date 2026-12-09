package nadiendev.utilitiesextras.mixin.world;

import java.util.Optional;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import nadiendev.utilitiesextras.world.WorldServerConfig;
import nadiendev.utilitiesextras.world.portal.PortalLinks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.portal.PortalForcer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NetherPortalBlock.class)
public abstract class NetherPortalBlockMixin {

    @Inject(method = "updateShape", at = @At("HEAD"), cancellable = true)
    private void utilitiesextras$persist(BlockState state, Direction facing, BlockState facingState, LevelAccessor level,
            BlockPos pos, BlockPos facingPos, CallbackInfoReturnable<BlockState> cir) {
        if (WorldServerConfig.enabled(WorldServerConfig.PERSISTENT_NETHER_PORTALS)) {
            cir.setReturnValue(state);
        }
    }

    @WrapOperation(method = "getPortalDestination", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/MinecraftServer;getLevel(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/server/level/ServerLevel;"))
    private ServerLevel utilitiesextras$returnToOrigin(MinecraftServer server, ResourceKey<Level> target,
            Operation<ServerLevel> original, @Local(argsOnly = true) ServerLevel level,
            @Local(argsOnly = true) Entity entity, @Local(argsOnly = true) BlockPos from) {
        if (level.dimension() == Level.NETHER && entity instanceof ServerPlayer player
                && WorldServerConfig.enabled(WorldServerConfig.NETHER_PORTALS_EVERYWHERE)
                && WorldServerConfig.enabled(WorldServerConfig.NETHER_PORTAL_LINK_FIX)) {
            target = PortalLinks.netherOrigin(player, from).orElse(target);
        }
        return original.call(server, target);
    }

    @WrapOperation(method = "getExitPortal", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/portal/PortalForcer;findClosestPortalPosition(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/level/border/WorldBorder;)Ljava/util/Optional;"))
    private Optional<BlockPos> utilitiesextras$linkedPortal(PortalForcer forcer, BlockPos exitPos, boolean isNether,
            WorldBorder border, Operation<Optional<BlockPos>> original, @Local(argsOnly = true) ServerLevel level,
            @Local(argsOnly = true) Entity entity, @Local(argsOnly = true, ordinal = 0) BlockPos from) {
        if (entity instanceof ServerPlayer player && WorldServerConfig.enabled(WorldServerConfig.NETHER_PORTAL_LINK_FIX)) {
            Optional<BlockPos> linked = PortalLinks.findNether(player, level, from).filter(border::isWithinBounds);
            if (linked.isPresent()) {
                return linked;
            }
        }
        return original.call(forcer, exitPos, isNether, border);
    }

    @Inject(method = "getExitPortal", at = @At("RETURN"))
    private void utilitiesextras$remember(ServerLevel level, Entity entity, BlockPos pos, BlockPos exitPos, boolean isNether,
            WorldBorder border, CallbackInfoReturnable<DimensionTransition> cir) {
        DimensionTransition transition = cir.getReturnValue();
        if (transition != null && entity instanceof ServerPlayer player
                && WorldServerConfig.enabled(WorldServerConfig.NETHER_PORTAL_LINK_FIX)) {
            PortalLinks.rememberNether(player, level, BlockPos.containing(transition.pos()), pos);
        }
    }
}
