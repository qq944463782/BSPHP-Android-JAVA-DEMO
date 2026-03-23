package com.bsphp.android.login;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bsphp.android.login.databinding.FragmentLoginTabBinding;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginTabFragment extends Fragment {

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private FragmentLoginTabBinding binding;
    private boolean passwordCodeEnabled = true;
    private boolean hasSentOtp = false;
    private CountDownTimer smsTimer;
    private CountDownTimer emailTimer;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginTabBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.toggleLoginMode.addOnButtonCheckedListener(this::onLoginModeChanged);
        showPanel(R.id.mode_password);

        binding.btnRefreshPwCaptcha.setOnClickListener(v -> loadCaptcha(binding.imgCaptchaPw));
        binding.btnRefreshSmsCaptcha.setOnClickListener(v -> loadCaptcha(binding.imgCaptchaSms));
        binding.btnRefreshEmailCaptcha.setOnClickListener(v -> loadCaptcha(binding.imgCaptchaEmail));

        binding.btnSendSms.setOnClickListener(v -> sendSms());
        binding.btnSendEmail.setOnClickListener(v -> sendEmail());

        binding.btnLogin.setOnClickListener(v -> doLogin());

        io.execute(
                () -> {
                    boolean en = BsphpMobileApi.get(requireContext()).isCodeEnabled(OtpScene.login);
                    requireActivity()
                            .runOnUiThread(
                                    () -> {
                                        passwordCodeEnabled = en;
                                        binding.rowPwCaptcha.setVisibility(
                                                en ? View.VISIBLE : View.GONE);
                                        loadCaptcha(binding.imgCaptchaPw);
                                    });
                });
        loadCaptcha(binding.imgCaptchaSms);
        loadCaptcha(binding.imgCaptchaEmail);
    }

    private void onLoginModeChanged(MaterialButtonToggleGroup g, int id, boolean checked) {
        if (!checked) {
            return;
        }
        showPanel(id);
        hasSentOtp = false;
        binding.textHint.setText("");
    }

    private void showPanel(int checkedId) {
        binding.panelPassword.setVisibility(
                checkedId == R.id.mode_password ? View.VISIBLE : View.GONE);
        binding.panelSms.setVisibility(checkedId == R.id.mode_sms ? View.VISIBLE : View.GONE);
        binding.panelEmail.setVisibility(
                checkedId == R.id.mode_email ? View.VISIBLE : View.GONE);
    }

    private void loadCaptcha(android.widget.ImageView target) {
        io.execute(
                () -> {
                    android.util.Pair<String, String> p =
                            BsphpMobileApi.get(requireContext()).captchaImageURL();
                    requireActivity()
                            .runOnUiThread(
                                    () -> {
                                        if (p.first == null) {
                                            target.setImageDrawable(null);
                                            return;
                                        }
                                        long ts = System.currentTimeMillis();
                                        String u = p.first;
                                        String sep = u.contains("?") ? "&" : "?";
                                        String full = u + sep + "_=" + ts;
                                        Glide.with(this).load(full).into(target);
                                    });
                });
    }

    private static String txt(com.google.android.material.textfield.TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    private void sendSms() {
        if (!Validation.isPhone(txt(binding.inputPhone))) {
            binding.textHint.setText("请先输入正确手机号");
            return;
        }
        String coode = txt(binding.inputSmsImgCaptcha);
        if (coode.isEmpty()) {
            binding.textHint.setText("请输入图片验证码");
            return;
        }
        io.execute(
                () -> {
                    DemoApiResult r =
                            BsphpMobileApi.get(requireContext())
                                    .sendSmsCode(
                                            OtpScene.login,
                                            txt(binding.inputPhone),
                                            "86",
                                            coode);
                    requireActivity()
                            .runOnUiThread(
                                    () -> {
                                        binding.textHint.setText(r.message);
                                        hasSentOtp = (r.code != null && r.code == 200);
                                        if (hasSentOtp) {
                                            startSmsCountdown();
                                        }
                                    });
                });
    }

    private void sendEmail() {
        if (!Validation.isEmail(txt(binding.inputEmail))) {
            binding.textHint.setText("请先输入正确邮箱");
            return;
        }
        String coode = txt(binding.inputEmailImgCaptcha);
        if (coode.isEmpty()) {
            binding.textHint.setText("请输入图片验证码");
            return;
        }
        io.execute(
                () -> {
                    DemoApiResult r =
                            BsphpMobileApi.get(requireContext())
                                    .sendEmailCode(OtpScene.login, txt(binding.inputEmail), coode);
                    requireActivity()
                            .runOnUiThread(
                                    () -> {
                                        binding.textHint.setText(r.message);
                                        hasSentOtp = (r.code != null && r.code == 200);
                                        if (hasSentOtp) {
                                            startEmailCountdown();
                                        }
                                    });
                });
    }

    private void startSmsCountdown() {
        if (smsTimer != null) {
            smsTimer.cancel();
        }
        binding.btnSendSms.setEnabled(false);
        smsTimer =
                new CountDownTimer(60_000, 1_000) {
                    @Override
                    public void onTick(long ms) {
                        binding.btnSendSms.setText((ms / 1000) + "s");
                    }

                    @Override
                    public void onFinish() {
                        binding.btnSendSms.setEnabled(true);
                        binding.btnSendSms.setText("获取短信");
                    }
                };
        smsTimer.start();
    }

    private void startEmailCountdown() {
        if (emailTimer != null) {
            emailTimer.cancel();
        }
        binding.btnSendEmail.setEnabled(false);
        emailTimer =
                new CountDownTimer(60_000, 1_000) {
                    @Override
                    public void onTick(long ms) {
                        binding.btnSendEmail.setText((ms / 1000) + "s");
                    }

                    @Override
                    public void onFinish() {
                        binding.btnSendEmail.setEnabled(true);
                        binding.btnSendEmail.setText("获取邮箱码");
                    }
                };
        emailTimer.start();
    }

    private void doLogin() {
        int mode = binding.toggleLoginMode.getCheckedButtonId();
        if (mode == R.id.mode_password) {
            if (txt(binding.inputAccount).isEmpty()) {
                binding.textHint.setText("请输入账号");
                return;
            }
            if (txt(binding.inputPassword).isEmpty()) {
                binding.textHint.setText("请输入密码");
                return;
            }
            if (passwordCodeEnabled && txt(binding.inputPwCaptcha).isEmpty()) {
                binding.textHint.setText("请输入图片验证码");
                return;
            }
            String coode = passwordCodeEnabled ? txt(binding.inputPwCaptcha) : "";
            io.execute(
                    () -> {
                        DemoApiResult r =
                                BsphpMobileApi.get(requireContext())
                                        .loginPassword(
                                                txt(binding.inputAccount),
                                                txt(binding.inputPassword),
                                                coode);
                        requireActivity()
                                .runOnUiThread(
                                        () -> {
                                            binding.textHint.setText(r.message);
                                            if (r.code != null
                                                    && (r.code == 1011 || r.code == 9908)) {
                                                if (getActivity() instanceof AuthHost) {
                                                    ((AuthHost) getActivity()).onLoginSuccess();
                                                }
                                            }
                                        });
                    });
            return;
        }
        if (mode == R.id.mode_sms) {
            if (!Validation.isPhone(txt(binding.inputPhone))) {
                binding.textHint.setText("手机号格式不正确");
                return;
            }
            if (!hasSentOtp) {
                binding.textHint.setText("请先发送短信验证码");
                return;
            }
            if (txt(binding.inputSmsCode).length() < 4) {
                binding.textHint.setText("请输入短信验证码");
                return;
            }
            io.execute(
                    () -> {
                        DemoApiResult r =
                                BsphpMobileApi.get(requireContext())
                                        .loginSms(
                                                txt(binding.inputPhone),
                                                "86",
                                                txt(binding.inputSmsCode),
                                                txt(binding.inputSmsImgCaptcha));
                        requireActivity()
                                .runOnUiThread(
                                        () -> {
                                            binding.textHint.setText(r.message);
                                            if (r.code != null
                                                    && (r.code == 1011 || r.code == 9908)) {
                                                if (getActivity() instanceof AuthHost) {
                                                    ((AuthHost) getActivity()).onLoginSuccess();
                                                }
                                            }
                                        });
                    });
            return;
        }
        if (!Validation.isEmail(txt(binding.inputEmail))) {
            binding.textHint.setText("邮箱格式不正确");
            return;
        }
        if (!hasSentOtp) {
            binding.textHint.setText("请先发送邮箱验证码");
            return;
        }
        if (txt(binding.inputEmailCode).length() < 4) {
            binding.textHint.setText("请输入邮箱验证码");
            return;
        }
        io.execute(
                () -> {
                    DemoApiResult r =
                            BsphpMobileApi.get(requireContext())
                                    .loginEmail(
                                            txt(binding.inputEmail),
                                            txt(binding.inputEmailCode),
                                            txt(binding.inputEmailImgCaptcha));
                    requireActivity()
                            .runOnUiThread(
                                    () -> {
                                        binding.textHint.setText(r.message);
                                        if (r.code != null && (r.code == 1011 || r.code == 9908)) {
                                            if (getActivity() instanceof AuthHost) {
                                                ((AuthHost) getActivity()).onLoginSuccess();
                                            }
                                        }
                                    });
                });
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
