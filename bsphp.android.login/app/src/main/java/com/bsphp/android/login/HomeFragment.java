package com.bsphp.android.login;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bsphp.android.login.databinding.FragmentHomeBinding;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeFragment extends Fragment {

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private FragmentHomeBinding binding;

    // 首页直达链接（对应卡密相关地址）
    private static final String RENEW_URL_BASE =
            "https://demo.bsphp.com/index.php?m=webapi&c=salecard_renew&a=index&daihao=8888888";
    private static final String GEN_URL =
            "https://demo.bsphp.com/index.php?m=webapi&c=salecard_gencard&a=index&daihao=8888888";
    private static final String STOCK_URL =
            "https://demo.bsphp.com/index.php?m=webapi&c=salecard_salecard&a=index&daihao=8888888";

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.btnGg.setOnClickListener(v -> run("公告", () -> BsphpMobileApi.get(requireContext()).getNotice()));
        binding.btnDate.setOnClickListener(
                v -> run("服务器时间", () -> BsphpMobileApi.get(requireContext()).getServerDate()));
        binding.btnUrl.setOnClickListener(
                v -> run("预设URL", () -> BsphpMobileApi.get(requireContext()).getPresetURL()));
        binding.btnWeburl.setOnClickListener(
                v -> run("Web地址", () -> BsphpMobileApi.get(requireContext()).getWebURL()));
        binding.btnGlobal.setOnClickListener(
                v -> run("全局配置", () -> BsphpMobileApi.get(requireContext()).getGlobalInfo()));
        binding.btnV.setOnClickListener(
                v -> run("版本", () -> BsphpMobileApi.get(requireContext()).getVersion()));
        binding.btnMiao.setOnClickListener(
                v -> run("软件描述", () -> BsphpMobileApi.get(requireContext()).getSoftInfo()));

        binding.btnRenew.setOnClickListener(
                v -> openUrl("续费地址", RENEW_URL_BASE));
        binding.btnGen.setOnClickListener(v -> openUrl("生成卡密地址", GEN_URL));
        binding.btnStock.setOnClickListener(v -> openUrl("库存地址", STOCK_URL));
    }

    private void openUrl(String title, String url) {
        if (binding == null) {
            return;
        }
        binding.textHomeStatus.setText(title);
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }

    private void run(String title, java.util.concurrent.Callable<DemoApiResult> action) {
        io.execute(
                () -> {
                    try {
                        DemoApiResult r = action.call();
                        requireActivity()
                                .runOnUiThread(
                                        () ->
                                                binding.textHomeStatus.setText(
                                                        title + "：" + r.message));
                    } catch (Exception e) {
                        requireActivity()
                                .runOnUiThread(
                                        () ->
                                                binding.textHomeStatus.setText(
                                                        title + "：" + e.getMessage()));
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
