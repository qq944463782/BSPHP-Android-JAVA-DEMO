package com.bsphp.android.login;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.bsphp.android.login.databinding.ActivityMainTabsBinding;
import com.google.android.material.navigation.NavigationBarView;

public class MainTabsActivity extends AppCompatActivity {

    private ActivityMainTabsBinding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainTabsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.bottomNav.setOnItemSelectedListener(
                (NavigationBarView.OnItemSelectedListener)
                        item -> {
                            int id = item.getItemId();
                            if (id == R.id.nav_home) {
                                show(new HomeFragment(), "首页");
                                return true;
                            }
                            if (id == R.id.nav_cart) {
                                show(new CartFragment(), "购物车");
                                return true;
                            }
                            if (id == R.id.nav_profile) {
                                show(new ProfileFragment(), "我的");
                                return true;
                            }
                            return false;
                        });

        if (savedInstanceState == null) {
            binding.bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    private void show(@NonNull Fragment f, String title) {
        binding.toolbar.setTitle(title);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.main_fragment_container, f)
                .commit();
    }

    public void selectHomeTab() {
        binding.bottomNav.setSelectedItemId(R.id.nav_home);
    }

    public void exitToAuth() {
        startActivity(new Intent(this, AuthActivity.class));
        finish();
    }
}
