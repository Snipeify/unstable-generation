package net.unstablegeneration.mixin;

import net.minecraft.server.network.ServerPlayerEntity;
import net.unstablegeneration.MistConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerEntity.class)
public class MixinServerPlayerEntity {

    @Shadow
    private int viewDistance;

    @Inject(method = "getViewDistance", at = @At("HEAD"), cancellable = true)
    private void unstableGen$overrideViewDistanceInMist(CallbackInfoReturnable<Integer> cir) {
        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
        double z = player.getZ();
        // Inside The Mist
        if (z >= -200000 && z <= -100000) {
            cir.setReturnValue(MistConfig.mistChunks);
        }
    }
}
