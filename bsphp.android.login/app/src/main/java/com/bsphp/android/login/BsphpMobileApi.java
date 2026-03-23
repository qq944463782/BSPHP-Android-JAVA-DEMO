package com.bsphp.android.login;

import android.content.Context;
import android.util.Pair;

import com.bsphp.android.login.api.BsphpApiResult;
import com.bsphp.android.login.api.UserBsphpClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 对齐 Swift {@code BSPHPMobileAPI}：初始化会话 + 业务封装。
 */
public final class BsphpMobileApi {

    private static BsphpMobileApi instance;

    public static synchronized BsphpMobileApi get(Context ctx) {
        if (instance == null) {
            instance = new BsphpMobileApi(ctx.getApplicationContext());
        }
        return instance;
    }

    private final Context appContext;
    private final UserBsphpClient client;
    private boolean isReady = false;
    private final Map<OtpScene, Boolean> codeEnabledCache = new HashMap<>();

    private BsphpMobileApi(Context ctx) {
        this.appContext = ctx;
        this.client =
                new UserBsphpClient(
                        ctx,
                        UserConfig.URL,
                        UserConfig.MUTUAL_KEY,
                        UserConfig.SERVER_PRIVATE_KEY,
                        UserConfig.CLIENT_PUBLIC_KEY,
                        UserConfig.CODE_URL_PREFIX);
    }

    public UserBsphpClient client() {
        return client;
    }

    private synchronized DemoApiResult ensureReady() {
        if (isReady) {
            return null;
        }
        try {
            if (!client.connect()) {
                return new DemoApiResult(null, "服务器连接失败");
            }
            if (!client.getSeSsL()) {
                return new DemoApiResult(null, "获取会话失败");
            }
            isReady = true;
            return null;
        } catch (Exception e) {
            return new DemoApiResult(null, "初始化失败：" + e.getMessage());
        }
    }

    private DemoApiResult convert(BsphpApiResult r, String fallback) {
        String m = r.message();
        if (m == null || m.isEmpty()) {
            m = fallback;
        }
        return new DemoApiResult(r.code, m);
    }

    public Pair<String, String> captchaImageURL() {
        DemoApiResult e = ensureReady();
        if (e != null && e.code == null) {
            return Pair.create(null, e.message);
        }
        String u = client.codeImageURL();
        if (u == null || u.isEmpty()) {
            return Pair.create(null, "验证码地址无效");
        }
        return Pair.create(u, "验证码");
    }

    public DemoApiResult sendSmsCode(OtpScene scene, String mobile, String area, String coode) {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            BsphpApiResult r =
                    client.sendSmsCode(scene.name(), mobile, area, coode != null ? coode : "");
            return convert(r, "发送短信验证码失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult sendEmailCode(OtpScene scene, String email, String coode) {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            BsphpApiResult r = client.sendEmailCode(scene.name(), email, coode != null ? coode : "");
            return convert(r, "发送邮箱验证码失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public boolean isCodeEnabled(OtpScene scene) {
        Boolean cached = codeEnabledCache.get(scene);
        if (cached != null) {
            return cached;
        }
        DemoApiResult e = ensureReady();
        if (e != null && e.code == null) {
            return false;
        }
        try {
            String type =
                    scene == OtpScene.login
                            ? "INGES_LOGIN"
                            : scene == OtpScene.register ? "INGES_RE" : "INGES_MACK";
            BsphpApiResult r = client.getCodeEnabled(type);
            String msg = r.message();
            boolean enabled = msg != null && "checked".equalsIgnoreCase(msg.trim());
            codeEnabledCache.put(scene, enabled);
            return enabled;
        } catch (Exception ex) {
            return false;
        }
    }

    public void clearCodeEnabledCache() {
        codeEnabledCache.clear();
    }

    public DemoApiResult loginPassword(String user, String password, String coode) {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(client.login(user, password, coode != null ? coode : ""), "账号密码登录失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult loginSms(String mobile, String area, String smsCode, String coode) {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            String machine = client.machineCode();
            return convert(
                    client.loginSms(mobile, area, smsCode, machine, machine, coode != null ? coode : ""),
                    "短信登录失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult loginEmail(String email, String emailCode, String coode) {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            String machine = client.machineCode();
            return convert(
                    client.loginEmail(email, emailCode, machine, machine, coode != null ? coode : ""),
                    "邮箱登录失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult registerPassword(
            String user,
            String pwd,
            String pwdb,
            String coode,
            String mobile,
            String mibaoWenti,
            String mibaoDaan,
            String qq,
            String mail,
            String extensionCode) {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(
                    client.reg(
                            user,
                            pwd,
                            pwdb,
                            coode,
                            mobile,
                            mibaoWenti,
                            mibaoDaan,
                            qq,
                            mail,
                            extensionCode),
                    "账号注册失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult registerSms(
            String user,
            String mobile,
            String area,
            String smsCode,
            String pwd,
            String pwdb,
            String coode) {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(
                    client.registerSms(
                            user,
                            mobile,
                            area,
                            smsCode,
                            pwd,
                            pwdb,
                            client.machineCode(),
                            coode != null ? coode : ""),
                    "短信注册失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult registerEmail(
            String user,
            String email,
            String emailCode,
            String pwd,
            String pwdb,
            String coode) {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(
                    client.registerEmail(
                            user,
                            email,
                            emailCode,
                            pwd,
                            pwdb,
                            client.machineCode(),
                            coode != null ? coode : ""),
                    "邮箱注册失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult resetSmsPwd(
            String mobile, String area, String smsCode, String pwd, String pwdb, String coode) {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(
                    client.resetSmsPwd(mobile, area, smsCode, pwd, pwdb, coode != null ? coode : ""),
                    "短信找回失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult resetEmailPwd(
            String email, String emailCode, String pwd, String pwdb, String coode) {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(
                    client.resetEmailPwd(email, emailCode, pwd, pwdb, coode != null ? coode : ""),
                    "邮箱找回失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult getNotice() {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(client.getNotice(), "公告获取失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult getServerDate() {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(client.getServerDate(), "服务器时间获取失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult getPresetURL() {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(client.getPresetURL(), "预设URL获取失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult getWebURL() {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(client.getWebURL(), "Web地址获取失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult getGlobalInfo() {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(client.getGlobalInfo(), "全局配置获取失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult getVersion() {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(client.getVersion(), "版本获取失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult getSoftInfo() {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(client.getSoftInfo(), "软件描述获取失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult getUserInfo() {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(client.getUserInfo(null), "获取用户信息失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult getUserInfo(List<UserInfoField> fields) {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(client.getUserInfo(UserInfoField.join(fields)), "获取用户信息失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult getEndTime() {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(client.getEndTime(), "获取到期时间失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult perfectUserInfo(Map<String, String> params) {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(client.perfectUserInfo(params), "资料修改失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult pay(
            String user, String userpwd, boolean userset, String ka, String pwd) {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(client.pay(user, userpwd, userset, ka, pwd), "充值请求失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult unbind(String user, String pwd) {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(client.unbind(user, pwd), "解绑请求失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }

    public DemoApiResult feedback(
            String user, String pwd, String table, String qq, String leix, String text, String coode) {
        DemoApiResult e = ensureReady();
        if (e != null) {
            return e;
        }
        try {
            return convert(
                    client.feedback(user, pwd, table, qq, leix, text, coode != null ? coode : ""),
                    "反馈提交失败");
        } catch (Exception ex) {
            return new DemoApiResult(null, ex.getMessage());
        }
    }
}
