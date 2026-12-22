package com.eterynx.app;

import org.json.JSONObject;

/** Device-signal adapter. It never treats Android density as game DPI or guesses missing hardware values. */
public final class DeviceCalibrationEngine {
    private DeviceCalibrationEngine() {}
    public static JSONObject startingPointAdjustment(JSONObject device) {
        JSONObject out = new JSONObject();
        double offset = 0;
        String basis = "No device adjustment: active refresh rate unavailable or not in a supported band.";
        try {
            JSONObject item = device == null ? null : device.optJSONObject("refreshRate");
            if (item != null && "REPORTED".equals(item.optString("status"))) {
                String raw = item.optString("value", "").replaceAll("[^0-9.]", "");
                if (!raw.isEmpty()) {
                    double hz = Double.parseDouble(raw);
                    if (hz >= 119) { offset = 1; basis = "Reported active refresh rate >=119 Hz; +1 to General/Red Dot starting values only."; }
                    else if (hz >= 89) { offset = .5; basis = "Reported active refresh rate 90–118 Hz; +0.5 to General/Red Dot starting values only."; }
                    else basis = "Reported active refresh rate below 90 Hz; no sensitivity offset applied.";
                }
            }
        } catch (Exception ignored) { }
        try { out.put("offset", offset); out.put("basis", basis); } catch (Exception ignored) { }
        return out;
    }
}
