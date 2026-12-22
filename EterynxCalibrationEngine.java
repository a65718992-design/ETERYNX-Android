package com.eterynx.app;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Native calibration math adapted from the supplied weapon-feedback engine. */
public final class EterynxCalibrationEngine {
    private EterynxCalibrationEngine() {}
    private static final String[] IDS = {"DESERT_EAGLE", "M1887", "WOODPECKER", "MP40", "UMP"};
    private static final double[] WEIGHTS = {.72, .90, .76, 1.00, .86};
    private static double clamp(double n, double lo, double hi) { return Math.max(lo, Math.min(hi, n)); }
    private static double round1(double n) { return Math.round(n * 10.0) / 10.0; }

    public static JSONObject calibrate(String weaponId, JSONObject input) throws JSONException {
        int wi = -1;
        for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(weaponId)) wi = i;
        if (wi < 0) throw new JSONException("Unknown weapon profile");
        int shots = input.getInt("shots"), heads = input.getInt("heads");
        int over = input.getInt("over"), under = input.getInt("under");
        int shake = input.getInt("shake"), tracking = input.getInt("tracking");
        if (shots < 1 || heads < 0 || heads > shots || over < 0 || under < 0 || over + under > shots || shake < 0 || shake > 10 || tracking < 0 || tracking > 10)
            throw new JSONException("Invalid practice feedback");
        JSONArray old = input.getJSONArray("values");
        if (old.length() != 6) throw new JSONException("Six sensitivity values are required");
        for (int i = 0; i < old.length(); i++) {
            double v = old.getDouble(i);
            if (Double.isNaN(v) || Double.isInfinite(v) || v < 0 || v > 200)
                throw new JSONException("Sensitivity values must be between 0 and 200");
        }
        double overRate = (double) over / shots, underRate = (double) under / shots;
        double rate = (double) heads / shots * 100.0;
        double shakeAdjust = shake >= 3 ? -(shake - 2) * .40 : 0;
        double trackingAdjust = tracking >= 6 && overRate <= .25 ? (tracking - 5) * .35 : 0;
        double damp = rate >= 60 ? .5 : 1;
        double step = clamp((-(overRate - underRate) * 8 * WEIGHTS[wi] + shakeAdjust + trackingAdjust) * damp, -6, 6);
        double[] multipliers = {1, .85, .70, .60, .45};
        JSONArray next = new JSONArray();
        for (int i = 0; i < 6; i++) {
            double value = old.getDouble(i);
            if (i < 5) value = clamp(value + step * multipliers[i], 0, 200);
            else if (wi == 1 && tracking >= 6) value = clamp(value + clamp(step * .5, -3, 3), 0, 200);
            next.put(round1(value));
        }
        String note = "Aim feedback is balanced; keep the same setup and repeat the test.";
        if (overRate > underRate + .12) note = "Overshooting is dominant: a small sensitivity reduction was applied.";
        else if (underRate > overRate + .12) note = "Undershooting is dominant: a small sensitivity increase was applied.";
        if (shake >= 5) note += " Focus on a steadier drag.";
        else if (tracking >= 6) note += " Practise tracking moving targets.";
        JSONObject result = new JSONObject();
        result.put("values", next);
        result.put("step", round1(step));
        result.put("rate", round1(rate));
        result.put("note", note);
        result.put("engine", "ETERYNX native practice-feedback calibration");
        result.put("deviceBased", false);
        result.put("disclaimer", "Practice-based recommendation only; not a guaranteed headshot setting.");
        return result;
    }
}
