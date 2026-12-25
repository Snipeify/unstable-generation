package net.unstablegeneration;

/**
 * Copied Farlands, X 12,550,000 to 12,570,000.
 * Every chunk samples the same template chunk, so the terrain repeats.
 */
public final class CopiedFarlands {
    public static final int MIN_X = 12_550_000;
    public static final int MAX_X = 12_570_000; // exclusive, Floating Farlands starts here

    // Template chunk, inside the 32-bit overflow terrain
    public static final int TEMPLATE_CHUNK_X = 12_550_832;
    public static final int TEMPLATE_CHUNK_Z = 0;

    private CopiedFarlands() {}

    public static boolean contains(int blockX) {
        return blockX >= MIN_X && blockX < MAX_X;
    }

    public static int toSampleX(int blockX) {
        return TEMPLATE_CHUNK_X + Math.floorMod(blockX, 16);
    }

    public static int toSampleZ(int blockZ) {
        return TEMPLATE_CHUNK_Z + Math.floorMod(blockZ, 16);
    }
}
