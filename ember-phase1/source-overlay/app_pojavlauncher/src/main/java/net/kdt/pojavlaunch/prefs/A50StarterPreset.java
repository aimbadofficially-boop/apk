package net.kdt.pojavlaunch.prefs;

/** Conservative, experimental starting values; not a performance guarantee. */
public final class A50StarterPreset {
    public static final int RESOLUTION_PERCENT = 50;

    private A50StarterPreset() {}

    /** Uses reported physical RAM, never advertised RAM expansion. */
    public static int heapMiB(boolean is32Bit, int physicalRamMiB) {
        if (physicalRamMiB <= 0) return 512;
        if (physicalRamMiB < 1024) return 296;
        if (physicalRamMiB < 2048) return 512;
        return is32Bit ? 696 : 936;
    }
}
