package net.unstablegeneration;

/**
 * Terrain for the Great Sea, an ocean raised to Y 200 with a sand slope around it.
 *
 * Everything is based on the distance to the shoreline. It's negative in the water and positive on
 * land: the sand comes up from the sea floor, goes over a low crest right behind the shoreline and
 * then drops down to normal terrain. Terrain, water and biomes all have to use this class, otherwise
 * they stop lining up.
 */
public final class GreatSeaTerrain {

    // Inland edge of the beach
    public static final int EAST_EDGE = -250_000;
    public static final int WEST_EDGE = -1_000_821;
    public static final int NORTH_EDGE = -350_821;
    public static final int SOUTH_EDGE = 350_821;

    /** Highest water block. The shoreline sand is one above it. */
    public static final int WATER_Y = 199;

    public static final double BEACH_WIDTH = 520.0; // shoreline to inland edge
    public static final double SLOPE_WIDTH = 620.0; // shoreline to sea floor
    public static final double CREST = 16.0; // distance from the shoreline to the crest
    public static final double BLEND_WIDTH = 70.0; // inland part that fades into normal terrain

    private static final double SHORE_Y = 199.5;
    private static final double CREST_Y = 202.0;
    private static final double INLAND_Y = 65.0;
    private static final double FLOOR_Y = 44.0;

    private GreatSeaTerrain() {
    }

    // Perlin noise

    private static double fade(double t) {
        return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    }

    private static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    private static double grad2D(int hash, double x, double z) {
        int h = hash & 7;
        double u = h < 4 ? x : z;
        double v = h < 4 ? z : x;
        return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
    }

    private static double grad3D(int hash, double x, double y, double z) {
        int h = hash & 15;
        double u = h < 8 ? x : y;
        double v = h < 4 ? y : h == 12 || h == 14 ? x : z;
        return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
    }

    private static int hashCoord(int x, int z, long seed) {
        long h = seed;
        h ^= (long) x * 0x9E3779B97F4A7C15L;
        h ^= (long) z * 0x6C62272E07BB0142L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return (int) (h ^ (h >>> 31));
    }

    private static int hashCoord3D(int x, int y, int z, long seed) {
        long h = seed;
        h ^= (long) x * 0x9E3779B97F4A7C15L;
        h ^= (long) y * 0x85EBCA6B1484C3F1L;
        h ^= (long) z * 0x6C62272E07BB0142L;
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return (int) (h ^ (h >>> 31));
    }

    /** 2D gradient noise, roughly -1 to 1. */
    public static double noise2D(double x, double z, long seed) {
        int xi = (int) Math.floor(x);
        int zi = (int) Math.floor(z);
        double xf = x - xi;
        double zf = z - zi;
        double u = fade(xf);
        double v = fade(zf);

        double n00 = grad2D(hashCoord(xi, zi, seed), xf, zf);
        double n10 = grad2D(hashCoord(xi + 1, zi, seed), xf - 1, zf);
        double n01 = grad2D(hashCoord(xi, zi + 1, seed), xf, zf - 1);
        double n11 = grad2D(hashCoord(xi + 1, zi + 1, seed), xf - 1, zf - 1);

        return lerp(v, lerp(u, n00, n10), lerp(u, n01, n11));
    }

    /** 3D gradient noise, roughly -1 to 1. */
    public static double noise3D(double x, double y, double z, long seed) {
        int xi = (int) Math.floor(x);
        int yi = (int) Math.floor(y);
        int zi = (int) Math.floor(z);
        double xf = x - xi;
        double yf = y - yi;
        double zf = z - zi;
        double u = fade(xf);
        double v = fade(yf);
        double w = fade(zf);

        double n000 = grad3D(hashCoord3D(xi, yi, zi, seed), xf, yf, zf);
        double n100 = grad3D(hashCoord3D(xi + 1, yi, zi, seed), xf - 1, yf, zf);
        double n010 = grad3D(hashCoord3D(xi, yi + 1, zi, seed), xf, yf - 1, zf);
        double n110 = grad3D(hashCoord3D(xi + 1, yi + 1, zi, seed), xf - 1, yf - 1, zf);
        double n001 = grad3D(hashCoord3D(xi, yi, zi + 1, seed), xf, yf, zf - 1);
        double n101 = grad3D(hashCoord3D(xi + 1, yi, zi + 1, seed), xf - 1, yf, zf - 1);
        double n011 = grad3D(hashCoord3D(xi, yi + 1, zi + 1, seed), xf, yf - 1, zf - 1);
        double n111 = grad3D(hashCoord3D(xi + 1, yi + 1, zi + 1, seed), xf - 1, yf - 1, zf - 1);

        double x00 = lerp(u, n000, n100);
        double x10 = lerp(u, n010, n110);
        double x01 = lerp(u, n001, n101);
        double x11 = lerp(u, n011, n111);

        double y0 = lerp(v, x00, x10);
        double y1 = lerp(v, x01, x11);

        return lerp(w, y0, y1);
    }

    private static double smoothstep(double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        return t * t * (3.0 - 2.0 * t);
    }

    /** Distance to the shoreline. Negative in the water, positive on land. */
    public static double shoreDistance(double x, double z) {
        double dx = Math.max(x - EAST_EDGE, WEST_EDGE - x);
        double dz = Math.max(z - SOUTH_EDGE, NORTH_EDGE - z);
        double edge = Math.max(dx, dz);

        // Too far out for the warp to matter
        if (edge > 0.0 || edge < -2000.0) {
            return edge + BEACH_WIDTH;
        }

        // Round corners
        double cx = dx + BEACH_WIDTH + SLOPE_WIDTH;
        double cz = dz + BEACH_WIDTH + SLOPE_WIDTH;
        double dist = cx > 0.0 && cz > 0.0
                ? Math.sqrt(cx * cx + cz * cz) - SLOPE_WIDTH
                : Math.max(cx, cz) - SLOPE_WIDTH;

        double warp = noise2D(x / 260.0, z / 260.0, 1337L) * 28.0
                + noise2D(x / 78.0, z / 78.0, 1338L) * 27.0;
        return dist + warp * (1.0 - smoothstep((dist - 340.0) / 180.0));
    }

    /** 1 where the slope runs along x, 0 where it runs along z, in between at the corners. */
    private static double slopeAlongX(double x, double z) {
        double cx = Math.max(0.0, Math.max(x - EAST_EDGE, WEST_EDGE - x) + BEACH_WIDTH + SLOPE_WIDTH);
        double cz = Math.max(0.0, Math.max(z - SOUTH_EDGE, NORTH_EDGE - z) + BEACH_WIDTH + SLOPE_WIDTH);
        return (cx * cx + 2500.0) / (cx * cx + cz * cz + 5000.0);
    }

    /**
     * Dunes, up to about 15 blocks up or down. They have to be steeper than the slope itself in places,
     * that's what makes the flat spots and the round swirls.
     */
    private static double dunes(double x, double z) {
        double wx = x + noise2D(x / 130.0, z / 130.0, 7331L) * 40.0;
        double wz = z + noise2D(x / 130.0, z / 130.0, 7332L) * 40.0;

        // Long ridges that run down the slope
        double alongX = slopeAlongX(x, z);
        double ridges = noise2D(wx / 210.0, wz / 78.0, 42L) * alongX
                + noise2D(wx / 78.0, wz / 210.0, 43L) * (1.0 - alongX);

        return ridges * 13.0
                + noise2D(wx / 95.0, wz / 95.0, 123L) * 12.5
                + noise2D(wx / 50.0, wz / 50.0, 456L) * 5.5
                + noise2D(wx / 24.0, wz / 24.0, 789L) * 1.0;
    }

    private static double baseHeight(double shore) {
        if (shore <= -SLOPE_WIDTH) {
            return FLOOR_Y;
        }
        if (shore <= 0.0) {
            double t = -shore / SLOPE_WIDTH;
            return SHORE_Y - (SHORE_Y - FLOOR_Y) * (1.1 * t - 0.1 * t * t);
        }
        if (shore <= CREST) {
            return lerp(smoothstep(shore / CREST), SHORE_Y, CREST_Y);
        }
        double t = Math.min(1.0, (shore - CREST) / (BEACH_WIDTH - CREST));
        return CREST_Y - (CREST_Y - INLAND_Y) * (1.06 * t - 0.06 * t * t);
    }

    /** Surface height. shore is the result of shoreDistance for the same position. */
    public static double surfaceHeight(double x, double z, double shore) {
        double fromCrest = Math.abs(shore - CREST);
        double duneScale = smoothstep(fromCrest / 85.0);
        duneScale *= 1.0 - 0.5 * smoothstep((shore - BEACH_WIDTH + BLEND_WIDTH) / BLEND_WIDTH);
        duneScale *= 1.0 - 0.6 * smoothstep((-shore - SLOPE_WIDTH + 120.0) / 120.0);

        double height = baseHeight(shore) + dunes(x, z) * duneScale;

        // Flat benches with steeper sand in between
        double bench = height / 17.0 + noise2D(x / 120.0, z / 120.0, 6060L) * 1.5;
        height += Math.sin(bench * Math.PI * 2.0) * 1.4 * duneScale;

        // Small rounded hills along the crest, these also push the shoreline in and out
        double hills = Math.max(0.0, noise2D(x / 72.0, z / 72.0, 5551L) + 0.08);
        height += hills * 15.0 * (1.0 - smoothstep(fromCrest / 55.0));

        // Dunes don't rise above the crest
        if (shore > CREST && height > CREST_Y + 2.0) {
            height -= (height - CREST_Y - 2.0) * 0.7 * smoothstep((fromCrest - 15.0) / 55.0);
        }

        // The crest holds the water back, so it can't have any gaps
        if (fromCrest <= 5.0) {
            height = Math.max(height, WATER_Y + 2.0);
        }
        // No sandbars further out, that part is ocean biome
        if (shore < -26.0) {
            height = Math.min(height, WATER_Y + Math.max(shore + 26.0, -100.0) * 0.15);
        }
        return height;
    }

    /** How steep the surface is, 1 is 45 degrees. */
    public static double steepness(int x, int z) {
        double east = surfaceHeight(x + 2, z, shoreDistance(x + 2, z));
        double west = surfaceHeight(x - 2, z, shoreDistance(x - 2, z));
        double south = surfaceHeight(x, z + 2, shoreDistance(x, z + 2));
        double north = surfaceHeight(x, z - 2, shoreDistance(x, z - 2));
        return Math.hypot(east - west, south - north) / 4.0;
    }

    /** One x, z position. Generation asks for the same column hundreds of times, so these are cached. */
    public static final class Column {
        private int x;
        private int z;
        private boolean set;

        public double shore;
        public double height;

        /** Height of the top sand block. */
        public int surfaceY() {
            return (int) Math.floor(height);
        }

        /** True if water fills the column up to WATER_Y. */
        public boolean isFlooded() {
            return shore < CREST;
        }

        /** False in the inland part that fades into normal terrain, and outside the Great Sea. */
        public boolean isFullyShaped() {
            return shore <= BEACH_WIDTH - BLEND_WIDTH;
        }

        /** 0 at the inland edge, 1 once it's fully shaped. */
        public double blend() {
            return smoothstep((BEACH_WIDTH - shore) / BLEND_WIDTH);
        }

        /** The ocean biome starts a bit away from the shoreline, everything closer is beach. */
        public boolean isOceanBiome() {
            return shore < -56.0 + noise2D(x / 65.0, z / 65.0, 2024L) * 28.0;
        }

        public boolean isBeachBiome() {
            return !isOceanBiome() && shore < BEACH_WIDTH - 12.0 + noise2D(x / 40.0, z / 40.0, 2025L) * 8.0;
        }
    }

    private static final ThreadLocal<Column[]> COLUMNS = ThreadLocal.withInitial(() -> new Column[1024]);

    /** The column at x, z, or null outside the Great Sea. The result is reused, don't keep it. */
    public static Column column(int x, int z) {
        if (x > EAST_EDGE || x < WEST_EDGE || z > SOUTH_EDGE || z < NORTH_EDGE) {
            return null;
        }
        Column[] cache = COLUMNS.get();
        int index = (x & 31) | (z & 31) << 5;
        Column column = cache[index];
        if (column == null) {
            column = cache[index] = new Column();
        }
        if (!column.set || column.x != x || column.z != z) {
            column.x = x;
            column.z = z;
            column.shore = shoreDistance(x, z);
            column.height = surfaceHeight(x, z, column.shore);
            column.set = true;
        }
        return column.shore <= BEACH_WIDTH ? column : null;
    }

    /** True if any part of the chunk is fully shaped. */
    public static boolean touchesChunk(int startX, int startZ) {
        for (int x = 0; x <= 15; x += 5) {
            for (int z = 0; z <= 15; z += 5) {
                Column column = column(startX + x, startZ + z);
                if (column != null && column.isFullyShaped()) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Y to teleport to so players land on the sand or the water. */
    public static int landingY(int x, int z) {
        Column column = column(x, z);
        return column == null ? 200 : Math.max(column.surfaceY(), WATER_Y) + 2;
    }

    /** X of the crest on the east side (or the west side) at z, where /greatsea goes. */
    public static int crestX(boolean west, int z) {
        int step = west ? 1 : -1;
        int x = west ? WEST_EDGE + 300 : EAST_EDGE - 300;
        while (shoreDistance(x, z) > CREST) {
            x += step;
        }
        return x;
    }
}
