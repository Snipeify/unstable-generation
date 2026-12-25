package net.unstablegeneration.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FireworkRocketItem;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import net.unstablegeneration.UnstableConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FireworkRocketItem.class)
public class MixinFireworkRocketItem {

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void unstableGen$cancelFireworkUse(World world, PlayerEntity user, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if (!UnstableConfig.getInstance().fireworkFarlands) {
            if (Math.abs(user.getX()) >= 12550821 || Math.abs(user.getZ()) >= 12550821) {
                cir.setReturnValue(ActionResult.PASS);
            }
        }
    }

    @Inject(method = "useOnBlock", at = @At("HEAD"), cancellable = true)
    private void unstableGen$cancelFireworkUseOnBlock(ItemUsageContext context, CallbackInfoReturnable<ActionResult> cir) {
        if (!UnstableConfig.getInstance().fireworkFarlands) {
            PlayerEntity user = context.getPlayer();
            if (user != null) {
                if (Math.abs(user.getX()) >= 12550821 || Math.abs(user.getZ()) >= 12550821) {
                    cir.setReturnValue(ActionResult.PASS);
                }
            }
        }
    }
}
