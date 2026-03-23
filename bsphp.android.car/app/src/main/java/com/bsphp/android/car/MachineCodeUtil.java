package com.bsphp.android.car;

import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;

import java.util.Locale;
import java.util.UUID;

/** 本机特征码：ANDROID_ID 或持久化 UUID，供 login.ic key/maxoror。 */
public final class MachineCodeUtil {

    private static final String PREFS = "bsphp_car_mc";
    private static final String KEY = "machine_code";

    private MachineCodeUtil() {}

    public static String getMachineCode(Context ctx) {
        try {
            String androidId =
                    Settings.Secure.getString(ctx.getContentResolver(), Settings.Secure.ANDROID_ID);
            if (androidId != null
                    && !androidId.isEmpty()
                    && !"9774d56d682e549c".equals(androidId)) {
                return androidId;
            }
        } catch (Exception ignored) {
        }
        SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String cached = sp.getString(KEY, null);
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }
        String u = UUID.randomUUID().toString().replace("-", "").toLowerCase(Locale.ROOT);
        sp.edit().putString(KEY, u).apply();
        return u;
    }
}
