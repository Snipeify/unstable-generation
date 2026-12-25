package net.unstablegeneration.rule;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.surfacebuilder.MaterialRules;
import net.minecraft.world.gen.surfacebuilder.MaterialRules.MaterialCondition;

import java.lang.reflect.Field;

public record XRangeMaterialCondition(int minX, int maxX) implements MaterialCondition {
    public static final CodecHolder<XRangeMaterialCondition> CODEC = CodecHolder.of(RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.INT.fieldOf("min_x").forGetter(XRangeMaterialCondition::minX),
                    Codec.INT.fieldOf("max_x").forGetter(XRangeMaterialCondition::maxX)
            ).apply(instance, XRangeMaterialCondition::new)
    ));

    private static final Field BLOCK_X_FIELD;
    static {
        Field f = null;
        try {
            for (Field field : MaterialRules.MaterialRuleContext.class.getDeclaredFields()) {
                if (field.getType() == int.class && (field.getName().equals("blockX") || field.getName().equals("field_35234"))) {
                    f = field;
                    f.setAccessible(true);
                    break;
                }
            }
        } catch (Throwable ignored) {}
        BLOCK_X_FIELD = f;
    }

    private static int extractBlockX(MaterialRules.MaterialRuleContext context) {
        if ((Object) context instanceof ContextXAccessor accessor) {
            return accessor.unstableGen$getBlockX();
        }
        if (BLOCK_X_FIELD != null) {
            try {
                return BLOCK_X_FIELD.getInt(context);
            } catch (Throwable ignored) {}
        }
        return 0;
    }

    @Override
    public CodecHolder<? extends MaterialCondition> codec() {
        return CODEC;
    }

    @Override
    public MaterialRules.BooleanSupplier apply(MaterialRules.MaterialRuleContext context) {
        return () -> {
            int x = extractBlockX(context);
            return x >= minX && x <= maxX;
        };
    }
}
