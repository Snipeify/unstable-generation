package net.unstablegeneration.mixin;

import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.MultiNoiseBiomeSource;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;
import net.unstablegeneration.FloatingFarlands;
import net.unstablegeneration.GreatSeaTerrain;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(MultiNoiseBiomeSource.class)
public class MixinMultiNoiseBiomeSource {

    private RegistryEntry<Biome> unstableGen$oceanBiomeId  = null;
    private RegistryEntry<Biome> unstableGen$beachBiomeId  = null;
    private RegistryEntry<Biome> unstableGen$plainsBiomeId = null;
    private RegistryEntry<Biome> unstableGen$badlandsBiomeId = null;
    private boolean unstableGen$biomesInited = false;
    private boolean unstableGen$isNether = false;

    @Inject(method = "getBiome", at = @At("RETURN"), cancellable = true)
    private void unstableGen$overrideBiome(int x, int y, int z,
            MultiNoiseUtil.MultiNoiseSampler noise,
            CallbackInfoReturnable<RegistryEntry<Biome>> cir) {
        // Biome coords are blocks / 4
        int realX = x << 2;
        int realZ = z << 2;

        if (realX >= -285_000 && !this.unstableGen$biomesInited) {
            // still have to init to find out if this is the Nether
        }

        if (!this.unstableGen$biomesInited) {
            MultiNoiseBiomeSource source = (MultiNoiseBiomeSource)(Object) this;
            for (RegistryEntry<Biome> b : source.getBiomes()) {
                if (b.getKey().isPresent()) {
                    String path = b.getKey().get().getValue().getPath();
                    if (path.equals("deep_lukewarm_ocean")) this.unstableGen$oceanBiomeId = b;
                    if (path.equals("desert"))              this.unstableGen$beachBiomeId  = b;
                    if (path.equals("nether_wastes"))       this.unstableGen$isNether      = true;
                    if (path.equals("plains"))              this.unstableGen$plainsBiomeId = b;
                    if (path.equals("badlands"))            this.unstableGen$badlandsBiomeId = b;
                }
            }
            // Only the overworld source has these, so try again next time if they're missing
            if (this.unstableGen$oceanBiomeId != null && this.unstableGen$beachBiomeId != null) {
                this.unstableGen$biomesInited = true;
            }
        }

        // Underworld, Y < -50 in the Nether
        if (this.unstableGen$isNether && (y << 2) <= -50) {
            if (UnstableGenerationMod.UNDERWORLD_BIOME != null) {
                double oakNoise = GreatSeaTerrain.noise2D(realX / 300.0, realZ / 300.0, 9999L);
                if (oakNoise > 0.65 && UnstableGenerationMod.UNDERWORLD_OAK_BIOME != null) {
                    cir.setReturnValue(UnstableGenerationMod.UNDERWORLD_OAK_BIOME);
                } else {
                    cir.setReturnValue(UnstableGenerationMod.UNDERWORLD_BIOME);
                }
            }
            return;
        }

        // Furtherlands
        if (realZ <= -17550000) {
            if (UnstableGenerationMod.SNOWY_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.SNOWY_BIOME);
            }
            return;
        }

        // Spokelands
        if (realZ >= 12550000 && realZ < 12600000) {
            if (this.unstableGen$plainsBiomeId != null) {
                cir.setReturnValue(this.unstableGen$plainsBiomeId);
            } else if (UnstableGenerationMod.PLAINS_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.PLAINS_BIOME);
            }
            return;
        }

        // Spokelands Ravenger
        if (realZ >= 12600000 && realZ < 12620000) {
            if (this.unstableGen$badlandsBiomeId == null) {
                MultiNoiseBiomeSource source = (MultiNoiseBiomeSource)(Object) this;
                for (RegistryEntry<Biome> b : source.getBiomes()) {
                    if (b.getKey().isPresent()) {
                        String path = b.getKey().get().getValue().getPath();
                        if (path.equals("badlands")) this.unstableGen$badlandsBiomeId = b;
                    }
                }
            }
            if (this.unstableGen$badlandsBiomeId != null) {
                cir.setReturnValue(this.unstableGen$badlandsBiomeId);
                return;
            }
        }

        // Spokelands Warpforest
        if (realZ >= 12620000 && realZ < 12670000) {
            if (UnstableGenerationMod.WARPED_FOREST_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.WARPED_FOREST_BIOME);
                return;
            }
        }

        // Chunklands, decay and ocean
        if (realX >= 12650000 && realX < 12_802_100) {
            if (realX >= 12801940) {
                if (this.unstableGen$oceanBiomeId != null) {
                    cir.setReturnValue(this.unstableGen$oceanBiomeId);
                }
                return;
            }
            List<RegistryEntry<Biome>> pool
                    = UnstableGenerationMod.CHUNKLANDS_BIOMES;
            if (!pool.isEmpty()) {
                int cx = Math.floorDiv(realX, 16);
                if (realX >= 12800000) {
                    cx = 799_999;
                }
                int cz = Math.floorDiv(realZ, 16);
                long h = (long) cx * 2654435761L ^ (long) cz * 2246822519L;
                h ^= h >>> 17; h *= 0xbf58476d1ce4e5b9L;
                h ^= h >>> 31; h *= 0x94d049bb133111ebL;
                h ^= h >>> 33;
                int idx = (int) (Math.abs(h) % pool.size());
                cir.setReturnValue(pool.get(idx));
            }
            return;
        }

        // Cherry Farlands
        if (realX >= 12600000 && realX < 12650000) {
            if (UnstableGenerationMod.CHERRY_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.CHERRY_BIOME);
            }
            return;
        }

        // Spikes Farlands
        if (realX >= 12575000 && realX < 12580000) {
            if (UnstableGenerationMod.SNOWY_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.SNOWY_BIOME);
            }
            return;
        }

                // Copied Farlands
        if (realX >= 12_550_000 && realX < 12_570_000) {
            int section = Math.floorMod(Math.floorDiv(realZ, 64), 4);
            MultiNoiseBiomeSource src = (MultiNoiseBiomeSource)(Object) this;
            RegistryEntry<Biome> bm = null;
            if (section == 0) { // Dark Oak
                for (RegistryEntry<Biome> b : src.getBiomes()) {
                    if (b.getKey().isPresent() && b.getKey().get().getValue().getPath().equals("dark_forest")) {
                        bm = b; break;
                    }
                }
            } else if (section == 1) { // Birch
                for (RegistryEntry<Biome> b : src.getBiomes()) {
                    if (b.getKey().isPresent() && b.getKey().get().getValue().getPath().equals("birch_forest")) {
                        bm = b; break;
                    }
                }
            } else if (section == 2) { // Plains
                bm = (this.unstableGen$plainsBiomeId != null) ? this.unstableGen$plainsBiomeId : UnstableGenerationMod.PLAINS_BIOME;
            } else { // Spruce (Taiga)
                for (RegistryEntry<Biome> b : src.getBiomes()) {
                    if (b.getKey().isPresent() && b.getKey().get().getValue().getPath().equals("taiga")) {
                        bm = b; break;
                    }
                }
                if (bm == null) bm = UnstableGenerationMod.SNOWY_BIOME;
            }
            if (bm != null) {
                cir.setReturnValue(bm);
                return;
            }
        }
        // Flat plains
        if (realX >= 2_000_000 && realX < 12_550_000) {
            RegistryEntry<Biome> plains = (this.unstableGen$plainsBiomeId != null)
                    ? this.unstableGen$plainsBiomeId
                    : UnstableGenerationMod.PLAINS_BIOME;
            if (plains != null) {
                cir.setReturnValue(plains);
                return;
            }
        }
        // Repeating Farlands, has to come before the plains check
        // Plains in the central valley, biome per chunk on the sides
        if (realX >= 12_580_000 && realX < 12_600_000) {
            boolean inValley = Math.abs(realZ) < 64;
            int realY = y << 2;
            if (inValley || realY < 250) {
                if (UnstableGenerationMod.PLAINS_BIOME != null)
                    cir.setReturnValue(UnstableGenerationMod.PLAINS_BIOME);
            } else {
                int cz = Math.floorDiv(realZ, 16);
                long hz = (long) cz * 2654435761L;
                hz ^= hz >>> 17; hz *= 0xbf58476d1ce4e5b9L;
                hz ^= hz >>> 31; hz *= 0x94d049bb133111ebL;
                hz ^= hz >>> 33;
                int slot = (int)(Math.abs(hz) % 5);
                RegistryEntry<Biome> bm = null;
                switch (slot) {
                    case 0: case 2: {
                        String target = (slot == 0) ? "birch_forest" : "dark_forest";
                        MultiNoiseBiomeSource src = (MultiNoiseBiomeSource)(Object) this;
                        for (RegistryEntry<Biome> b : src.getBiomes()) {
                            if (b.getKey().isPresent() && b.getKey().get().getValue().getPath().equals(target)) {
                                bm = b; break;
                            }
                        }
                        break;
                    }
                    case 1: bm = UnstableGenerationMod.CHERRY_BIOME; break;
                    case 3: bm = UnstableGenerationMod.PLAINS_BIOME; break;
                    default: bm = UnstableGenerationMod.SNOWY_BIOME; break;
                }
                if (bm != null) cir.setReturnValue(bm);
            }
            return;
        }

        // Beyond Farlands
        if (realX >= 12_802_100 || realZ >= 17550821) {
            if (UnstableGenerationMod.PLAINS_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.PLAINS_BIOME);
            }
            return;
        }

        // Smuggler's Past
        if (realX >= -605000 && realX <= -595000) {
            if (UnstableGenerationMod.SNOWY_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.SNOWY_BIOME);
            }
            return;
        }

        if (realZ >= -200000 && realZ <= -100000) {
            if (UnstableGenerationMod.SNOWY_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.SNOWY_BIOME);
            }
            return;
        }

        // Great Sea ocean
        boolean inOcean = realX < GreatSeaTerrain.OCEAN_X_MAX
                       && realX > GreatSeaTerrain.OCEAN_X_MIN
                       && realZ > GreatSeaTerrain.OCEAN_Z_MIN
                       && realZ < GreatSeaTerrain.OCEAN_Z_MAX;
        if (inOcean) {
            if (this.unstableGen$oceanBiomeId == null) {
                MultiNoiseBiomeSource source = (MultiNoiseBiomeSource)(Object) this;
                for (RegistryEntry<Biome> b : source.getBiomes()) {
                    if (b.getKey().isPresent()) {
                        String path = b.getKey().get().getValue().getPath();
                        if (path.equals("deep_lukewarm_ocean")) this.unstableGen$oceanBiomeId = b;
                    }
                }
            }
            RegistryEntry<Biome> o = this.unstableGen$oceanBiomeId;
            if (o != null) {
                cir.setReturnValue(o);
            }
            return;
        }

        // Great Sea beach
        boolean inZDonutRange = realZ >= GreatSeaTerrain.NORTH_BEACH_INLAND && realZ <= GreatSeaTerrain.SOUTH_BEACH_INLAND;
        boolean inXDonutRange = realX >= GreatSeaTerrain.FAR_BEACH_END && realX <= GreatSeaTerrain.BEACH_START;

        boolean isXBeach = inXDonutRange && inZDonutRange
            && (realX >= GreatSeaTerrain.OCEAN_X_MAX || realX <= GreatSeaTerrain.OCEAN_X_MIN); // east or west
        boolean isZBeach = inXDonutRange && inZDonutRange
            && (realZ <= GreatSeaTerrain.OCEAN_Z_MIN || realZ >= GreatSeaTerrain.OCEAN_Z_MAX); // north or south

        if (isXBeach || isZBeach) {
            if (this.unstableGen$beachBiomeId == null) {
                MultiNoiseBiomeSource source = (MultiNoiseBiomeSource)(Object) this;
                for (RegistryEntry<Biome> b : source.getBiomes()) {
                    if (b.getKey().isPresent()) {
                        String path = b.getKey().get().getValue().getPath();
                        if (path.equals("desert")) this.unstableGen$beachBiomeId = b;
                    }
                }
            }
            RegistryEntry<Biome> b = this.unstableGen$beachBiomeId != null ? this.unstableGen$beachBiomeId : UnstableGenerationMod.DESERT_BIOME;
            if (b != null) {
                cir.setReturnValue(b);
            }
            return;
        }

        // Use the same mapped X as the terrain, see FloatingFarlands
        if (FloatingFarlands.contains(realX)) {
            MultiNoiseBiomeSource source = (MultiNoiseBiomeSource)(Object) this;
            cir.setReturnValue(source.getBiome(x - FloatingFarlands.BIOME_OFFSET, y, z, noise));
            return;
        }
                // Only in the Farlands, doing this everywhere breaks normal oceans
        if (Math.max(Math.abs(realX), Math.abs(realZ)) >= 12000000) {
            int wrappedX = x % 3000000;
            if (wrappedX < 0) wrappedX += 3000000;
            if (x != wrappedX) {
                MultiNoiseBiomeSource source = (MultiNoiseBiomeSource)(Object) this;
                cir.setReturnValue(source.getBiome(wrappedX, y, z, noise));
            }
        }
    }
}
