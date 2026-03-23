package com.bsphp.android.car;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

public final class SaleWebUtil {

    private SaleWebUtil() {}

    public static void open(Context ctx, String url) {
        if (url == null || url.isEmpty()) {
            return;
        }
        try {
            ctx.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception ignored) {
        }
    }

    public static String renewUrlForUser(String renewUrlBase, String user) {
        if (user == null) {
            user = "";
        }
        String t = user.trim();
        if (t.isEmpty()) {
            return renewUrlBase;
        }
        String sep = renewUrlBase.contains("?") ? "&" : "?";
        return renewUrlBase + sep + "user=" + Uri.encode(t);
    }
}
