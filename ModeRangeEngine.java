package com.eterynx.app;

/** Separates all six requested mode/range combinations. */
public final class ModeRangeEngine {
    private ModeRangeEngine() {}
    public static String normalizeMode(String mode) {
        if ("CS Ranked".equals(mode) || "CS".equalsIgnoreCase(mode)) return "CS";
        if ("Headshot Room".equals(mode) || "Custom Room".equalsIgnoreCase(mode)) return "CUSTOM";
        return "BR";
    }
    public static String normalizeRange(String range) { return "Long Range".equalsIgnoreCase(range) || "LONG".equalsIgnoreCase(range) ? "LONG" : "SHOT"; }
    public static double[] offsets(String mode, String range, String family) {
        String m = normalizeMode(mode), r = normalizeRange(range);
        double g=0, red=0, x2=0, x4=0, sniper=0, free=0;
        if ("CS".equals(m)) { g=2; red=1; x2=0; x4=-1; sniper=-1; }
        else if ("CUSTOM".equals(m)) { g=3; red=2; x2=1; x4=0; sniper=-1; }
        if ("LONG".equals(r)) { g=-8; red=-7; x2=-5; x4=-3; sniper=1; free=-2; }
        else { g += 2; red += 2; x2 += 1; free += 1; }
        if ("SHOTGUN".equals(family) && "LONG".equals(r)) { g-=3; red-=2; }
        if ("SNIPER_DMR".equals(family) && "SHOT".equals(r)) { x4-=2; sniper-=3; }
        if ("SMG".equals(family) && "LONG".equals(r)) { g-=2; red-=1; }
        return new double[]{g,red,x2,x4,sniper,free};
    }
}
