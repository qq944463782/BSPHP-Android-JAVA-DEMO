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

import com.bsphp.android.login.databinding.FragmentRegisterTabBinding;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegisterTabFragment extends Fragment {

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private FragmentRegisterTabBinding binding;
    private boolean registerCodeEnabled;
    private boolean hasSentOtp;
    private CountDownTimer smsTimer;
    private CountDownTimer emailTimer;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterTabBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.toggleRegMode.addOnButtonCheckedListener(this::onModeChanged);
        showPanel(R.id.mode_password);

        binding.btnRefreshPwCaptcha.setOnClickListener(v -> loadCaptcha(binding.imgCaptchaPw));
        binding.btnRefreshSmsCaptcha.setOnClickListener(v -> loadCaptcha(binding.imgCaptchaSms));
        binding.btnRefreshEmailCaptcha.setOnClickListener(v -> loadCaptcha(binding.imgCaptchaEmail));
        binding.btnSendSms.setOnClickListener(v -> sendSms());
        binding.btnSendEmail.setOnClickListener(v -> sendEmail());
        binding.btnRegister.setOnClickListener(v -> doRegister());

        io.execute(
                () -> {
                    boolean en =
                            BsphpMobileApi.get(requireContext()).isCodeEnabled(OtpScene.register);
                    requireActivity()
                            .runOnUiThread(
                                    () -> {
                                        registerCodeEnabled = en;
                                        binding.rowPwCaptcha.setVisibility(
                                                en ? View.VISIBLE : View.GONE);
                                        loadCaptcha(binding.imgCaptchaPw);
                                    });
                });
        loadCaptcha(binding.imgCaptchaSms);
        loadCaptcha(binding.imgCaptchaEmail);
    }

    private void onModeChanged(MaterialButtonToggleGroup g, int id, boolean checked) {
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
                                        String u = p.first;
                                        String sep = u.contains("?") ? "&" : "?";
                                        Glide.with(this)
                                                .load(u + sep + "_=" + System.currentTimeMillis())
                                                .into(target);
                                    });
                });
    }

    private static String txt(com.google.android.material.textfield.TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    private String mibaoQuestion() {
        Object o = binding.spinnerMibao.getSelectedItem();
        return o != null ? o.toString() : "";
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
                                            OtpScene.register,
                                            txt(binding.inputPhone),
                                            "86",
                                            coode);
                    requireActivity()
                            .runOnUiThread(
                                    () -> {
                                        binding.textHint.setText(r.message);
                                        binding.textHint.setTextColor(Color.RED);
                                        hasSentOtp = (r.code != null && r.code == 200);
                                        if (hasSentOtp) {
                                            startSmsCd();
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
                                    .sendEmailCode(OtpScene.register, txt(binding.inputEmail), coode);
                    requireActivity()
                            .runOnUiThread(
                                    () -> {
                                        binding.textHint.setText(r.message);
                                        binding.textHint.setTextColor(Color.RED);
                                        hasSentOtp = (r.code != null && r.code == 200);
                                        if (hasSentOtp) {
                                            startEmailCd();
                                        }
                                    });
                });
    }

    private void startSmsCd() {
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

    private void startEmailCd() {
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

    private void doRegister() {
        int mode = binding.toggleRegMode.getCheckedButtonId();
        if (mode == R.id.mode_password) {
            if (txt(binding.inputAccount).isEmpty()) {
                binding.textHint.setText("请输入账号");
                return;
            }
            if (!txt(binding.inputPassword).equals(txt(binding.inputPassword2))) {
                binding.textHint.setText("两次密码不一致");
                return;
            }
            if (txt(binding.inputMibaoAnswer).isEmpty()) {
                binding.textHint.setText("请填写密保答案");
                return;
            }
            if (registerCodeEnabled && txt(binding.inputPwCaptcha).isEmpty()) {
                binding.textHint.setText("请输入图片验证码");
                return;
            }
            String coode = registerCodeEnabled ? txt(binding.inputPwCaptcha) : "";
            io.execute(
                    () -> {
                        DemoApiResult r =
                                BsphpMobileApi.get(requireContext())
                                        .registerPassword(
                                                txt(binding.inputAccount),
                                                txt(binding.inputPassword),
                                                txt(binding.inputPassword2),
                                                coode,
                                                txt(binding.inputRegMobile),
                                                mibaoQuestion(),
                                                txt(binding.inputMibaoAnswer),
                                                txt(binding.inputQq),
                                                txt(binding.inputMail),
                                                txt(binding.inputExtension));
                        requireActivity()
                                .runOnUiThread(
                                        () -> {
                                            binding.textHint.setText(r.message);
                                            binding.textHint.setTextColor(
                                                    r.message != null && r.message.contains("成功")
                                                            ? Color.parseColor("#2E7D32")
                                                            : Color.RED);
                                        });
                    });
            return;
        }
        if (mode == R.id.mode_sms) {
            if (txt(binding.inputSmsUser).isEmpty()) {
                binding.textHint.setText("请输入注册账号");
                return;
            }
            if (!txt(binding.inputSmsPwd).equals(txt(binding.inputSmsPwd2))) {
                binding.textHint.setText("两次密码不一致");
                return;
            }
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
                                        .registerSms(
                                                txt(binding.inputSmsUser),
                                                txt(binding.inputPhone),
                                                "86",
                                                txt(binding.inputSmsCode),
                                                txt(binding.inputSmsPwd),
                                                txt(binding.inputSmsPwd2),
                                                txt(binding.inputSmsImgCaptcha));
                        requireActivity()
                                .runOnUiThread(
                                        () -> {
                                            binding.textHint.setText(r.message);
                                            binding.textHint.setTextColor(
                                                    r.message != null && r.message.contains("成功")
                                                            ? Color.parseColor("#2E7D32")
                                                            : Color.RED);
                                        });
                    });
            return;
        }
        if (txt(binding.inputEmailUser).isEmpty()) {
            binding.textHint.setText("请输入注册账号");
            return;
        }
        if (!txt(binding.inputEmailPwd).equals(txt(binding.inputEmailPwd2))) {
            binding.textHint.setText("两次密码不一致");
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
                                    .registerEmail(
                                            txt(binding.inputEmailUser),
                                            txt(binding.inputEmail),
                                            txt(binding.inputEmailCode),
                                            txt(binding.inputEmailPwd),
                                            txt(binding.inputEmailPwd2),
                                            txt(binding.inputEmailImgCaptcha));
                    requireActivity()
                            .runOnUiThread(
                                    () -> {
                                        binding.textHint.setText(r.message);
                                        binding.textHint.setTextColor(
                                                r.message != null && r.message.contains("成功")
                                                        ? Color.parseColor("#2E7D32")
                                                        : Color.RED);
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
