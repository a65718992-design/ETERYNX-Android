package com.eterynx.app;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import android.view.Window;
import android.graphics.Color;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView web;
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setStatusBarColor(Color.rgb(16,11,29));
        w.setNavigationBarColor(Color.rgb(16,11,29));
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(16,11,29));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(false);
        s.setAllowFileAccessFromFileURLs(false);
        s.setAllowUniversalAccessFromFileURLs(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setMediaPlaybackRequiresUserGesture(true);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setSupportMultipleWindows(false);
        web.addJavascriptInterface(new EterynxBridge(), "EterynxNative");
        web.setWebViewClient(new WebViewClient() {
            private boolean isBundledAsset(String url) {
                // This app has one trusted document. Exact matching avoids path-prefix and
                // encoded traversal ambiguities while keeping the native bridge local-only.
                return "file:///android_asset/index.html".equals(url);
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !isBundledAsset(request.getUrl().toString());
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return !isBundledAsset(url);
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (isBundledAsset(url)) return null;
                // Block remote/file-external subresources too; addJavascriptInterface is visible to frames.
                return new WebResourceResponse("text/plain", "UTF-8", 403,
                        "Blocked by ETERYNX local-content policy",
                        java.util.Collections.<String, String>emptyMap(),
                        new ByteArrayInputStream("Blocked".getBytes(StandardCharsets.UTF_8)));
            }
        });
        web.setWebChromeClient(new WebChromeClient());
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }
    public final class EterynxBridge {
        @JavascriptInterface public String getDeviceProfile() {
            return DeviceProfileReader.read(MainActivity.this).toString();
        }
        @JavascriptInterface public String calibrate(String weaponId, String feedbackJson) {
            try { return EterynxCalibrationEngine.calibrate(weaponId, new JSONObject(feedbackJson)).toString(); }
            catch (Exception e) { JSONObject err = new JSONObject(); try { err.put("error", e.getMessage() == null ? "Calibration failed" : e.getMessage()); } catch (Exception ignored) {} return err.toString(); }
        }
        @JavascriptInterface public String generateHeadshotProfile(String weaponId, String mode, String range) {
            try { return HeadshotSensitivityEngine.generate(weaponId, mode, range, DeviceProfileReader.read(MainActivity.this)).toString(); }
            catch (Exception e) { JSONObject err = new JSONObject(); try { err.put("error", e.getMessage() == null ? "Profile generation failed" : e.getMessage()); } catch (Exception ignored) {} return err.toString(); }
        }
        @JavascriptInterface public String calibrateHeadshot(String feedbackJson) {
            try { return HeadshotSensitivityEngine.calibrate(new JSONObject(feedbackJson)).toString(); }
            catch (Exception e) { JSONObject err = new JSONObject(); try { err.put("error", e.getMessage() == null ? "Headshot calibration failed" : e.getMessage()); } catch (Exception ignored) {} return err.toString(); }
        }
    }
    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
