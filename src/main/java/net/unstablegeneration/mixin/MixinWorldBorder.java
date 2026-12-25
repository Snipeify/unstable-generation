package net.unstablegeneration.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.world.border.WorldBorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldBorder.class)
public class MixinWorldBorder {

    @Inject(method = "getDistanceInsideBorder(DD)D", at = @At("HEAD"), cancellable = true)
    private void disableBorderDistance(double x, double z, CallbackInfoReturnable<Double> cir) {
        // Large, but not Double.MAX_VALUE, which becomes infinity as a float and crashes OpenGL
        cir.setReturnValue(2.9999999E7);
    }

    @Inject(method = "getDistanceInsideBorder(Lnet/minecraft/entity/Entity;)D", at = @At("HEAD"), cancellable = true)
    private void disableBorderDistanceEntity(Entity entity, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(2.9999999E7);
    }

    @Inject(method = "contains(DD)Z", at = @At("HEAD"), cancellable = true)
    private void disableBorderContains(double x, double z, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }
}
