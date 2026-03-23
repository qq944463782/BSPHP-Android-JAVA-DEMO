package com.bsphp.android.login;

import java.util.ArrayList;
import java.util.List;

/** 对齐 Swift {@code BSPHPUserInfoField}。 */
public enum UserInfoField {
    UserName("UserName", "用户名称"),
    UserUID("UserUID", "用户UID"),
    UserReDate("UserReDate", "激活时间"),
    UserReIp("UserReIp", "激活时Ip"),
    UserIsLock("UserIsLock", "用户状态"),
    UserLogInDate("UserLogInDate", "登录时间"),
    UserLogInIp("UserLogInIp", "登录Ip"),
    UserVipDate("UserVipDate", "到期时"),
    UserKey("UserKey", "绑定特征"),
    Class_Nane("Class_Nane", "用户分组名称"),
    Class_Mark("Class_Mark", "用户分组别名"),
    UserQQ("UserQQ", "用户QQ"),
    UserMAIL("UserMAIL", "用户邮箱"),
    UserPayZhe("UserPayZhe", "购卡折扣"),
    UserTreasury("UserTreasury", "是否代理"),
    UserMobile("UserMobile", "电话"),
    UserRMB("UserRMB", "帐号金额"),
    UserPoint("UserPoint", "帐号积分"),
    Usermibao_wenti("Usermibao_wenti", "密保问题"),
    UserVipWhether("UserVipWhether", "vip是否到期"),
    UserVipDateSurplus_DAY("UserVipDateSurplus_DAY", "到期倒计时-天"),
    UserVipDateSurplus_H("UserVipDateSurplus_H", "到期倒计时-时"),
    UserVipDateSurplus_I("UserVipDateSurplus_I", "到期倒计时-分"),
    UserVipDateSurplus_S("UserVipDateSurplus_S", "到期倒计时-秒");

    public final String raw;
    public final String displayName;

    UserInfoField(String raw, String displayName) {
        this.raw = raw;
        this.displayName = displayName;
    }

    public static String join(List<UserInfoField> fields) {
        if (fields == null || fields.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (UserInfoField f : fields) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(f.raw);
        }
        return sb.toString();
    }

    public static List<UserInfoField> all() {
        List<UserInfoField> list = new ArrayList<>();
        for (UserInfoField f : values()) {
            list.add(f);
        }
        return list;
    }
}
