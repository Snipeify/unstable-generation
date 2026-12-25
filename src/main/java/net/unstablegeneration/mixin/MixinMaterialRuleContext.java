package net.unstablegeneration.mixin;

import net.unstablegeneration.rule.ContextXAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = "net.minecraft.world.gen.surfacebuilder.MaterialRules$MaterialRuleContext")
public abstract class MixinMaterialRuleContext implements ContextXAccessor {
    @Shadow int blockX;

    @Override
    public int unstableGen$getBlockX() {
        return this.blockX;
    }
}
