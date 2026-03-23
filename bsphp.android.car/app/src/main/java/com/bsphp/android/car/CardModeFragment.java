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
import com.bsphp.android.car.databinding.FragmentCardModeBinding;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CardModeFragment extends Fragment implements NoticeRefresh {

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private FragmentCardModeBinding binding;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentCardModeBinding.inflate(inflater, container, false);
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
        refreshNotice();

        binding.btnVerify.setOnClickListener(v -> verifyCard());
        binding.btnNet.setOnClickListener(v -> testNet());
        binding.btnVersion.setOnClickListener(v -> checkVersion());
        binding.btnRenewWeb.setOnClickListener(
                v ->
                        SaleWebUtil.open(
                                requireContext(),
                                SaleWebUtil.renewUrlForUser(
                                        CardConfig.RENEW_URL_BASE,
                                        text(binding.inputCard))));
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

    private void verifyCard() {
        String id = text(binding.inputCard);
        if (id.isEmpty()) {
            binding.textStatus.setText("请输入卡串");
            return;
        }
        String pwd = text(binding.inputCardPwd);
        io.execute(
                () -> {
                    try {
                        CarApp app = (CarApp) requireActivity().getApplication();
                        BsphpApiResult r = app.client.loginIC(id, pwd, null, null);
                        String msg = r.message();
                        if (msg == null || msg.isEmpty()) {
                            msg = "验证失败";
                        }
                        String fm = msg;
                        boolean ok =
                                (r.code != null && r.code == 1081)
                                        || (fm != null && fm.contains("1081"));
                        if (!ok) {
                            requireActivity()
                                    .runOnUiThread(() -> binding.textStatus.setText(fm));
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
                                            binding.textStatus.setText("验证成功，已打开主控制面板");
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

    @Override
    public void onDestroyView() {
        io.shutdown();
        binding = null;
        super.onDestroyView();
    }
}
