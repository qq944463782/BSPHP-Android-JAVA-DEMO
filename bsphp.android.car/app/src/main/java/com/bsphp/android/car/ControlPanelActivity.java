package com.bsphp.android.car;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bsphp.android.car.api.BsphpApiResult;
import com.bsphp.android.car.api.CardBsphpClient;
import com.bsphp.android.car.databinding.ActivityControlPanelBinding;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ControlPanelActivity extends AppCompatActivity {

    public static final String EXTRA_CARD_ID = "logged_card_id";
    public static final String EXTRA_VIP = "vip_expiry";

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private ActivityControlPanelBinding binding;
    private String loggedCardId;
    private CardBsphpClient client;
    private volatile boolean busy;

    @FunctionalInterface
    private interface ApiCall {
        BsphpApiResult run() throws Exception;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityControlPanelBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loggedCardId = getIntent().getStringExtra(EXTRA_CARD_ID);
        if (loggedCardId == null) {
            loggedCardId = "";
        }
        String vip = getIntent().getStringExtra(EXTRA_VIP);
        if (vip == null) {
            vip = "-";
        }

        client = ((CarApp) getApplication()).client;

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.textLoggedId.setText("当前卡号：" + loggedCardId);
        binding.textVip.setText("VIP 到期：" + vip);

        binding.btnRefreshVip.setOnClickListener(
                v -> runApi("刷新到期", true, client::getDateIC));
        binding.btnLoginInfo.setOnClickListener(v -> runApi("登录状态", false, client::getLoginInfo));
        binding.btnHeartbeat.setOnClickListener(v -> runApi("心跳", false, client::heartbeat));
        binding.btnNotice.setOnClickListener(v -> runApi("公告", false, client::getNotice));
        binding.btnServerDate.setOnClickListener(v -> runApi("服务器时间", false, client::getServerDate));
        binding.btnVersion.setOnClickListener(v -> runApi("版本", false, client::getVersion));
        binding.btnSoftInfo.setOnClickListener(v -> runApi("软件描述", false, client::getSoftInfo));
        binding.btnPresetUrl.setOnClickListener(v -> runApi("预设URL", false, client::getPresetURL));
        binding.btnWebUrl.setOnClickListener(v -> runApi("Web地址", false, client::getWebURL));

        binding.btnCustomApp.setOnClickListener(
                v -> runApi("软件配置", false, () -> client.getAppCustom("myapp")));
        binding.btnCustomVip.setOnClickListener(
                v -> runApi("VIP配置", false, () -> client.getAppCustom("myvip")));
        binding.btnCustomLogin.setOnClickListener(
                v -> runApi("登录配置", false, () -> client.getAppCustom("mylogin")));

        binding.btnGlobal.setOnClickListener(v -> runApi("全局配置", false, client::getGlobalInfo));
        binding.btnLogicA.setOnClickListener(v -> runApi("逻辑A", false, client::getLogicA));
        binding.btnLogicB.setOnClickListener(v -> runApi("逻辑B", false, client::getLogicB));
        binding.btnQueryCard.setOnClickListener(
                v -> runApi("激活查询", false, () -> client.queryCard(loggedCardId)));

        binding.btnCardInfo.setOnClickListener(
                v -> {
                    String pwd = text(binding.inputAuxPwd);
                    runApi(
                            "卡信息示例",
                            false,
                            () -> client.getCardInfo(loggedCardId, pwd, "UserName"));
                });
        binding.btnBind.setOnClickListener(
                v -> {
                    String pwd = text(binding.inputAuxPwd);
                    runApi(
                            "绑定本机",
                            false,
                            () ->
                                    client.bindCard(
                                            client.machineCode(), loggedCardId, pwd));
                });
        binding.btnUnbind.setOnClickListener(
                v -> {
                    String pwd = text(binding.inputAuxPwd);
                    runApi("解除绑定", false, () -> client.unbindCard(loggedCardId, pwd));
                });

        binding.btnSaleRenew.setOnClickListener(
                v ->
                        SaleWebUtil.open(
                                this,
                                SaleWebUtil.renewUrlForUser(CardConfig.RENEW_URL_BASE, loggedCardId)));
        binding.btnSaleGen.setOnClickListener(v -> SaleWebUtil.open(this, CardConfig.GEN_URL));
        binding.btnSaleStock.setOnClickListener(v -> SaleWebUtil.open(this, CardConfig.STOCK_URL));

        binding.btnLogout.setOnClickListener(
                v ->
                        io.execute(
                                () -> {
                                    try {
                                        client.logout();
                                    } catch (Exception ignored) {
                                    }
                                    runOnUiThread(this::finish);
                                }));
    }

    private static String text(com.google.android.material.textfield.TextInputEditText e) {
        if (e.getText() == null) {
            return "";
        }
        return e.getText().toString();
    }

    private void runApi(String title, boolean refreshVip, ApiCall call) {
        if (loggedCardId.isEmpty() || busy) {
            return;
        }
        busy = true;
        io.execute(
                () -> {
                    try {
                        BsphpApiResult r = call.run();
                        String body = r.message();
                        if (body == null || body.isEmpty()) {
                            body = "（无 data 文本）";
                        }
                        String detail = "[" + title + "] code=" + r.code + "\n" + body;
                        runOnUiThread(
                                () -> {
                                    if (refreshVip) {
                                        String m = r.message();
                                        if (m != null && !m.isEmpty()) {
                                            binding.textVip.setText("VIP 到期：" + m);
                                        }
                                    }
                                    binding.textDetail.setText(detail);
                                    busy = false;
                                });
                    } catch (Exception e) {
                        runOnUiThread(
                                () -> {
                                    binding.textDetail.setText(String.valueOf(e));
                                    busy = false;
                                });
                    }
                });
    }

    @Override
    protected void onDestroy() {
        io.shutdown();
        super.onDestroy();
    }
}
