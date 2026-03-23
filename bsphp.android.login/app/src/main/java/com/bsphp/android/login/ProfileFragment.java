package com.bsphp.android.login;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.bsphp.android.login.databinding.FragmentProfileBinding;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileFragment extends Fragment {

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private FragmentProfileBinding binding;
    private volatile boolean fetchingField;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.layoutFieldButtons.removeAllViews();
        for (UserInfoField f : UserInfoField.values()) {
            MaterialButton b = new MaterialButton(requireContext());
            b.setText(f.displayName + " (" + f.raw + ")");
            b.setOnClickListener(v -> fetchField(f));
            binding.layoutFieldButtons.addView(b);
        }

        binding.btnLogout.setOnClickListener(
                v ->
                        io.execute(
                                () -> {
                                    try {
                                        BsphpMobileApi.get(requireContext()).client().logout();
                                    } catch (Exception ignored) {
                                    }
                                    requireActivity()
                                            .runOnUiThread(
                                                    () -> {
                                                        if (getActivity()
                                                                instanceof MainTabsActivity) {
                                                            ((MainTabsActivity) getActivity())
                                                                    .exitToAuth();
                                                        }
                                                    });
                                }));

        binding.btnPerfect.setOnClickListener(v -> submitPerfect());
        binding.btnDoc.setOnClickListener(
                v ->
                        startActivity(
                                new Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://www.bsphp.com/chm-38.html"))));

        loadUserInfo(true);
    }

    private void fetchField(UserInfoField field) {
        if (fetchingField) {
            return;
        }
        fetchingField = true;
        io.execute(
                () -> {
                    try {
                        List<UserInfoField> one = new ArrayList<>();
                        one.add(field);
                        DemoApiResult r =
                                BsphpMobileApi.get(requireContext()).getUserInfo(one);
                        String codeStr = r.code != null ? String.valueOf(r.code) : "nil";
                        String body = r.message.isEmpty() ? "(空)" : r.message;
                        String msg =
                                "info: "
                                        + field.raw
                                        + "\ncode: "
                                        + codeStr
                                        + "\ndata: "
                                        + body;
                        requireActivity()
                                .runOnUiThread(
                                        () -> {
                                            new AlertDialog.Builder(requireContext())
                                                    .setTitle(field.displayName)
                                                    .setMessage(msg)
                                                    .setPositiveButton("确定", null)
                                                    .show();
                                            fetchingField = false;
                                        });
                    } catch (Exception e) {
                        requireActivity().runOnUiThread(() -> fetchingField = false);
                    }
                });
    }

    private static String parseValue(String raw) {
        if (raw == null) {
            return "";
        }
        String t = raw.trim();
        String[] parts = t.split("=");
        if (parts.length == 0) {
            return t;
        }
        String v = parts[parts.length - 1].trim();
        return v.isEmpty() ? t : v;
    }

    private void loadUserInfo(boolean showProgress) {
        if (showProgress) {
            binding.progressProfile.setVisibility(View.VISIBLE);
        }
        binding.textProfileErr.setText("");
        io.execute(
                () -> {
                    try {
                        List<UserInfoField> nameF = new ArrayList<>();
                        nameF.add(UserInfoField.UserName);
                        DemoApiResult nameRes =
                                BsphpMobileApi.get(requireContext()).getUserInfo(nameF);
                        String account = "-";
                        String err = "";
                        if (nameRes.code != null && nameRes.code != 200) {
                            err = nameRes.message;
                        } else {
                            account = parseValue(nameRes.message);
                        }

                        List<UserInfoField> vipF = new ArrayList<>();
                        vipF.add(UserInfoField.UserVipDate);
                        DemoApiResult vipRes =
                                BsphpMobileApi.get(requireContext()).getUserInfo(vipF);
                        String vipEnd = parseValue(vipRes.message);
                        if (vipEnd.isEmpty()) {
                            DemoApiResult endRes =
                                    BsphpMobileApi.get(requireContext()).getEndTime();
                            vipEnd = parseValue(endRes.message);
                        }
                        if (vipEnd.isEmpty()) {
                            vipEnd = "-";
                        }

                        DemoApiResult infoRes = BsphpMobileApi.get(requireContext()).getUserInfo();
                        String userInfo = infoRes.message;
                        if (userInfo.isEmpty() && err.isEmpty()) {
                            err = "获取用户信息失败";
                        }
                        String finalAccount = account;
                        String finalVip = vipEnd;
                        String finalInfo = userInfo.isEmpty() ? "-" : userInfo;
                        String finalErr = err;
                        requireActivity()
                                .runOnUiThread(
                                        () -> {
                                            binding.textAccountName.setText("账号名称：" + finalAccount);
                                            binding.textVipEnd.setText("到期时间：" + finalVip);
                                            binding.textUserInfo.setText(finalInfo);
                                            binding.textProfileErr.setText(finalErr);
                                            if (showProgress) {
                                                binding.progressProfile.setVisibility(View.GONE);
                                            }
                                        });
                    } catch (Exception e) {
                        requireActivity()
                                .runOnUiThread(
                                        () -> {
                                            binding.textProfileErr.setText(String.valueOf(e));
                                            if (showProgress) {
                                                binding.progressProfile.setVisibility(View.GONE);
                                            }
                                        });
                    }
                });
    }

    private static String et(com.google.android.material.textfield.TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    private void submitPerfect() {
        Map<String, String> params = new HashMap<>();
        String qq = et(binding.editQq);
        String mail = et(binding.editMail);
        String mobile = et(binding.editMobile);
        String coode = et(binding.editCoode);
        if (!qq.isEmpty()) {
            params.put("qq", qq);
        }
        if (!mail.isEmpty()) {
            params.put("mail", mail);
        }
        if (!mobile.isEmpty()) {
            params.put("mobile", mobile);
        }
        if (!coode.isEmpty()) {
            params.put("coode", coode);
        }
        if (params.isEmpty()) {
            binding.textProfileErr.setText("请至少填写一项资料或验证码");
            return;
        }
        io.execute(
                () -> {
                    DemoApiResult r =
                            BsphpMobileApi.get(requireContext()).perfectUserInfo(params);
                    requireActivity()
                            .runOnUiThread(
                                    () -> {
                                        if (r.code != null && (r.code == 200 || r.code == 1011)) {
                                            binding.textProfileErr.setText(
                                                    r.message.isEmpty() ? "提交成功" : r.message);
                                            loadUserInfo(false);
                                        } else {
                                            binding.textProfileErr.setText(
                                                    r.message.isEmpty() ? "提交失败" : r.message);
                                        }
                                    });
                });
    }

    @Override
    public void onDestroyView() {
        io.shutdown();
        binding = null;
        super.onDestroyView();
    }
}
