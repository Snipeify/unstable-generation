package net.unstablegeneration;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/** Shape of a Great Sea palm: a long leaning trunk with a round crown of thin fronds. */
public final class PalmTree {

    /** No block is further than this from the base on x or z. */
    public static final int REACH = 26;

    /** Position relative to the base, packed with key(), true for logs and false for leaves. */
    private final Map<Integer, Boolean> blocks = new LinkedHashMap<>();

    public interface Placer {
        void place(int x, int y, int z, boolean log);
    }

    public PalmTree(Random random) {
        double length = 16.0 + random.nextInt(6);
        double tilt = Math.toRadians(12.0 + random.nextDouble() * 40.0);
        double direction = random.nextDouble() * Math.PI * 2.0;
        double curve = 0.8 + random.nextDouble() * 0.8;
        double lean = Math.sin(tilt) * length;
        double height = Math.cos(tilt) * length;

        double topX = 0.0;
        double topY = 0.0;
        double topZ = 0.0;
        for (double t = 0.0; t <= 1.0; t += 0.02) {
            double out = lean * Math.pow(t, curve);
            topX = Math.cos(direction) * out;
            topY = height * t;
            topZ = Math.sin(direction) * out;
            line(topX, topY, topZ, true);
        }
        for (int y = -4; y < 0; y++) {
            blocks.put(key(0, y, 0), true);
        }

        // Fronds pointing up, out and down, each one bends towards the ground
        fronds(random, topX, topY, topZ, 5, 66.0, 5.0, 1.2);
        fronds(random, topX, topY, topZ, 8, 34.0, 6.8, 4.0);
        fronds(random, topX, topY, topZ, 7, 2.0, 5.8, 3.5);

        // Thicker in the middle
        int cx = (int) Math.round(topX);
        int cy = (int) Math.round(topY);
        int cz = (int) Math.round(topZ);
        for (int x = -2; x <= 2; x++) {
            for (int y = -1; y <= 2; y++) {
                for (int z = -2; z <= 2; z++) {
                    if (x * x + y * y + z * z <= 5) {
                        blocks.putIfAbsent(key(cx + x, cy + y, cz + z), false);
                    }
                }
            }
        }
    }

    private void fronds(Random random, double x, double y, double z, int count, double pitch, double length, double droop) {
        double start = random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < count; i++) {
            double angle = start + (i + random.nextDouble() * 0.45) * Math.PI * 2.0 / count;
            double up = Math.toRadians(pitch + (random.nextDouble() - 0.5) * 16.0);
            double size = length + random.nextDouble() * 1.5;
            lastX = (int) Math.round(x);
            lastY = (int) Math.round(y);
            lastZ = (int) Math.round(z);
            for (double t = 0.0; t <= 1.0; t += 0.04) {
                double out = Math.cos(up) * size * t;
                line(x + Math.cos(angle) * out, y + Math.sin(up) * size * t - droop * t * t, z + Math.sin(angle) * out, false);
            }
        }
    }

    private int lastX;
    private int lastY;
    private int lastZ;

    /** Adds a block, and the ones between it and the last one so nothing only touches at the corners. */
    private void line(double x, double y, double z, boolean log) {
        int toX = (int) Math.round(x);
        int toY = (int) Math.round(y);
        int toZ = (int) Math.round(z);
        while (lastX != toX || lastY != toY || lastZ != toZ) {
            if (lastY != toY) {
                lastY += Integer.signum(toY - lastY);
            } else if (lastX != toX) {
                lastX += Integer.signum(toX - lastX);
            } else {
                lastZ += Integer.signum(toZ - lastZ);
            }
            add(log);
        }
        add(log);
    }

    private void add(boolean log) {
        if (log) {
            blocks.put(key(lastX, lastY, lastZ), true);
        } else {
            blocks.putIfAbsent(key(lastX, lastY, lastZ), false);
        }
    }

    private static int key(int x, int y, int z) {
        return (x + 64) << 14 | (y + 64) << 7 | (z + 64);
    }

    public void forEach(Placer placer) {
        blocks.forEach((key, log) -> placer.place((key >> 14) - 64, (key >> 7 & 127) - 64, (key & 127) - 64, log));
    }
}
