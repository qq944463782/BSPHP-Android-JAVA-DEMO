package com.bsphp.android.login.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class BsphpApiResult {
    public final Object data;
    public final Integer code;

    public BsphpApiResult(Object data, Integer code) {
        this.data = data;
        this.code = code;
    }

    public String message() {
        if (data == null) {
            return "";
        }
        if (data instanceof String s) {
            return s;
        }
        if (data instanceof JsonElement je) {
            if (je.isJsonPrimitive()) {
                JsonPrimitive p = je.getAsJsonPrimitive();
                if (p.isString()) {
                    return p.getAsString();
                }
            }
            if (je.isJsonArray()) {
                StringBuilder sb = new StringBuilder();
                JsonArray arr = je.getAsJsonArray();
                for (int i = 0; i < arr.size(); i++) {
                    if (i > 0) {
                        sb.append('\n');
                    }
                    sb.append(arr.get(i));
                }
                return sb.toString();
            }
            return je.toString();
        }
        return String.valueOf(data);
    }
}
