package net.unstablegeneration;

/**
 * Terrain for the Great Sea, a rectangular ocean with an 821 block wide beach on all four sides.
 */
public final class GreatSeaTerrain {

    // Ocean bounds
    public static final double OCEAN_X_MAX = -250_821.0; // east
    public static final double OCEAN_X_MIN = -1_000_000.0; // west
    public static final double OCEAN_Z_MIN = -350_000.0; // north
    public static final double OCEAN_Z_MAX = 350_000.0; // south

    // Beach profile, same on all four sides
    public static final double DOWN_SLOPE_W = 485.5; // ocean edge to peak
    public static final double UP_SLOPE_W = 335.5; // peak to inland edge
    public static final double BEACH_WIDTH = DOWN_SLOPE_W + UP_SLOPE_W; // 821

    // Older east/west names
    public static final double BEACH_START = OCEAN_X_MAX + BEACH_WIDTH; // -250,000
    public static final double PEAK_X = OCEAN_X_MAX + DOWN_SLOPE_W;
    public static final double BEACH_END = OCEAN_X_MAX; // -250,821
    public static final double FAR_BEACH_OCEAN_EDGE = OCEAN_X_MIN; // -1,000,000
    public static final double FAR_BEACH_PEAK_X = OCEAN_X_MIN - DOWN_SLOPE_W; // -1,000,485.5
    public static final double FAR_BEACH_END = OCEAN_X_MIN - BEACH_WIDTH; // -1,000,821

    public static final double NORTH_BEACH_INLAND = OCEAN_Z_MIN - BEACH_WIDTH; // -350,821
    public static final double SOUTH_BEACH_INLAND = OCEAN_Z_MAX + BEACH_WIDTH; // 350,821

    public static final double SEA_LEVEL = 63.0;
    public static final double PEAK_HEIGHT = 72.0; // Y=135
    public static final double OCEAN_FLOOR = 37.0;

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

    // Domain warped octaves

    public static double computeNoise(double x, double z) {
        double wx = noise2D(x / 700.0, z / 400.0, 1337L) * 200.0
                + noise2D(x / 320.0, z / 200.0, 1338L) * 80.0;
        double wz = noise2D(x / 600.0, z / 350.0, 7331L) * 160.0
                + noise2D(x / 280.0, z / 180.0, 7332L) * 60.0;

        double nx = x + wx;
        double nz = z + wz;

        double megaDune = noise2D(nx / 800.0, nz / 90.0, 42L) * 9.0;
        double largeDune = noise2D(nx / 450.0, nz / 55.0, 123L) * 5.0;
        double medDetail = noise2D(nx / 440.0, nz / 60.0, 456L) * 2.8;
        double fineDetail = noise2D(nx / 200.0, nz / 30.0, 789L) * 1.3;
        double micro = noise2D(nx / 90.0, nz / 16.0, 1010L) * 0.5;

        double hillLarge = noise2D(nx / 900.0, nz / 900.0, 314L) * 12.0;
        double hillMedium = noise2D(nx / 450.0, nz / 450.0, 271L) * 6.0;

        double rawBulge1 = noise2D(nx / 350.0, nz / 350.0, 5551L);
        double rawBulge2 = noise2D(nx / 200.0, nz / 200.0, 5552L);
        double slopeBulge = Math.pow(Math.max(0.0, rawBulge1), 2.0) * 25.0
                + Math.pow(Math.max(0.0, rawBulge2), 2.0) * 15.0;

        return megaDune + largeDune + medDetail + fineDetail + micro + hillLarge + hillMedium + slopeBulge;
    }

    /**
     * Beach height for a distance from the ocean edge (0 = ocean edge, BEACH_WIDTH = inland edge).
     * Also writes the noise envelope to envelopeOut[0].
     */
    private static double beachHeightFromDist(double inlandDist, double[] envelopeOut) {
        if (inlandDist <= DOWN_SLOPE_W) {
            // Ocean edge up to the peak
            double t = inlandDist / DOWN_SLOPE_W;
            double tRev = 1.0 - t;
            double smoothT = tRev * 0.85 + Math.pow(tRev, 2.0) * 0.15;
            double peakY = SEA_LEVEL + PEAK_HEIGHT;
            if (envelopeOut != null)
                envelopeOut[0] = Math.cos(tRev * Math.PI / 2.0);
            return peakY - smoothT * (peakY - OCEAN_FLOOR);
        } else {
            // Peak down to the inland edge
            double t = (inlandDist - DOWN_SLOPE_W) / UP_SLOPE_W;
            double tFwd = 1.0 - t;
            double smoothT = 0.5 - 0.5 * Math.cos(tFwd * Math.PI);
            if (envelopeOut != null)
                envelopeOut[0] = Math.sin(tFwd * Math.PI / 2.0);
            return SEA_LEVEL + smoothT * PEAK_HEIGHT;
        }
    }

    /** True anywhere inside the ocean or its beach. */
    public static boolean inGreatSeaZone(double x, double z) {
        boolean inXRange = x <= BEACH_START && x >= FAR_BEACH_END;
        boolean inZRange = z >= NORTH_BEACH_INLAND && z <= SOUTH_BEACH_INLAND;
        return inXRange && inZRange;
    }

    /** Surface Y at x, z. Only valid inside the Great Sea, see inGreatSeaZone. */
    public static double computeHeight(double x, double z) {
        double noiseVal = computeNoise(x, z);

        // Distance inside each ocean edge, negative once on the beach
        double dxEast = OCEAN_X_MAX - x;
        double dxWest = x - OCEAN_X_MIN;
        double dzNorth = z - OCEAN_Z_MIN;
        double dzSouth = OCEAN_Z_MAX - z;

        boolean inOcean = dxEast > 0 && dxWest > 0 && dzNorth > 0 && dzSouth > 0;

        if (inOcean) {
            double oceanNoise = noise2D(x / 140.0, z / 80.0, 5555L) * 3.0
                    + noise2D(x / 60.0, z / 35.0, 5556L) * 1.5;
            return OCEAN_FLOOR + oceanNoise;
        }

        // Distance inland from each edge
        double idEast = -dxEast;
        double idWest = -dxWest;
        double idNorth = -dzNorth;
        double idSouth = -dzSouth;

        double bestHeight = Double.MAX_VALUE;
        double bestEnvelope = 0.0;
        double bestDist = Double.MAX_VALUE;
        boolean isEast = false, isWest = false;

        double[] env = new double[1];

        if (idEast >= 0 && idEast <= BEACH_WIDTH) {
            double h = beachHeightFromDist(idEast, env);
            if (h < bestHeight) {
                bestHeight = h;
                bestEnvelope = env[0];
                bestDist = idEast;
                isEast = true;
                isWest = false;
            }
        }
        if (idWest >= 0 && idWest <= BEACH_WIDTH) {
            double h = beachHeightFromDist(idWest, env);
            if (h < bestHeight) {
                bestHeight = h;
                bestEnvelope = env[0];
                bestDist = idWest;
                isEast = false;
                isWest = true;
            }
        }
        if (idNorth >= 0 && idNorth <= BEACH_WIDTH) {
            double h = beachHeightFromDist(idNorth, env);
            if (h < bestHeight) {
                bestHeight = h;
                bestEnvelope = env[0];
                bestDist = idNorth;
                isEast = false;
                isWest = false;
            }
        }
        if (idSouth >= 0 && idSouth <= BEACH_WIDTH) {
            double h = beachHeightFromDist(idSouth, env);
            if (h < bestHeight) {
                bestHeight = h;
                bestEnvelope = env[0];
                bestDist = idSouth;
                isEast = false;
                isWest = false;
            }
        }

        if (bestHeight == Double.MAX_VALUE) {
            // Not on any beach
            return SEA_LEVEL;
        }

        double baseHeight = bestHeight;
        double envelope = bestEnvelope;

        // Small scattered terraces
        double heightAboveSea = baseHeight - SEA_LEVEL;
        double stepSize = 5.0;
        double mod = ((heightAboveSea % stepSize) + stepSize) % stepSize;
        double stepFraction = mod / stepSize;
        double edgeFade = Math.sin(stepFraction * Math.PI);

        double wx = x + Math.sin(z / 25.0) * 15.0 + noise2D(x / 100.0, z / 100.0, 1234L) * 20.0;
        double wz = z + Math.cos(x / 25.0) * 15.0 + noise2D(x / 100.0, z / 100.0, 4321L) * 20.0;
        double randomMask = Math.max(0.0, (noise2D(wx / 45.0, wz / 45.0, 9911L) + 0.15) * 2.5);
        randomMask = Math.min(1.0, randomMask);

        double finalBlend = randomMask * edgeFade;
        double terraceHeight = SEA_LEVEL + Math.floor(heightAboveSea / stepSize) * stepSize + (stepSize / 2.0);
        baseHeight = baseHeight * (1.0 - finalBlend) + terraceHeight * finalBlend;

        double noiseScale = 0.25 + 0.75 * envelope;
        double height = baseHeight + noiseVal * noiseScale;

        // Blend into the ocean floor over the last 30 blocks
        if (bestDist < 30.0) {
            double blend = smoothstep((30.0 - bestDist) / 30.0);
            double oceanEdgeNoise = noise2D(x / 140.0, z / 80.0, 5555L) * 3.0
                    + noise2D(x / 60.0, z / 35.0, 5556L) * 1.5;
            height = height * (1.0 - blend) + (OCEAN_FLOOR + oceanEdgeNoise) * blend;
        }

        return height;
    }

    /** 0 to 1 blend from vanilla terrain, ramps up over the first 20% of the beach. */
    public static double inlandBlendFactor(double x, double z) {
        double idEast = BEACH_START - x;
        double idWest = x - FAR_BEACH_END;
        double idNorth = OCEAN_Z_MIN - z + BEACH_WIDTH;
        double idSouth = z - OCEAN_Z_MAX + BEACH_WIDTH;

        double minDist = Double.MAX_VALUE;
        if (x >= OCEAN_X_MAX && x <= BEACH_START)
            minDist = Math.min(minDist, BEACH_START - x);
        if (x <= OCEAN_X_MIN && x >= FAR_BEACH_END)
            minDist = Math.min(minDist, x - FAR_BEACH_END);
        if (z <= OCEAN_Z_MIN && z >= NORTH_BEACH_INLAND)
            minDist = Math.min(minDist, z - NORTH_BEACH_INLAND);
        if (z >= OCEAN_Z_MAX && z <= SOUTH_BEACH_INLAND)
            minDist = Math.min(minDist, SOUTH_BEACH_INLAND - z);

        if (minDist == Double.MAX_VALUE) return 1.0; // in the ocean
        double progress = minDist / (BEACH_WIDTH * 0.2);
        return Math.min(1.0, Math.max(0.0, progress));
    }

    /** Single argument version for the east and west edges. */
    public static double inlandBlendFactor(double x) {
        return inlandBlendFactor(x, 0.0);
    }
}
