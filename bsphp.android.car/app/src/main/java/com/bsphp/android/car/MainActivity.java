package com.bsphp.android.car;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.bsphp.android.car.api.BsphpApiResult;
import com.bsphp.android.car.databinding.ActivityMainBinding;
import com.google.android.material.navigation.NavigationBarView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setTitle(R.string.app_name);

        binding.bottomNav.setOnItemSelectedListener(
                (NavigationBarView.OnItemSelectedListener)
                        item -> {
                            int id = item.getItemId();
                            if (id == R.id.nav_card) {
                                showFragment(new CardModeFragment());
                                return true;
                            }
                            if (id == R.id.nav_machine) {
                                showFragment(new MachineModeFragment());
                                return true;
                            }
                            return false;
                        });

        if (savedInstanceState == null) {
            binding.bottomNav.setSelectedItemId(R.id.nav_card);
        }

        io.execute(
                () -> {
                    CarApp app = (CarApp) getApplication();
                    try {
                        app.client.bootstrap();
                        BsphpApiResult n = app.client.getNotice();
                        String msg = n.message();
                        if (msg == null || msg.isEmpty()) {
                            msg = "暂无公告";
                        }
                        String fm = msg;
                        main.post(
                                () -> {
                                    app.noticeMessage = fm;
                                    notifyNoticeFragments();
                                });
                    } catch (Exception e) {
                        main.post(
                                () -> {
                                    app.noticeMessage = "初始化失败（见 Logcat）";
                                    notifyNoticeFragments();
                                });
                        e.printStackTrace();
                    }
                });
    }

    private void showFragment(@NonNull Fragment f) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, f)
                .commit();
    }

    void notifyNoticeFragments() {
        for (Fragment f : getSupportFragmentManager().getFragments()) {
            if (f instanceof NoticeRefresh) {
                ((NoticeRefresh) f).refreshNotice();
            }
        }
    }

    @Override
    protected void onDestroy() {
        io.shutdown();
        super.onDestroy();
    }
}
