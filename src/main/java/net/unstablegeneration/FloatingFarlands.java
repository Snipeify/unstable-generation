package net.unstablegeneration;

/**
 * Floating Farlands strip. This is plain vanilla terrain, sampled at X - OFFSET.
 *
 * Everything that reads noise (density, biomes, aquifers, carvers, surface height) has to
 * use the same mapping, otherwise they disagree or the aquifer index goes out of bounds.
 *
 * OFFSET has to stay a multiple of 16 to keep chunk and biome cells aligned, and has to
 * land outside the other zones (Amplified is 62,000 to 1,000,000).
 */
public final class FloatingFarlands {
    public static final int MIN_X = 12_570_000;
    public static final int MAX_X = 12_580_000; // exclusive
    public static final int OFFSET = 11_000_000;
    /** OFFSET in biome (quart) coordinates. */
    public static final int BIOME_OFFSET = OFFSET >> 2;

    public static final ThreadLocal<Boolean> IS_ACTIVE = ThreadLocal.withInitial(() -> false);

    private FloatingFarlands() {}

    public static boolean contains(int blockX) {
        return blockX >= MIN_X && blockX < MAX_X;
    }

    /** Block X to vanilla sampling X. Already mapped values come back unchanged. */
    public static int toSampleX(int blockX) {
        return blockX >= 12_000_000 ? blockX - OFFSET : blockX;
    }
}
