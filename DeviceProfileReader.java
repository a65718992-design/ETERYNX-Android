package com.eterynx.app;

import android.app.Activity;
import android.app.ActivityManager;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;
import org.json.JSONArray;
import org.json.JSONObject;

/** Reads only values exposed by Android APIs. Missing or restricted values remain unavailable. */
public final class DeviceProfileReader {
    private DeviceProfileReader() {}

    public static JSONObject read(Activity activity) {
        JSONObject out = new JSONObject();
        put(out, "manufacturer", Build.MANUFACTURER, "Android Build API");
        put(out, "brand", Build.BRAND, "Android Build API");
        put(out, "model", Build.MODEL, "Android Build API");
        put(out, "device", Build.DEVICE, "Android Build API");
        put(out, "androidVersion", Build.VERSION.RELEASE, "Android Build API");
        put(out, "apiLevel", String.valueOf(Build.VERSION.SDK_INT), "Android Build API");

        try {
            DisplayMetrics metrics = new DisplayMetrics();
            WindowManager wm = (WindowManager) activity.getSystemService(Activity.WINDOW_SERVICE);
            Display display = wm != null ? wm.getDefaultDisplay() : null;
            if (display != null) {
                display.getRealMetrics(metrics);
                put(out, "resolution", metrics.widthPixels + " × " + metrics.heightPixels + " px", "DisplayMetrics");
                put(out, "densityDpi", String.valueOf(metrics.densityDpi) + " dpi", "DisplayMetrics");
                float refresh = display.getRefreshRate();
                if (refresh > 0 && !Float.isNaN(refresh) && !Float.isInfinite(refresh))
                    put(out, "refreshRate", String.format(java.util.Locale.US, "%.2f Hz (reported)", refresh), "Display API");
                else unavailable(out, "refreshRate");
                float maxRefresh = refresh;
                try {
                    Display.Mode[] modes = display.getSupportedModes();
                    if (modes != null) for (Display.Mode mode : modes) {
                        float hz = mode.getRefreshRate();
                        if (hz > maxRefresh && !Float.isNaN(hz) && !Float.isInfinite(hz)) maxRefresh = hz;
                    }
                } catch (Exception ignored) { }
                if (maxRefresh > 0) put(out, "maxRefreshRate", String.format(java.util.Locale.US, "%.2f Hz (supported mode)", maxRefresh), "Display.getSupportedModes");
                else unavailable(out, "maxRefreshRate");
            } else {
                unavailable(out, "resolution"); unavailable(out, "densityDpi"); unavailable(out, "refreshRate"); unavailable(out, "maxRefreshRate");
            }
        } catch (Exception ignored) {
            unavailable(out, "resolution"); unavailable(out, "densityDpi"); unavailable(out, "refreshRate"); unavailable(out, "maxRefreshRate");
        }

        try {
            ActivityManager am = (ActivityManager) activity.getSystemService(Activity.ACTIVITY_SERVICE);
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            if (am != null) {
                am.getMemoryInfo(mi);
                if (mi.totalMem > 0) put(out, "totalRam", String.format(java.util.Locale.US, "%.2f GB (OS-reported)", mi.totalMem / 1073741824.0), "ActivityManager.MemoryInfo");
                else unavailable(out, "totalRam");
                put(out, "availableRam", String.format(java.util.Locale.US, "%.2f GB (OS-reported)", mi.availMem / 1073741824.0), "ActivityManager.MemoryInfo");
            } else { unavailable(out, "totalRam"); unavailable(out, "availableRam"); }
        } catch (Exception ignored) { unavailable(out, "totalRam"); unavailable(out, "availableRam"); }

        try {
            String[] abis = Build.SUPPORTED_ABIS;
            JSONArray arr = new JSONArray();
            if (abis != null) for (String abi : abis) if (abi != null && !abi.trim().isEmpty()) arr.put(abi);
            put(out, "supportedAbis", arr.length() > 0 ? arr.join(", ") : null, "Android Build API");
        } catch (Exception ignored) { unavailable(out, "supportedAbis"); }
        put(out, "cpuCores", String.valueOf(Runtime.getRuntime().availableProcessors()), "Runtime API (available processors)");
        unavailable(out, "chipset");
        unavailable(out, "gpu");
        unavailable(out, "touchSamplingRate");
        unavailable(out, "inGameFps");
        put(out, "detectionPolicy", "API-reported only; no inferred hardware values", "ETERYNX");
        return out;
    }

    private static void put(JSONObject o, String key, String value, String source) {
        try {
            if (value == null || value.trim().isEmpty() || "unknown".equalsIgnoreCase(value.trim())
                    || "n/a".equalsIgnoreCase(value.trim()) || "null".equalsIgnoreCase(value.trim())) { unavailable(o, key); return; }
            JSONObject item = new JSONObject(); item.put("value", value); item.put("status", "REPORTED"); item.put("source", source); o.put(key, item);
        } catch (Exception ignored) { }
    }
    private static void unavailable(JSONObject o, String key) {
        try { JSONObject item = new JSONObject(); item.put("value", "Not Available"); item.put("status", "UNAVAILABLE"); item.put("source", "Not exposed by available Android API"); o.put(key, item); } catch (Exception ignored) { }
    }
}
