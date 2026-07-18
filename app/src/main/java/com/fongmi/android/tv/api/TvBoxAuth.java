package com.fongmi.android.tv.api;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import com.fongmi.android.tv.App;
import com.github.catvod.net.OkHttp;
import org.json.JSONObject;
import java.util.UUID;
import okhttp3.Response;

public class TvBoxAuth {
    private static final String TAG = "TvBoxAuth";
    private static final String PREFS_NAME = "tvbox_auth";
    private static final String SERVER_BASE = "http://43.134.21.225:8644";
    private static TvBoxAuth INSTANCE;
    private String deviceId, province, isp, reason;
    private boolean hasAccess;

    public static TvBoxAuth get() {
        if (INSTANCE == null) INSTANCE = new TvBoxAuth();
        return INSTANCE;
    }

    private SharedPreferences getPrefs() {
        return App.get().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getDeviceId() {
        if (deviceId != null) return deviceId;
        deviceId = getPrefs().getString("device_id", "");
        if (TextUtils.isEmpty(deviceId)) {
            try { deviceId = Settings.Secure.getString(App.get().getContentResolver(), Settings.Secure.ANDROID_ID); }
            catch (Exception e) { deviceId = UUID.randomUUID().toString().replace("-", "").substring(0, 16); }
            getPrefs().edit().putString("device_id", deviceId).apply();
        }
        return deviceId;
    }

    public boolean initSync() {
        try {
            String url = SERVER_BASE + "/api/init?device_id=" + getDeviceId() + "&model=" + Build.MODEL;
            String resp = OkHttp.string(url);
            JSONObject j = new JSONObject(resp);
            province = j.optString("province", "");
            isp = j.optString("isp", "");
            JSONObject a = j.optJSONObject("access");
            if (a == null) return true;
            hasAccess = a.optBoolean("has_access", false);
            reason = a.optString("reason", "");
            return hasAccess || "可试用".equals(reason);
        } catch (Exception e) { Log.e(TAG, "init failed", e); return true; }
    }

    public String getConfigUrl() { return SERVER_BASE + "/api/config?device_id=" + getDeviceId(); }
    public String getProvince() { return province != null ? province : ""; }
    public String getISP() { return isp != null ? isp : ""; }
    public boolean hasAccess() { return hasAccess; }
    public String getReason() { return reason != null ? reason : ""; }
    public String getPayUrl() { return SERVER_BASE + "/pay.html?device_id=" + getDeviceId(); }

    public String activate(String code) {
        try {
            JSONObject body = new JSONObject();
            body.put("device_id", getDeviceId());
            body.put("code", code);
            okhttp3.Request req = new okhttp3.Request.Builder()
                .url(SERVER_BASE + "/api/activate")
                .post(okhttp3.RequestBody.create(body.toString(), okhttp3.MediaType.parse("application/json")))
                .build();
            Response resp = OkHttp.newCall(req).execute();
            JSONObject r = new JSONObject(resp.body().string());
            if (r.optBoolean("success")) { hasAccess = true; return r.optString("msg", "激活成功"); }
            else { return r.optString("msg", "激活失败"); }
        } catch (Exception e) { return "网络错误"; }
    }
}
