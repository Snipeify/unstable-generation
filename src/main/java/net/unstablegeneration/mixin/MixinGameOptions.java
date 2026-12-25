package net.unstablegeneration.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.unstablegeneration.MistConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameOptions.class)
public class MixinGameOptions {

    @Inject(method = "getClampedViewDistance", at = @At("HEAD"), cancellable = true)
    private void unstableGen$clampFogHorizonForMist(CallbackInfoReturnable<Integer> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            double z = client.player.getZ();
            // Inside The Mist
            if (z >= -200000 && z <= -100000) {
                // Cap the view distance so the fog sits close
                cir.setReturnValue(MistConfig.mistChunks);
            }
        }
    }
}
