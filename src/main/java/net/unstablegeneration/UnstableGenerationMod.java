package net.unstablegeneration;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.unstablegeneration.rule.XRangeMaterialCondition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class UnstableGenerationMod implements ModInitializer {
    public static final String MOD_ID = "unstablegeneration";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ThreadLocal<Boolean> DISABLE_FARLANDS = ThreadLocal.withInitial(() -> false);

    public static RegistryEntry<Biome> UNDERWORLD_BIOME = null;
    public static RegistryEntry<Biome> UNDERWORLD_OAK_BIOME = null;
    public static RegistryEntry<Biome> VOID_BIOME = null;
    public static RegistryEntry<Biome> SNOWY_BIOME = null;
    public static RegistryEntry<Biome> CHERRY_BIOME = null;
    public static RegistryEntry<Biome> PLAINS_BIOME = null;
    public static RegistryEntry<Biome> DESERT_BIOME = null;
    public static RegistryEntry<Biome> WARPED_FOREST_BIOME = null;
    /** Chunklands biomes, one is picked per chunk. Filled at server start. */
    public static final List<RegistryEntry<Biome>> CHUNKLANDS_BIOMES = new ArrayList<>();
    public static MinecraftServer CACHED_SERVER = null;
    public static final Queue<Runnable> SERVER_TASKS = new ConcurrentLinkedQueue<>();

    public static class StasisLocation {
        public final RegistryKey<World> worldKey;
        public final double x, y, z;
        public final float yaw, pitch;

        public StasisLocation(RegistryKey<World> worldKey, double x, double y, double z, float yaw, float pitch) {
            this.worldKey = worldKey;
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.pitch = pitch;
        }
    }

    public static final Map<UUID, StasisLocation> TOTEM_STASIS_MAP = new ConcurrentHashMap<>();

    // Amplified is part of the overworld from X=62,000, and the Underworld is Y < -50 in the Nether.

    @Override
    public void onInitialize() {
        UnstableConfig.getInstance();
        Registry.register(Registries.DENSITY_FUNCTION_TYPE, Identifier.of(MOD_ID, "radius_check"),
                RadiusCheck.AXIS_VALUE_CODEC);
        Registry.register(Registries.DENSITY_FUNCTION_TYPE, Identifier.of(MOD_ID, "terraced"),
                TerracedDensityFunction.CODEC_HOLDER.codec());
        Registry.register(Registries.DENSITY_FUNCTION_TYPE, Identifier.of(MOD_ID, "amplified_switch"),
                AmplifiedSwitchFunction.CODEC_HOLDER.codec());
        Registry.register(Registries.DENSITY_FUNCTION_TYPE, Identifier.of(MOD_ID, "great_sea_switch"),
                GreatSeaSwitchFunction.CODEC_HOLDER.codec());
        Registry.register(Registries.DENSITY_FUNCTION_TYPE, Identifier.of(MOD_ID, "great_sea_surface_switch"),
                GreatSeaSurfaceFunction.CODEC_HOLDER.codec());
        Registry.register(Registries.DENSITY_FUNCTION_TYPE, Identifier.of(MOD_ID, "beyond_farlands_check"),
                BeyondFarlandsCheck.CODEC_HOLDER.codec());
        Registry.register(Registries.DENSITY_FUNCTION_TYPE, Identifier.of(MOD_ID, "smugglers_past_function"),
                SmugglersPastFunction.CODEC_HOLDER.codec());
        Registry.register(Registries.DENSITY_FUNCTION_TYPE, Identifier.of(MOD_ID, "furtherlands_function"),
                FurtherlandsFunction.CODEC_HOLDER.codec());
        Registry.register(Registries.DENSITY_FUNCTION_TYPE, Identifier.of(MOD_ID, "cherry_farlands_function"),
                CherryFarlandsFunction.CODEC_HOLDER.codec());
        Registry.register(Registries.DENSITY_FUNCTION_TYPE, Identifier.of(MOD_ID, "cherry_farlands_surface_function"),
                CherryFarlandsSurfaceFunction.CODEC_HOLDER.codec());
        Registry.register(Registries.DENSITY_FUNCTION_TYPE, Identifier.of(MOD_ID, "spokelands_function"),
                SpokelandsFunction.CODEC_HOLDER.codec());
        Registry.register(Registries.DENSITY_FUNCTION_TYPE, Identifier.of(MOD_ID, "spokelands_surface_function"),
                SpokelandsSurfaceFunction.CODEC_HOLDER.codec());
        Registry.register(Registries.DENSITY_FUNCTION_TYPE, Identifier.of(MOD_ID, "constant_unlimited"),
                ConstantUnlimited.CODEC_HOLDER.codec());
        Registry.register(Registries.DENSITY_FUNCTION_TYPE, Identifier.of(MOD_ID, "offset"),
                OffsetDensityFunction.CODEC_HOLDER.codec());
        Registry.register(Registries.DENSITY_FUNCTION_TYPE, Identifier.of(MOD_ID, "x_range_switch"),
                XRangeSwitchDensityFunction.CODEC_HOLDER.codec());

        Registry.register(Registries.MATERIAL_CONDITION, Identifier.of(MOD_ID, "x_range"),
                XRangeMaterialCondition.CODEC.codec());

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Runnable task;
            while ((task = SERVER_TASKS.poll()) != null) {
                try {
                    task.run();
                } catch (Exception e) {
                    LOGGER.error("Error executing delayed task", e);
                }
            }
        });

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            CACHED_SERVER = server;
            try {
                UNDERWORLD_BIOME = server.getRegistryManager()
                        .getOrThrow(RegistryKeys.BIOME)
                        .getEntry(Identifier.of(MOD_ID, "underworld")).orElse(null);
                UNDERWORLD_OAK_BIOME = server.getRegistryManager()
                        .getOrThrow(RegistryKeys.BIOME)
                        .getEntry(Identifier.of(MOD_ID, "underworld_oak")).orElse(null);
                VOID_BIOME = server.getRegistryManager()
                        .getOrThrow(RegistryKeys.BIOME)
                        .getEntry(Identifier.of("minecraft", "the_void")).orElse(null);
                SNOWY_BIOME = server.getRegistryManager()
                        .getOrThrow(RegistryKeys.BIOME)
                        .getEntry(Identifier.of("minecraft", "snowy_plains")).orElseThrow();
                CHERRY_BIOME = server.getRegistryManager()
                        .getOrThrow(RegistryKeys.BIOME)
                        .getEntry(Identifier.of("minecraft", "cherry_grove")).orElseThrow();
                PLAINS_BIOME = server.getRegistryManager()
                        .getOrThrow(RegistryKeys.BIOME)
                        .getEntry(Identifier.of("minecraft", "plains")).orElseThrow();
                DESERT_BIOME = server.getRegistryManager()
                        .getOrThrow(RegistryKeys.BIOME)
                        .getEntry(Identifier.of("minecraft", "desert")).orElseThrow();
                WARPED_FOREST_BIOME = server.getRegistryManager()
                        .getOrThrow(RegistryKeys.BIOME)
                        .getEntry(Identifier.of("minecraft", "warped_forest")).orElseThrow();

                // One per chunk
                String[] chunklandsBiomeIds = {
                        "minecraft:plains", "minecraft:forest", "minecraft:birch_forest",
                        "minecraft:dark_forest", "minecraft:taiga", "minecraft:snowy_taiga",
                        "minecraft:snowy_plains", "minecraft:savanna", "minecraft:desert",
                        "minecraft:badlands", "minecraft:jungle", "minecraft:swamp",
                        "minecraft:cherry_grove", "minecraft:meadow", "minecraft:windswept_hills",
                        "minecraft:grove", "minecraft:flower_forest", "minecraft:mushroom_fields",
                        "minecraft:old_growth_pine_taiga", "minecraft:wooded_badlands"
                };
                CHUNKLANDS_BIOMES.clear();
                var biomeRegistry = server.getRegistryManager().getOrThrow(RegistryKeys.BIOME);
                for (String id : chunklandsBiomeIds) {
                    biomeRegistry.getEntry(Identifier.of(id)).ifPresent(CHUNKLANDS_BIOMES::add);
                }
            } catch (Exception e) {
                LOGGER.error("Failed to load biomes", e);
            }
        });
    }
}
