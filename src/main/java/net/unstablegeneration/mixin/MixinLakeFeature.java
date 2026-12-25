package net.unstablegeneration.mixin;

import net.minecraft.world.gen.feature.LakeFeature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import net.unstablegeneration.GreatSeaTerrain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LakeFeature.class)
public class MixinLakeFeature {

    // Lava lakes would cut into the Great Sea shoreline
    @Inject(method = "generate", at = @At("HEAD"), cancellable = true)
    private void unstableGen$noGreatSeaLakes(FeatureContext<LakeFeature.Config> context, CallbackInfoReturnable<Boolean> cir) {
        if (GreatSeaTerrain.column(context.getOrigin().getX(), context.getOrigin().getZ()) != null) {
            cir.setReturnValue(false);
        }
    }
}
