package com.bsphp.android.login;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bsphp.android.login.databinding.FragmentCartBinding;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CartFragment extends Fragment {

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private FragmentCartBinding binding;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentCartBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.toggleCart.addOnButtonCheckedListener(this::onCartTab);
        binding.btnPay.setOnClickListener(v -> doPay());
        binding.btnUnbind.setOnClickListener(v -> doUnbind());
        binding.btnFeedback.setOnClickListener(v -> doFeedback());
        binding.btnGoHome.setOnClickListener(
                v -> {
                    if (getActivity() instanceof MainTabsActivity) {
                        ((MainTabsActivity) getActivity()).selectHomeTab();
                    }
                });
    }

    private void onCartTab(MaterialButtonToggleGroup g, int id, boolean checked) {
        if (!checked) {
            return;
        }
        binding.panelRecharge.setVisibility(id == R.id.cart_recharge ? View.VISIBLE : View.GONE);
        binding.panelUnbind.setVisibility(id == R.id.cart_unbind ? View.VISIBLE : View.GONE);
        binding.panelFeedback.setVisibility(id == R.id.cart_feedback ? View.VISIBLE : View.GONE);
    }

    private static String t(com.google.android.material.textfield.TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    private void doPay() {
        io.execute(
                () -> {
                    try {
                        DemoApiResult r =
                                BsphpMobileApi.get(requireContext())
                                        .pay(
                                                t(binding.payUser),
                                                t(binding.payUserpwd),
                                                binding.payUserset.isChecked(),
                                                t(binding.payKa),
                                                t(binding.payKaPwd));
                        showResult(r);
                    } catch (Exception e) {
                        requireActivity()
                                .runOnUiThread(
                                        () -> binding.textCartResult.setText(String.valueOf(e)));
                    }
                });
    }

    private void doUnbind() {
        io.execute(
                () -> {
                    try {
                        DemoApiResult r =
                                BsphpMobileApi.get(requireContext())
                                        .unbind(t(binding.unbindUser), t(binding.unbindPwd));
                        showResult(r);
                    } catch (Exception e) {
                        requireActivity()
                                .runOnUiThread(
                                        () -> binding.textCartResult.setText(String.valueOf(e)));
                    }
                });
    }

    private void doFeedback() {
        io.execute(
                () -> {
                    try {
                        DemoApiResult r =
                                BsphpMobileApi.get(requireContext())
                                        .feedback(
                                                t(binding.fbUser),
                                                t(binding.fbPwd),
                                                t(binding.fbTable),
                                                t(binding.fbQq),
                                                t(binding.fbLeix),
                                                t(binding.fbText),
                                                t(binding.fbCoode));
                        showResult(r);
                    } catch (Exception e) {
                        requireActivity()
                                .runOnUiThread(
                                        () -> binding.textCartResult.setText(String.valueOf(e)));
                    }
                });
    }

    private void showResult(DemoApiResult r) {
        String code = r.code != null ? String.valueOf(r.code) : "nil";
        String body = r.message != null ? r.message : "";
        requireActivity()
                .runOnUiThread(
                        () -> binding.textCartResult.setText("code: " + code + "\n" + body));
    }

    @Override
    public void onDestroyView() {
        io.shutdown();
        binding = null;
        super.onDestroyView();
    }
}
