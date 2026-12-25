package net.unstablegeneration.mixin;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.dimension.NetherPortal;
import net.unstablegeneration.UnstableConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(NetherPortal.class)
public class MixinNetherPortal {

    @Inject(method = "getNewPortal", at = @At("HEAD"), cancellable = true)
    private static void unstableGen$preventChunklandsPortals(WorldAccess world, BlockPos pos, Direction.Axis axis, CallbackInfoReturnable<Optional<NetherPortal>> cir) {
        if (!UnstableConfig.getInstance().netherportalFarlands) {
            if (pos.getZ() >= 12650000 && pos.getZ() < 12700000) {
                cir.setReturnValue(Optional.empty());
            }
        }
    }
}
