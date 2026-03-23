package com.bsphp.android.login.api;

import android.content.Context;

import com.bsphp.android.login.MachineCodeUtil;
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

/** 用户模式 .lg，对齐 iOS {@code bsphp.app.demo.user} 的 {@code BSPHPClient}。 */
public final class UserBsphpClient {

    private static final SimpleDateFormat DATE_FMT =
            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
    private static final SimpleDateFormat DATE_HASH_FMT =
            new SimpleDateFormat("yyyy-MM-dd#HH:mm:ss", Locale.US);

    private final Context appContext;
    private final String url;
    private final String mutualKey;
    private final String serverPrivateKey;
    private final String clientPublicKey;
    private final String codeUrlPrefix;

    private volatile String bsPhpSeSsL = "";

    public UserBsphpClient(
            Context ctx,
            String url,
            String mutualKey,
            String serverPrivateKey,
            String clientPublicKey,
            String codeUrlPrefix) {
        this.appContext = ctx.getApplicationContext();
        this.url = url;
        this.mutualKey = mutualKey;
        this.serverPrivateKey = serverPrivateKey;
        this.clientPublicKey = clientPublicKey;
        this.codeUrlPrefix = codeUrlPrefix != null ? codeUrlPrefix : "";
    }

    public String codeImageURL() {
        return codeUrlPrefix.isEmpty() ? "" : codeUrlPrefix + bsPhpSeSsL;
    }

    public String machineCode() {
        return MachineCodeUtil.getMachineCode(appContext);
    }

    public boolean connect() throws Exception {
        JsonObject r = send("internet.in", Map.of());
        return r != null && "1".equals(stringData(r.get("data")));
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

    public void bootstrap() throws Exception {
        if (!connect()) {
            throw new IllegalStateException("连接失败");
        }
        if (!getSeSsL()) {
            throw new IllegalStateException("获取 BSphpSeSsL 失败");
        }
    }

    public BsphpApiResult logout() throws Exception {
        JsonObject r = send("cancellation.lg", Map.of());
        BsphpApiResult res = toResult(r);
        bsPhpSeSsL = "";
        getSeSsL();
        return res;
    }

    public BsphpApiResult getNotice() throws Exception {
        return apiResult("gg.in", Map.of());
    }

    public BsphpApiResult getVersion() throws Exception {
        return apiResult("v.in", Map.of());
    }

    public BsphpApiResult getSoftInfo() throws Exception {
        return apiResult("miao.in", Map.of());
    }

    public BsphpApiResult getServerDate() throws Exception {
        return apiResult("date.in", Map.of());
    }

    public BsphpApiResult getPresetURL() throws Exception {
        return apiResult("url.in", Map.of());
    }

    public BsphpApiResult getWebURL() throws Exception {
        return apiResult("weburl.in", Map.of());
    }

    public BsphpApiResult getGlobalInfo() throws Exception {
        return apiResult("globalinfo.in", Map.of());
    }

    public BsphpApiResult getCodeEnabled(String type) throws Exception {
        Map<String, String> p = new LinkedHashMap<>();
        if (type != null && !type.isEmpty()) {
            p.put("type", type);
        }
        return apiResult("getsetimag.in", p);
    }

    public BsphpApiResult getEndTime() throws Exception {
        return apiResult("vipdate.lg", Map.of());
    }

    public BsphpApiResult getUserInfo(String info) throws Exception {
        Map<String, String> p = new LinkedHashMap<>();
        if (info != null && !info.isEmpty()) {
            p.put("info", info);
        }
        return apiResult("getuserinfo.lg", p);
    }

    public BsphpApiResult perfectUserInfo(Map<String, String> params) throws Exception {
        return apiResult("Perfect.lg", params);
    }

    public BsphpApiResult login(String user, String password, String coode) throws Exception {
        String mc = machineCode();
        Map<String, String> p = new LinkedHashMap<>();
        p.put("user", user);
        p.put("pwd", password);
        p.put("coode", coode != null ? coode : "");
        p.put("key", mc);
        p.put("maxoror", mc);
        JsonObject r = send("login.lg", p);
        if (r == null) {
            return new BsphpApiResult("系统错误，登录失败！", null);
        }
        Integer code = intOrNull(r.get("code"));
        if (code != null && (code == 1011 || code == 9908)) {
            String ssl = stringData(r.get("SeSsL"));
            if (ssl != null && !ssl.isEmpty()) {
                bsPhpSeSsL = ssl;
            }
        }
        return new BsphpApiResult(extractData(r.get("data")), code);
    }

    public BsphpApiResult loginSms(
            String mobile, String area, String smsCode, String key, String maxoror, String coode)
            throws Exception {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("mobile", mobile);
        p.put("area", area);
        p.put("sms_code", smsCode);
        p.put("key", key);
        p.put("maxoror", maxoror);
        p.put("coode", coode != null ? coode : "");
        JsonObject r = send("login_sms.lg", p);
        if (r == null) {
            return new BsphpApiResult("系统错误，短信验证码登录失败！", null);
        }
        Integer code = intOrNull(r.get("code"));
        if (code != null && (code == 1011 || code == 9908)) {
            String ssl = stringData(r.get("SeSsL"));
            if (ssl != null && !ssl.isEmpty()) {
                bsPhpSeSsL = ssl;
            }
        }
        return new BsphpApiResult(extractData(r.get("data")), code);
    }

    /** 与 Swift 一致：不写入 SeSsL。 */
    public BsphpApiResult loginEmail(
            String email, String emailCode, String key, String maxoror, String coode)
            throws Exception {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("email", email);
        p.put("email_code", emailCode);
        p.put("key", key);
        p.put("maxoror", maxoror);
        p.put("coode", coode != null ? coode : "");
        JsonObject r = send("login_email.lg", p);
        if (r == null) {
            return new BsphpApiResult("系统错误，邮箱验证码登录失败！", null);
        }
        return new BsphpApiResult(extractData(r.get("data")), intOrNull(r.get("code")));
    }

    public BsphpApiResult sendSmsCode(String scene, String mobile, String area, String coode)
            throws Exception {
        return apiResult(
                "send_sms.lg",
                Map.of(
                        "scene", scene,
                        "mobile", mobile,
                        "area", area,
                        "coode", coode != null ? coode : ""));
    }

    public BsphpApiResult sendEmailCode(String scene, String email, String coode) throws Exception {
        return apiResult(
                "send_email.lg",
                Map.of(
                        "scene", scene,
                        "email", email,
                        "coode", coode != null ? coode : ""));
    }

    public BsphpApiResult registerSms(
            String user,
            String mobile,
            String area,
            String smsCode,
            String pwd,
            String pwdb,
            String key,
            String coode)
            throws Exception {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("user", user);
        p.put("mobile", mobile);
        p.put("area", area);
        p.put("sms_code", smsCode);
        p.put("pwd", pwd);
        p.put("pwdb", pwdb);
        p.put("key", key);
        p.put("coode", coode != null ? coode : "");
        return apiResult("register_sms.lg", p);
    }

    public BsphpApiResult registerEmail(
            String user,
            String email,
            String emailCode,
            String pwd,
            String pwdb,
            String key,
            String coode)
            throws Exception {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("user", user);
        p.put("email", email);
        p.put("email_code", emailCode);
        p.put("pwd", pwd);
        p.put("pwdb", pwdb);
        p.put("key", key);
        p.put("coode", coode != null ? coode : "");
        return apiResult("register_email.lg", p);
    }

    public BsphpApiResult reg(
            String user,
            String pwd,
            String pwdb,
            String coode,
            String mobile,
            String mibaoWenti,
            String mibaoDaan,
            String qq,
            String mail,
            String extensionCode)
            throws Exception {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("user", user);
        p.put("pwd", pwd);
        p.put("pwdb", pwdb);
        p.put("coode", coode != null ? coode : "");
        p.put("mobile", mobile != null ? mobile : "");
        p.put("mibao_wenti", mibaoWenti != null ? mibaoWenti : "");
        p.put("mibao_daan", mibaoDaan != null ? mibaoDaan : "");
        p.put("qq", qq != null ? qq : "");
        p.put("mail", mail != null ? mail : "");
        p.put("extension", extensionCode != null ? extensionCode : "");
        return apiResult("registration.lg", p);
    }

    public BsphpApiResult resetSmsPwd(
            String mobile, String area, String smsCode, String pwd, String pwdb, String coode)
            throws Exception {
        return apiResult(
                "resetpwd_sms.lg",
                Map.of(
                        "mobile", mobile,
                        "area", area,
                        "sms_code", smsCode,
                        "pwd", pwd,
                        "pwdb", pwdb,
                        "coode", coode != null ? coode : ""));
    }

    public BsphpApiResult resetEmailPwd(
            String email, String emailCode, String pwd, String pwdb, String coode) throws Exception {
        return apiResult(
                "resetpwd_email.lg",
                Map.of(
                        "email", email,
                        "email_code", emailCode,
                        "pwd", pwd,
                        "pwdb", pwdb,
                        "coode", coode != null ? coode : ""));
    }

    public BsphpApiResult pay(
            String user, String userpwd, boolean userset, String ka, String pwd) throws Exception {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("user", user);
        p.put("userpwd", userpwd != null ? userpwd : "");
        p.put("userset", userset ? "1" : "0");
        p.put("ka", ka);
        p.put("pwd", pwd != null ? pwd : "");
        return apiResult("chong.lg", p);
    }

    public BsphpApiResult unbind(String user, String pwd) throws Exception {
        return apiResult("jiekey.lg", Map.of("user", user, "pwd", pwd != null ? pwd : ""));
    }

    public BsphpApiResult feedback(
            String user, String pwd, String table, String qq, String leix, String text, String coode)
            throws Exception {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("user", user);
        p.put("pwd", pwd != null ? pwd : "");
        p.put("table", table);
        p.put("qq", qq != null ? qq : "");
        p.put("leix", leix);
        p.put("txt", text);
        p.put("coode", coode != null ? coode : "");
        return apiResult("liuyan.in", p);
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

        if (conn.getResponseCode() != 200) {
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
