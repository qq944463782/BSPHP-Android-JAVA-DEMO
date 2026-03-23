package com.bsphp.android.login;

import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bsphp.android.login.databinding.FragmentForgotTabBinding;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ForgotTabFragment extends Fragment {

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private FragmentForgotTabBinding binding;
    private boolean hasSentOtp;
    private CountDownTimer smsTimer;
    private CountDownTimer emailTimer;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentForgotTabBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.toggleForgotMode.addOnButtonCheckedListener(this::onMode);
        binding.panelForgotSms.setVisibility(View.VISIBLE);
        binding.panelForgotEmail.setVisibility(View.GONE);

        binding.btnRefreshFSms.setOnClickListener(v -> loadCap(binding.imgFSmsCaptcha));
        binding.btnRefreshFEmail.setOnClickListener(v -> loadCap(binding.imgFEmailCaptcha));
        binding.btnFSendSms.setOnClickListener(v -> sendSms());
        binding.btnFSendEmail.setOnClickListener(v -> sendEmail());
        binding.btnResetPwd.setOnClickListener(v -> reset());

        loadCap(binding.imgFSmsCaptcha);
        loadCap(binding.imgFEmailCaptcha);
    }

    private void onMode(MaterialButtonToggleGroup g, int id, boolean checked) {
        if (!checked) {
            return;
        }
        hasSentOtp = false;
        binding.textFHint.setText("");
        if (id == R.id.forgot_sms) {
            binding.panelForgotSms.setVisibility(View.VISIBLE);
            binding.panelForgotEmail.setVisibility(View.GONE);
        } else {
            binding.panelForgotSms.setVisibility(View.GONE);
            binding.panelForgotEmail.setVisibility(View.VISIBLE);
        }
    }

    private void loadCap(android.widget.ImageView iv) {
        io.execute(
                () -> {
                    android.util.Pair<String, String> p =
                            BsphpMobileApi.get(requireContext()).captchaImageURL();
                    requireActivity()
                            .runOnUiThread(
                                    () -> {
                                        if (p.first == null) {
                                            iv.setImageDrawable(null);
                                            return;
                                        }
                                        String u = p.first;
                                        String sep = u.contains("?") ? "&" : "?";
                                        Glide.with(this)
                                                .load(u + sep + "_=" + System.currentTimeMillis())
                                                .into(iv);
                                    });
                });
    }

    private static String t(com.google.android.material.textfield.TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    private void sendSms() {
        if (!Validation.isPhone(t(binding.inputFPhone))) {
            binding.textFHint.setText("请先输入正确手机号");
            binding.textFHint.setTextColor(Color.RED);
            return;
        }
        if (t(binding.inputFSmsCaptcha).isEmpty()) {
            binding.textFHint.setText("请输入图片验证码");
            binding.textFHint.setTextColor(Color.RED);
            return;
        }
        io.execute(
                () -> {
                    DemoApiResult r =
                            BsphpMobileApi.get(requireContext())
                                    .sendSmsCode(
                                            OtpScene.reset,
                                            t(binding.inputFPhone),
                                            "86",
                                            t(binding.inputFSmsCaptcha));
                    requireActivity()
                            .runOnUiThread(
                                    () -> {
                                        binding.textFHint.setText(r.message);
                                        binding.textFHint.setTextColor(Color.RED);
                                        hasSentOtp = (r.code != null && r.code == 200);
                                        if (hasSentOtp) {
                                            startSms();
                                        }
                                    });
                });
    }

    private void sendEmail() {
        if (!Validation.isEmail(t(binding.inputFEmail))) {
            binding.textFHint.setText("请先输入正确邮箱");
            binding.textFHint.setTextColor(Color.RED);
            return;
        }
        if (t(binding.inputFEmailCaptcha).isEmpty()) {
            binding.textFHint.setText("请输入图片验证码");
            binding.textFHint.setTextColor(Color.RED);
            return;
        }
        io.execute(
                () -> {
                    DemoApiResult r =
                            BsphpMobileApi.get(requireContext())
                                    .sendEmailCode(
                                            OtpScene.reset,
                                            t(binding.inputFEmail),
                                            t(binding.inputFEmailCaptcha));
                    requireActivity()
                            .runOnUiThread(
                                    () -> {
                                        binding.textFHint.setText(r.message);
                                        binding.textFHint.setTextColor(Color.RED);
                                        hasSentOtp = (r.code != null && r.code == 200);
                                        if (hasSentOtp) {
                                            startEmail();
                                        }
                                    });
                });
    }

    private void startSms() {
        if (smsTimer != null) {
            smsTimer.cancel();
        }
        binding.btnFSendSms.setEnabled(false);
        smsTimer =
                new CountDownTimer(60_000, 1_000) {
                    @Override
                    public void onTick(long ms) {
                        binding.btnFSendSms.setText((ms / 1000) + "s");
                    }

                    @Override
                    public void onFinish() {
                        binding.btnFSendSms.setEnabled(true);
                        binding.btnFSendSms.setText("获取短信");
                    }
                };
        smsTimer.start();
    }

    private void startEmail() {
        if (emailTimer != null) {
            emailTimer.cancel();
        }
        binding.btnFSendEmail.setEnabled(false);
        emailTimer =
                new CountDownTimer(60_000, 1_000) {
                    @Override
                    public void onTick(long ms) {
                        binding.btnFSendEmail.setText((ms / 1000) + "s");
                    }

                    @Override
                    public void onFinish() {
                        binding.btnFSendEmail.setEnabled(true);
                        binding.btnFSendEmail.setText("获取邮箱码");
                    }
                };
        emailTimer.start();
    }

    private void reset() {
        String pwd = t(binding.inputFNewPwd);
        if (binding.toggleForgotMode.getCheckedButtonId() == R.id.forgot_sms) {
            if (!Validation.isPhone(t(binding.inputFPhone))) {
                binding.textFHint.setText("手机号格式不正确");
                return;
            }
            if (!hasSentOtp) {
                binding.textFHint.setText("请先发送短信验证码");
                return;
            }
            if (t(binding.inputFSmsCode).length() < 4) {
                binding.textFHint.setText("请输入短信验证码");
                return;
            }
            io.execute(
                    () -> {
                        DemoApiResult r =
                                BsphpMobileApi.get(requireContext())
                                        .resetSmsPwd(
                                                t(binding.inputFPhone),
                                                "86",
                                                t(binding.inputFSmsCode),
                                                pwd,
                                                pwd,
                                                t(binding.inputFSmsCaptcha));
                        requireActivity()
                                .runOnUiThread(
                                        () -> {
                                            binding.textFHint.setText(r.message);
                                            binding.textFHint.setTextColor(
                                                    r.message != null && r.message.contains("成功")
                                                            ? Color.parseColor("#2E7D32")
                                                            : Color.RED);
                                        });
                    });
        } else {
            if (!Validation.isEmail(t(binding.inputFEmail))) {
                binding.textFHint.setText("邮箱格式不正确");
                return;
            }
            if (!hasSentOtp) {
                binding.textFHint.setText("请先发送邮箱验证码");
                return;
            }
            if (t(binding.inputFEmailCode).length() < 4) {
                binding.textFHint.setText("请输入邮箱验证码");
                return;
            }
            io.execute(
                    () -> {
                        DemoApiResult r =
                                BsphpMobileApi.get(requireContext())
                                        .resetEmailPwd(
                                                t(binding.inputFEmail),
                                                t(binding.inputFEmailCode),
                                                pwd,
                                                pwd,
                                                t(binding.inputFEmailCaptcha));
                        requireActivity()
                                .runOnUiThread(
                                        () -> {
                                            binding.textFHint.setText(r.message);
                                            binding.textFHint.setTextColor(
                                                    r.message != null && r.message.contains("成功")
                                                            ? Color.parseColor("#2E7D32")
                                                            : Color.RED);
                                        });
                    });
        }
    }

    @Override
    public void onDestroyView() {
        if (smsTimer != null) {
            smsTimer.cancel();
        }
        if (emailTimer != null) {
            emailTimer.cancel();
        }
        io.shutdown();
        binding = null;
        super.onDestroyView();
    }
}
