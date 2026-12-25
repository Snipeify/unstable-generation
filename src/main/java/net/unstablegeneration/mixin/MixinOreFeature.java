package net.unstablegeneration.mixin;

import net.minecraft.block.Blocks;
import net.minecraft.world.gen.feature.OreFeature;
import net.minecraft.world.gen.feature.OreFeatureConfig;
import net.minecraft.world.gen.feature.util.FeatureContext;
import net.unstablegeneration.UnstableConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(OreFeature.class)
public class MixinOreFeature {

    @Inject(method = "generate", at = @At("HEAD"), cancellable = true)
    private void unstableGen$cancelAncientDebris(FeatureContext<OreFeatureConfig> context, CallbackInfoReturnable<Boolean> cir) {
        if (!UnstableConfig.getInstance().ancientDebris) {
            for (OreFeatureConfig.Target target : context.getConfig().targets) {
                if (target.state.isOf(Blocks.ANCIENT_DEBRIS)) {
                    cir.setReturnValue(false);
                    return;
                }
            }
        }
    }
}
