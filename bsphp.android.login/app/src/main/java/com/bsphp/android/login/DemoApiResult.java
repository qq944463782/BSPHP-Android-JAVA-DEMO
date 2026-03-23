package com.bsphp.android.login;

public final class DemoApiResult {
    public final Integer code;
    public final String message;

    public DemoApiResult(Integer code, String message) {
        this.code = code;
        this.message = message != null ? message : "";
    }
}
