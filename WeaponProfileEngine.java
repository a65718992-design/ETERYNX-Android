package com.eterynx.app;

import org.json.JSONObject;

/** Weapon-family tuning profiles. These are conservative starting points, not game telemetry. */
public final class WeaponProfileEngine {
    private WeaponProfileEngine() {}
    public static String familyFor(String weaponId) {
        if (weaponId == null) return "AR";
        switch (weaponId.toUpperCase(java.util.Locale.US)) {
            case "M1887": case "SHOTGUN": case "MAG_7": case "M1014": return "SHOTGUN";
            case "MP40": case "UMP": case "SMG": case "THOMPSON": case "VECTOR": return "SMG";
            case "WOODPECKER": case "AC80": case "SKS": case "SVD": case "SNIPER": case "AWM": case "KAR98K": return "SNIPER_DMR";
            case "DESERT_EAGLE": case "PISTOL": case "USP": case "M500": return "PISTOL";
            case "AR": case "AK": case "SCAR": case "M4A1": case "GROZA": case "XM8": return "AR";
            default: return "AR";
        }
    }
    public static double[] base(String weaponId) {
        String id = weaponId == null ? "AR" : weaponId.toUpperCase(java.util.Locale.US);
        switch (id) {
            case "DESERT_EAGLE": return new double[]{116,104,88,74,50,84};
            case "M1887": return new double[]{133,45,35,90,50,88};
            case "WOODPECKER": return new double[]{112,102,94,82,52,82};
            case "MP40": return new double[]{134,114,90,76,50,86};
            case "UMP": return new double[]{124,108,95,78,50,85};
            default:
                switch (familyFor(id)) {
                    case "SHOTGUN": return new double[]{132,52,38,68,42,88};
                    case "SMG": return new double[]{136,116,92,74,46,88};
                    case "SNIPER_DMR": return new double[]{108,96,88,78,58,78};
                    case "PISTOL": return new double[]{118,106,90,72,48,84};
                    default: return new double[]{122,108,96,84,52,82};
                }
        }
    }
    public static JSONObject describe(String weaponId) {
        JSONObject o = new JSONObject();
        try { o.put("weaponId", weaponId); o.put("family", familyFor(weaponId)); } catch (Exception ignored) {}
        return o;
    }
}
