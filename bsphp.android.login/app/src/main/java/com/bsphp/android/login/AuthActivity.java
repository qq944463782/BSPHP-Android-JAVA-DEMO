package com.bsphp.android.login;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.bsphp.android.login.databinding.ActivityAuthBinding;
import com.google.android.material.tabs.TabLayoutMediator;

public class AuthActivity extends AppCompatActivity implements AuthHost {

    private ActivityAuthBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.viewPager.setAdapter(
                new FragmentStateAdapter(this) {
                    @NonNull
                    @Override
                    public Fragment createFragment(int position) {
                        if (position == 0) {
                            return new LoginTabFragment();
                        }
                        if (position == 1) {
                            return new RegisterTabFragment();
                        }
                        return new ForgotTabFragment();
                    }

                    @Override
                    public int getItemCount() {
                        return 3;
                    }
                });

        new TabLayoutMediator(
                        binding.tabLayout,
                        binding.viewPager,
                        (tab, position) ->
                                tab.setText(
                                        position == 0
                                                ? "登录"
                                                : position == 1 ? "注册" : "找回密码"))
                .attach();
    }

    @Override
    public void onLoginSuccess() {
        startActivity(new Intent(this, MainTabsActivity.class));
        finish();
    }
}
