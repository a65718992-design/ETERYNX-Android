package com.eterynx.app;

import org.json.JSONArray;
import org.json.JSONObject;

/** Dedicated headshot profile engine. Device signals only make tiny, explainable starting-point adjustments. */
public final class HeadshotSensitivityEngine {
    private HeadshotSensitivityEngine() {}
    private static double clamp(double x, double lo, double hi) { return Math.max(lo, Math.min(hi, x)); }
    private static double round(double x) { return Math.round(x * 10.0) / 10.0; }

    public static JSONObject generate(String weaponId, String mode, String range, JSONObject device) throws Exception {
        String family = WeaponProfileEngine.familyFor(weaponId);
        double[] base = WeaponProfileEngine.base(weaponId);
        double[] offsets = ModeRangeEngine.offsets(mode, range, family);
        JSONObject deviceAdjustment = DeviceCalibrationEngine.startingPointAdjustment(device);
        double deviceOffset = deviceAdjustment.optDouble("offset", 0);
        String deviceBasis = deviceAdjustment.optString("basis", "No device multiplier: required signal unavailable or intentionally not inferred.");
        JSONArray values = new JSONArray();
        for (int i=0;i<6;i++) {
            double v = base[i] + offsets[i];
            if (i==0 || i==1) v += deviceOffset;
            values.put(round(clamp(v, 0, 200)));
        }
        JSONObject out = new JSONObject();
        out.put("values", values); out.put("weaponId", weaponId); out.put("weaponFamily", family);
        out.put("mode", ModeRangeEngine.normalizeMode(mode)); out.put("range", ModeRangeEngine.normalizeRange(range));
        out.put("engine", "ETERYNX Headshot Sensitivity Engine v2");
        out.put("deviceBasis", deviceBasis);
        out.put("disclaimer", "Starting estimate only. Android cannot report actual Free Fire headshot outcomes, touch feel, HUD layout or in-game sensitivity state.");
        return out;
    }

    public static JSONObject calibrate(JSONObject input) throws Exception {
        JSONArray old = input.getJSONArray("values");
        if (old.length()!=6) throw new IllegalArgumentException("Six sensitivity values are required.");
        int shots=input.getInt("shots"), heads=input.getInt("heads"), over=input.getInt("over"), under=input.getInt("under"), shake=input.getInt("shake"), tracking=input.getInt("tracking");
        if(shots<1||shots>10000||heads<0||heads>shots||over<0||under<0||over+under>shots||shake<0||shake>10||tracking<0||tracking>10) throw new IllegalArgumentException("Practice feedback values are outside the allowed range.");
        String family=input.optString("family","AR");
        double weight="SHOTGUN".equals(family)?.72:"SNIPER_DMR".equals(family)?.58:"PISTOL".equals(family)?.66:"SMG".equals(family)?.82:.70;
        double overRate=(double)over/shots, underRate=(double)under/shots, hsRate=(double)heads/shots;
        double direction=(underRate-overRate)*7.0*weight;
        double stability=shake>=3?-(shake-2)*.30:0;
        double trackingAdj=tracking>=6&&overRate<.25?(tracking-5)*.20:0;
        double confidence=Math.min(1.0, shots/30.0);
        double step=clamp((direction+stability+trackingAdj)*confidence,-4,4);
        double[] mult={1,.85,.68,.52,.35,.25}; JSONArray next=new JSONArray();
        for(int i=0;i<6;i++) next.put(round(clamp(old.getDouble(i)+step*mult[i],0,200)));
        JSONObject out=new JSONObject(); out.put("values",next); out.put("step",round(step)); out.put("rate",round(hsRate*100));
        out.put("confidence",round(confidence*100));
        String note="Feedback is balanced. Keep the same mode, range, weapon and practice setup for the next test.";
        if(overRate>underRate+.08) note="Overshoot is higher: a small reduction was applied. Repeat the same test before making another change.";
        else if(underRate>overRate+.08) note="Undershoot is higher: a small increase was applied. Repeat the same test before making another change.";
        if(shake>=6) note += " High shake reported: prioritise controlled drag and stable touch.";
        out.put("note",note); out.put("engine","ETERYNX Headshot Feedback Calibration v2");
        out.put("disclaimer","Manual practice-feedback calibration only; no live game data or guaranteed headshots.");
        return out;
    }

}
