package com.bsphp.android.car;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bsphp.android.car.api.BsphpApiResult;
import com.bsphp.android.car.databinding.FragmentMachineModeBinding;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MachineModeFragment extends Fragment implements NoticeRefresh {

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private FragmentMachineModeBinding binding;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentMachineModeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshNotice();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        String mc =
                ((CarApp) requireActivity().getApplication()).client.machineCode();
        binding.inputMachine.setText(mc);
        binding.inputMachineRenew.setText(mc);

        refreshNotice();

        binding.toggleMachine.addOnButtonCheckedListener(
                (MaterialButtonToggleGroup group, int checkedId, boolean isChecked) -> {
                    if (!isChecked) {
                        return;
                    }
                    if (checkedId == R.id.btn_sub_verify) {
                        binding.inputMachine.setText(text(binding.inputMachineRenew));
                        binding.panelVerify.setVisibility(View.VISIBLE);
                        binding.panelRenew.setVisibility(View.GONE);
                    } else {
                        binding.inputMachineRenew.setText(text(binding.inputMachine));
                        binding.panelVerify.setVisibility(View.GONE);
                        binding.panelRenew.setVisibility(View.VISIBLE);
                    }
                });

        binding.btnMVerify.setOnClickListener(v -> verifyMachineAccount());
        binding.btnMNet.setOnClickListener(v -> testNet());
        binding.btnMVersion.setOnClickListener(v -> checkVersion());

        binding.btnActivate.setOnClickListener(v -> activate());
        binding.btnPayRenew.setOnClickListener(
                v ->
                        SaleWebUtil.open(
                                requireContext(),
                                SaleWebUtil.renewUrlForUser(
                                        CardConfig.RENEW_URL_BASE,
                                        text(binding.inputMachineRenew))));
        binding.btnBuyGen.setOnClickListener(
                v -> SaleWebUtil.open(requireContext(), CardConfig.GEN_URL));
        binding.btnBuyStock.setOnClickListener(
                v -> SaleWebUtil.open(requireContext(), CardConfig.STOCK_URL));
    }

    private static String text(com.google.android.material.textfield.TextInputEditText e) {
        if (e.getText() == null) {
            return "";
        }
        return e.getText().toString().trim();
    }

    @Override
    public void refreshNotice() {
        if (binding == null) {
            return;
        }
        String n = ((CarApp) requireActivity().getApplication()).noticeMessage;
        binding.textNotice.setText(n == null || n.isEmpty() ? "暂无公告" : n);
    }

    private void verifyMachineAccount() {
        String id = text(binding.inputMachine);
        if (id.isEmpty()) {
            binding.textStatus.setText("【机器码】请输入机器码（账号）");
            return;
        }
        String globalUUID = ((CarApp) requireActivity().getApplication()).client.machineCode();
        io.execute(
                () -> {
                    try {
                        CarApp app = (CarApp) requireActivity().getApplication();
                        BsphpApiResult feat =
                                app.client.addCardFeatures(id, globalUUID, globalUUID);
                        String featMsg = feat.message();
                        if (featMsg == null || featMsg.isEmpty()) {
                            featMsg = "（无 data）";
                        }
                        String featMsgF = featMsg;
                        boolean featOk =
                                (feat.code != null && (feat.code == 1011 || feat.code == 1081))
                                        || featMsgF.contains("1081")
                                        || featMsgF.contains("成功");
                        requireActivity()
                                .runOnUiThread(
                                        () ->
                                                binding.textStatus.setText(
                                                        "[AddCardFeatures.key.ic] code="
                                                                + feat.code
                                                                + " "
                                                                + featMsgF));
                        if (!featOk) {
                            return;
                        }
                        BsphpApiResult r =
                                app.client.loginIC(id, "", globalUUID, globalUUID);
                        String msg = r.message();
                        if (msg == null || msg.isEmpty()) {
                            msg = "验证失败";
                        }
                        String fm = msg;
                        requireActivity()
                                .runOnUiThread(() -> binding.textStatus.setText("[login.ic] " + fm));
                        boolean ok =
                                (r.code != null && r.code == 1081)
                                        || (fm != null && fm.contains("1081"));
                        if (!ok) {
                            return;
                        }
                        BsphpApiResult exp = app.client.getDateIC();
                        String expDisplay = exp.message();
                        if (expDisplay == null || expDisplay.isEmpty()) {
                            expDisplay = "-";
                        }
                        String expF = expDisplay;
                        requireActivity()
                                .runOnUiThread(
                                        () -> {
                                            binding.textStatus.setText(
                                                    "验证成功（机器码账号），已打开主控制面板");
                                            Intent i =
                                                    new Intent(
                                                            requireContext(),
                                                            ControlPanelActivity.class);
                                            i.putExtra(ControlPanelActivity.EXTRA_CARD_ID, id);
                                            i.putExtra(
                                                    ControlPanelActivity.EXTRA_VIP, expF);
                                            startActivity(i);
                                        });
                    } catch (Exception e) {
                        requireActivity()
                                .runOnUiThread(
                                        () ->
                                                binding.textStatus.setText(
                                                        String.valueOf(e.getMessage())));
                        e.printStackTrace();
                    }
                });
    }

    private void testNet() {
        io.execute(
                () -> {
                    try {
                        boolean ok = ((CarApp) requireActivity().getApplication()).client.connect();
                        requireActivity()
                                .runOnUiThread(
                                        () ->
                                                binding.textStatus.setText(
                                                        ok ? "网络连接正常" : "网络连接异常"));
                    } catch (Exception e) {
                        requireActivity()
                                .runOnUiThread(
                                        () -> binding.textStatus.setText("网络连接异常"));
                    }
                });
    }

    private void checkVersion() {
        io.execute(
                () -> {
                    try {
                        BsphpApiResult r =
                                ((CarApp) requireActivity().getApplication()).client.getVersion();
                        String v = r.message();
                        if (TextUtils.isEmpty(v)) {
                            v = "版本获取失败";
                        } else {
                            v = "当前版本：" + v;
                        }
                        String vf = v;
                        requireActivity().runOnUiThread(() -> binding.textStatus.setText(vf));
                    } catch (Exception e) {
                        requireActivity()
                                .runOnUiThread(() -> binding.textStatus.setText("版本获取失败"));
                    }
                });
    }

    private void activate() {
        String icid = text(binding.inputMachineRenew);
        if (icid.isEmpty()) {
            binding.textStatus.setText("【机器码】请输入机器码（账号）");
            return;
        }
        String ka = text(binding.inputMcKa);
        if (ka.isEmpty()) {
            binding.textStatus.setText("请输入充值卡号");
            return;
        }
        String pwd = text(binding.inputMcPwd);
        io.execute(
                () -> {
                    try {
                        CarApp app = (CarApp) requireActivity().getApplication();
                        BsphpApiResult r = app.client.rechargeCard(icid, ka, pwd);
                        String msg = r.message();
                        if (msg == null || msg.isEmpty()) {
                            msg = "（无 data）";
                        }
                        String mf = msg;
                        requireActivity()
                                .runOnUiThread(
                                        () ->
                                                binding.textStatus.setText(
                                                        "[chong.ic] code=" + r.code + " " + mf));
                    } catch (Exception e) {
                        requireActivity()
                                .runOnUiThread(
                                        () ->
                                                binding.textStatus.setText(
                                                        String.valueOf(e.getMessage())));
                    }
                });
    }

    @Override
    public void onDestroyView() {
        io.shutdown();
        binding = null;
        super.onDestroyView();
    }
}
