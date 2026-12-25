package net.unstablegeneration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The green crystals in the Underworld. A cluster is a bunch of straight crystals that grow out of one
 * wide base, from huge ones down to small stubs.
 */
public final class UnderworldCrystals {

    /** How far in chunks a cluster can reach from the chunk it starts in. */
    public static final int REACH = 5;

    private static final double CHANCE = 0.005; // per chunk

    private final List<Crystal> crystals = new ArrayList<>();

    private UnderworldCrystals() {
    }

    /** Height of the Underworld floor. */
    public static int surfaceY(int x, int z) {
        double noise = GreatSeaTerrain.noise2D(x / 120.0, z / 120.0, 1111L) * 15.0
                + GreatSeaTerrain.noise2D(x / 60.0, z / 60.0, 2222L) * 5.0
                + GreatSeaTerrain.noise2D(x / 20.0, z / 20.0, 3333L) * 2.0;
        return -150 + (int) noise;
    }

    /** The crystals that start in this chunk, or null if there are none. */
    public static UnderworldCrystals startingIn(long worldSeed, int chunkX, int chunkZ) {
        Random random = new Random(worldSeed ^ (chunkX * 31298711L) ^ (chunkZ * 116129781L) ^ 8888L);
        if (random.nextDouble() >= CHANCE) {
            return null;
        }

        UnderworldCrystals result = new UnderworldCrystals();
        int x = chunkX * 16 + 2 + random.nextInt(12);
        int z = chunkZ * 16 + 2 + random.nextInt(12);
        result.addCluster(random, x, z);

        // Usually there's a second or third one close by
        int more = random.nextInt(3);
        double angle = random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < more; i++) {
            double distance = 23.0 + random.nextDouble() * 6.0;
            result.addCluster(random, x + (int) (Math.cos(angle) * distance), z + (int) (Math.sin(angle) * distance));
            angle += 1.6 + random.nextDouble() * 1.8;
        }
        return result;
    }

    private void addCluster(Random random, int x, int z) {
        double turn = random.nextDouble() * Math.PI * 2.0;

        // Huge ones in the middle, only the first one leans a lot
        int huge = 1 + random.nextInt(2);
        for (int i = 0; i < huge; i++) {
            double angle = turn + i * (2.2 + random.nextDouble());
            double lean = i == 0 ? 0.12 + random.nextDouble() * 0.42 : random.nextDouble() * 0.12;
            add(random, x, z, angle, i == 0 ? 2.0 : 5.0, 26.0 + random.nextInt(14), 4.4 + random.nextDouble() * 1.9, lean);
        }

        int medium = 3 + random.nextInt(3);
        for (int i = 0; i < medium; i++) {
            double angle = turn + 1.0 + (i + random.nextDouble() * 0.6) * Math.PI * 2.0 / medium;
            add(random, x, z, angle, 5.0 + random.nextDouble() * 3.0, 12.0 + random.nextInt(11), 2.3 + random.nextDouble() * 1.4, random.nextDouble() * 0.2);
        }

        // These merge into one wide base
        int stubs = 11 + random.nextInt(5);
        for (int i = 0; i < stubs; i++) {
            double angle = turn + (i + random.nextDouble() * 0.8) * Math.PI * 2.0 / stubs;
            add(random, x, z, angle, 6.5 + random.nextDouble() * 4.0, 3.0 + random.nextInt(10), 1.5 + random.nextDouble() * 1.2, random.nextDouble() * 0.12);
        }
    }

    private void add(Random random, int x, int z, double angle, double distance, double height, double radius, double lean) {
        double baseX = x + Math.cos(angle) * distance;
        double baseZ = z + Math.sin(angle) * distance;
        int ground = surfaceY((int) Math.floor(baseX), (int) Math.floor(baseZ));
        crystals.add(new Crystal(random, baseX, ground, baseZ, Math.cos(angle) * lean, Math.sin(angle) * lean, height, radius));
    }

    public interface Placer {
        void place(int x, int y, int z, boolean core);
    }

    /** Calls the placer for every crystal block inside the given 16x16 area. Core blocks go over glass. */
    public void forEachIn(int startX, int startZ, Placer placer) {
        for (Crystal crystal : crystals) {
            crystal.forEachIn(startX, startZ, placer);
        }
    }

    /** Six flat sides around a straight, leaning axis. Every side starts to close in at its own height. */
    private static final class Crystal {
        private static final int SIDES = 6;
        private static final int ROOT = 7; // blocks below the ground, so slopes don't leave gaps

        private final double baseX;
        private final int baseY;
        private final double baseZ;
        private final double leanX;
        private final double leanZ;
        private final double height; // where the sides would meet
        private final int top; // cut off before that, so the tip is a block or two wide
        private final double radius;
        private final boolean glassOnly;
        private final double[] normalX = new double[SIDES];
        private final double[] normalZ = new double[SIDES];
        private final double[] size = new double[SIDES];
        private final double[] taperStart = new double[SIDES];

        private Crystal(Random random, double baseX, int baseY, double baseZ, double leanX, double leanZ, double height, double radius) {
            this.baseX = baseX;
            this.baseY = baseY;
            this.baseZ = baseZ;
            this.leanX = leanX;
            this.leanZ = leanZ;
            this.height = height;
            this.radius = radius;
            this.glassOnly = height < 24.0 && random.nextInt(4) == 0;

            double turn = random.nextDouble() * Math.PI;
            double tipLength = Math.min(0.5, 2.0 * radius / height);
            this.top = (int) (height * (1.0 - tipLength * 0.75 / radius));
            for (int i = 0; i < SIDES; i++) {
                double angle = turn + i * Math.PI * 2.0 / SIDES;
                normalX[i] = Math.cos(angle);
                normalZ[i] = Math.sin(angle);
                size[i] = radius * (0.85 + random.nextDouble() * 0.3);
                taperStart[i] = 1.0 - tipLength * (0.35 + random.nextDouble() * 1.3);
            }
        }

        private void forEachIn(int startX, int startZ, Placer placer) {
            for (int dy = -ROOT; dy <= top; dy++) {
                double centerX = baseX + leanX * dy;
                double centerZ = baseZ + leanZ * dy;
                int minX = Math.max(startX, (int) Math.floor(centerX - radius * 1.4));
                int maxX = Math.min(startX + 15, (int) Math.ceil(centerX + radius * 1.4));
                int minZ = Math.max(startZ, (int) Math.floor(centerZ - radius * 1.4));
                int maxZ = Math.min(startZ + 15, (int) Math.ceil(centerZ + radius * 1.4));
                for (int x = minX; x <= maxX; x++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        if (contains(x, dy, z)) {
                            placer.place(x, baseY + dy, z, isCore(x, dy, z));
                        }
                    }
                }
            }
        }

        /** Froglight fills the inside, there's always at least one layer of glass around it. */
        private boolean isCore(int x, int dy, int z) {
            return !glassOnly && contains(x + 1, dy, z) && contains(x - 1, dy, z)
                    && contains(x, dy, z + 1) && contains(x, dy, z - 1)
                    && contains(x, dy + 1, z) && contains(x, dy - 1, z)
                    // Some spots are only glass
                    && GreatSeaTerrain.noise3D(x / 4.5, (baseY + dy) / 6.0, z / 4.5, 8181L) < 0.24;
        }

        private boolean contains(int blockX, int dy, int blockZ) {
            if (dy > top) {
                return false;
            }
            double x = blockX + 0.5 - baseX - leanX * dy;
            double z = blockZ + 0.5 - baseZ - leanZ * dy;
            double up = dy / height;
            for (int i = 0; i < SIDES; i++) {
                double limit = size[i];
                if (up > taperStart[i]) {
                    limit *= 1.0 - (up - taperStart[i]) / (1.0 - taperStart[i]);
                }
                if (x * normalX[i] + z * normalZ[i] > Math.max(limit, 0.75)) {
                    return false;
                }
            }
            return true;
        }
    }
}
