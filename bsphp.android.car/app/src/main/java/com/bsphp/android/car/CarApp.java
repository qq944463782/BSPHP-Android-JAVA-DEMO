package com.bsphp.android.car;

import android.app.Application;

import com.bsphp.android.car.api.CardBsphpClient;

public class CarApp extends Application {

    public CardBsphpClient client;
    /** 与 iOS 演示一致，两 Tab 共用公告文案 */
    public volatile String noticeMessage = "加载中...";

    @Override
    public void onCreate() {
        super.onCreate();
        client =
                new CardBsphpClient(
                        this,
                        CardConfig.URL,
                        CardConfig.MUTUAL_KEY,
                        CardConfig.SERVER_PRIVATE_KEY,
                        CardConfig.CLIENT_PUBLIC_KEY);
    }
}
