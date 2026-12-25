package net.unstablegeneration.mixin;

import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class MixinCamera {

    @Inject(method = "getSubmersionType", at = @At("HEAD"), cancellable = true)
    private void unstableGen$overrideSubmersion(CallbackInfoReturnable<CameraSubmersionType> cir) {
        Camera camera = (Camera) (Object) this;
        Entity entity = camera.getFocusedEntity();
        if (entity != null) {
            double z = entity.getZ();
            // Inside The Mist
            if (z >= -200000 && z <= -100000) {
                cir.setReturnValue(CameraSubmersionType.NONE);
            }
        }
    }
}
