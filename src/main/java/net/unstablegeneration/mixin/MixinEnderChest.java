package net.unstablegeneration.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EnderChestInventory;
import net.unstablegeneration.UnstableConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class MixinEnderChest {

    @Inject(method = "getEnderChestInventory", at = @At("HEAD"), cancellable = true)
    private void unstableGen$overrideEnderChest(CallbackInfoReturnable<EnderChestInventory> cir) {
        if (UnstableConfig.getInstance().enderchestWipe) {
            PlayerEntity player = (PlayerEntity) (Object) this;
            if (Math.abs(player.getX()) >= 12550821 || Math.abs(player.getZ()) >= 12550821) {
                // Empty inventory, so the real items stay hidden
                cir.setReturnValue(new EnderChestInventory());
            }
        }
    }
}
