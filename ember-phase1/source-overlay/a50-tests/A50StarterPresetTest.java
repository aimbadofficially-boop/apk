import net.kdt.pojavlaunch.prefs.A50StarterPreset;

/** Policy-only JVM checks; these are not Android UI/device tests. */
public final class A50StarterPresetTest {
    private static int assertions;
    private static void equal(int actual, int expected) {
        assertions++;
        if (actual != expected) throw new AssertionError(actual + " != " + expected);
    }
    public static void main(String[] args) {
        equal(A50StarterPreset.heapMiB(false, 3072), 936);
        equal(A50StarterPreset.heapMiB(true, 3072), 696);
        equal(A50StarterPreset.heapMiB(false, 2900), 936);
        equal(A50StarterPreset.heapMiB(false, 1536), 512);
        equal(A50StarterPreset.heapMiB(true, 768), 296);
        equal(A50StarterPreset.heapMiB(false, 0), 512);
        equal(A50StarterPreset.heapMiB(false, -1), 512);
        equal(A50StarterPreset.heapMiB(false, 6144), 936);
        equal(A50StarterPreset.RESOLUTION_PERCENT, 50);
        System.out.println("PASS: " + assertions + " starter-policy assertions (not device tests)");
    }
}
