package com.bsphp.android.car.api;

import android.content.Context;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import com.bsphp.android.car.MachineCodeUtil;

/**
 * 卡模式 AppEn（.ic）客户端，行为对齐 iOS {@code bsphp.app.demo.card} / Mac {@code bsphp.mac.demo.card}。
 */
public final class CardBsphpClient {

    private static final SimpleDateFormat DATE_FMT =
            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
    private static final SimpleDateFormat DATE_HASH_FMT =
            new SimpleDateFormat("yyyy-MM-dd#HH:mm:ss", Locale.US);

    private final Context appContext;
    private final String url;
    private final String mutualKey;
    private final String serverPrivateKey;
    private final String clientPublicKey;

    private volatile String bsPhpSeSsL = "";

    public CardBsphpClient(
            Context ctx,
            String url,
            String mutualKey,
            String serverPrivateKey,
            String clientPublicKey) {
        this.appContext = ctx.getApplicationContext();
        this.url = url;
        this.mutualKey = mutualKey;
        this.serverPrivateKey = serverPrivateKey;
        this.clientPublicKey = clientPublicKey;
    }

    public String getBsPhpSeSsL() {
        return bsPhpSeSsL;
    }

    public String machineCode() {
        return MachineCodeUtil.getMachineCode(appContext);
    }

    public void bootstrap() throws Exception {
        if (!connect()) {
            throw new IllegalStateException("连接失败");
        }
        if (!getSeSsL()) {
            throw new IllegalStateException("获取 BSphpSeSsL 失败");
        }
    }

    public boolean connect() throws Exception {
        JsonObject r = send("internet.in", Map.of());
        if (r == null) {
            return false;
        }
        return "1".equals(stringData(r.get("data")));
    }

    public boolean getSeSsL() throws Exception {
        JsonObject r = send("BSphpSeSsL.in", Map.of());
        if (r == null) {
            return false;
        }
        String data = stringData(r.get("data"));
        if (data == null || data.isEmpty()) {
            return false;
        }
        bsPhpSeSsL = data;
        return true;
    }

    public BsphpApiResult logout() throws Exception {
        JsonObject r = send("cancellation.ic", Map.of());
        BsphpApiResult res = toResult(r);
        bsPhpSeSsL = "";
        getSeSsL();
        return res;
    }

    public BsphpApiResult addCardFeatures(String carid, String key, String maxoror) throws Exception {
        return apiResult(
                "AddCardFeatures.key.ic",
                Map.of("carid", carid, "key", key, "maxoror", maxoror));
    }

    public BsphpApiResult rechargeCard(String icid, String ka, String pwd) throws Exception {
        return apiResult("chong.ic", Map.of("icid", icid, "ka", ka, "pwd", pwd));
    }

    public BsphpApiResult getNotice() throws Exception {
        return apiResult("gg.in", Map.of());
    }

    public BsphpApiResult getVersion() throws Exception {
        return apiResult("v.in", Map.of());
    }

    public BsphpApiResult getDateIC() throws Exception {
        return apiResult("getdate.ic", Map.of());
    }

    public BsphpApiResult getLoginInfo() throws Exception {
        return apiResult("getlkinfo.ic", Map.of());
    }

    public BsphpApiResult heartbeat() throws Exception {
        return apiResult("timeout.ic", Map.of());
    }

    public BsphpApiResult getServerDate() throws Exception {
        return apiResult("date.in", Map.of());
    }

    public BsphpApiResult getSoftInfo() throws Exception {
        return apiResult("miao.in", Map.of());
    }

    public BsphpApiResult getPresetURL() throws Exception {
        return apiResult("url.in", Map.of());
    }

    public BsphpApiResult getWebURL() throws Exception {
        return apiResult("weburl.in", Map.of());
    }

    public BsphpApiResult getAppCustom(String info) throws Exception {
        return apiResult("appcustom.in", Map.of("info", info));
    }

    public BsphpApiResult getGlobalInfo() throws Exception {
        return apiResult("globalinfo.in", Map.of());
    }

    public BsphpApiResult getLogicA() throws Exception {
        return apiResult("logica.in", Map.of());
    }

    public BsphpApiResult getLogicB() throws Exception {
        return apiResult("logicb.in", Map.of());
    }

    public BsphpApiResult queryCard(String cardid) throws Exception {
        return apiResult("socard.in", Map.of("cardid", cardid));
    }

    public BsphpApiResult getCardInfo(String icCarid, String icPwd, String info) throws Exception {
        return apiResult(
                "getinfo.ic",
                Map.of("ic_carid", icCarid, "ic_pwd", icPwd != null ? icPwd : "", "info", info));
    }

    public BsphpApiResult bindCard(String key, String icid, String icpwd) throws Exception {
        return apiResult("setcaron.ic", Map.of("key", key, "icid", icid, "icpwd", icpwd != null ? icpwd : ""));
    }

    public BsphpApiResult unbindCard(String icid, String icpwd) throws Exception {
        return apiResult("setcarnot.ic", Map.of("icid", icid, "icpwd", icpwd != null ? icpwd : ""));
    }

    public BsphpApiResult loginIC(String icid, String icpwd, String key, String maxoror) throws Exception {
        String k = key != null && !key.isEmpty() ? key : machineCode();
        String m = maxoror != null && !maxoror.isEmpty() ? maxoror : k;
        Map<String, String> p = new LinkedHashMap<>();
        p.put("icid", icid);
        p.put("icpwd", icpwd != null ? icpwd : "");
        p.put("key", k);
        p.put("maxoror", m);
        JsonObject r = send("login.ic", p);
        if (r == null) {
            return new BsphpApiResult("系统错误，登录失败！", null);
        }
        Integer code = intOrNull(r.get("code"));
        if (code != null && (code == 1011 || code == 9908 || code == 1081)) {
            String ssl = stringData(r.get("SeSsL"));
            if (ssl != null && !ssl.isEmpty()) {
                bsPhpSeSsL = ssl;
            }
        }
        return new BsphpApiResult(extractData(r.get("data")), code);
    }

    private BsphpApiResult apiResult(String api, Map<String, String> params) throws Exception {
        JsonObject r = send(api, params);
        if (r == null) {
            return new BsphpApiResult(null, null);
        }
        return toResult(r);
    }

    private static BsphpApiResult toResult(JsonObject r) {
        if (r == null) {
            return new BsphpApiResult(null, null);
        }
        return new BsphpApiResult(extractData(r.get("data")), intOrNull(r.get("code")));
    }

    private static Object extractData(JsonElement el) {
        if (el == null || el.isJsonNull()) {
            return null;
        }
        return gsonData(el);
    }

    private static Object gsonData(JsonElement el) {
        if (el.isJsonPrimitive()) {
            JsonPrimitive p = el.getAsJsonPrimitive();
            if (p.isString()) {
                return p.getAsString();
            }
            if (p.isNumber()) {
                return p.getAsNumber();
            }
            if (p.isBoolean()) {
                return p.getAsBoolean();
            }
        }
        return el;
    }

    private static Integer intOrNull(JsonElement el) {
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) {
            return null;
        }
        try {
            return el.getAsInt();
        } catch (Exception e) {
            return null;
        }
    }

    private static String stringData(JsonElement el) {
        if (el == null || el.isJsonNull()) {
            return null;
        }
        if (el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) {
            return el.getAsString();
        }
        return el.toString();
    }

    private JsonObject send(String api, Map<String, String> params) throws Exception {
        String appsafecode;
        synchronized (DATE_FMT) {
            appsafecode = BsphpCrypto.md5Hex(DATE_FMT.format(new Date()));
        }
        Map<String, String> param = new LinkedHashMap<>();
        param.put("api", api);
        param.put("BSphpSeSsL", bsPhpSeSsL);
        synchronized (DATE_HASH_FMT) {
            param.put("date", DATE_HASH_FMT.format(new Date()));
        }
        param.put("md5", "");
        param.put("mutualkey", mutualKey);
        param.put("appsafecode", appsafecode);
        param.putAll(params);

        StringBuilder dataStr = new StringBuilder();
        for (Map.Entry<String, String> e : param.entrySet()) {
            if (dataStr.length() > 0) {
                dataStr.append('&');
            }
            String encVal = URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8);
            dataStr.append(e.getKey()).append('=').append(encVal);
        }

        String aesKeyFull = BsphpCrypto.md5Hex(serverPrivateKey + appsafecode);
        String aesKey = aesKeyFull.length() >= 16 ? aesKeyFull.substring(0, 16) : aesKeyFull;

        String encryptedB64 = BsphpCrypto.aes128CbcEncryptBase64(dataStr.toString(), aesKey);
        String sigMd5 = BsphpCrypto.md5Hex(encryptedB64);
        String signatureContent = "0|AES-128-CBC|" + aesKey + "|" + sigMd5 + "|json";
        String rsaB64 = BsphpCrypto.rsaEncryptPkcs1Base64(signatureContent, clientPublicKey);

        String payload = encryptedB64 + "|" + rsaB64;
        String encoded = BsphpCrypto.percentEncodePayload(payload);
        String body = "parameter=" + encoded;

        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(20_000);
        conn.setReadTimeout(60_000);
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }

        int code = conn.getResponseCode();
        if (code != 200) {
            return null;
        }
        StringBuilder text = new StringBuilder();
        try (BufferedReader br =
                     new BufferedReader(
                             new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                text.append(line);
            }
        } finally {
            conn.disconnect();
        }
        if (text.length() == 0) {
            return null;
        }

        String raw;
        try {
            raw = URLDecoder.decode(text.toString(), StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            raw = text.toString();
        }

        String[] parts = raw.split("\\|", -1);
        if (parts.length < 3) {
            return null;
        }
        String respEncB64 = parts[1].trim();
        String respRsaB64 = parts[2].trim();

        String sigDecrypted = BsphpCrypto.rsaDecryptPkcs1Base64(respRsaB64, serverPrivateKey);
        String[] sigParts = sigDecrypted.split("\\|");
        if (sigParts.length < 4) {
            return null;
        }
        String respAesKeyFull = sigParts[2];
        String respAesKey =
                respAesKeyFull.length() >= 16 ? respAesKeyFull.substring(0, 16) : respAesKeyFull;

        String decrypted = BsphpCrypto.aes128CbcDecryptBase64ToString(respEncB64, respAesKey);

        JsonObject root = JsonParser.parseString(decrypted).getAsJsonObject();
        if (!root.has("response")) {
            return null;
        }
        JsonObject response = root.getAsJsonObject("response");

        String respSafe = stringData(response.get("appsafecode"));
        if (respSafe != null && !respSafe.equals(appsafecode)) {
            JsonObject copy = response.deepCopy();
            copy.addProperty("data", "appsafecode 安全参数验证不通过");
            return copy;
        }
        return response;
    }
}
