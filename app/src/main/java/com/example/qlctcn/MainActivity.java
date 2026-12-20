package com.example.qlctcn;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView navView = findViewById(R.id.nav_view);

        // Mặc định mở trang Giao dịch (Trang chủ) khi vừa vào app
        if (savedInstanceState == null) {
            loadFragment(new TransactionFragment());
        }

        // Bắt sự kiện bấm vào từng mục trên Bottom Navigation
        navView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_transaction) {
                loadFragment(new TransactionFragment());
                return true;
            } else if (id == R.id.nav_statistic) {
                loadFragment(new StatisticFragment());
                return true;
            } else if (id == R.id.nav_budget) {
                loadFragment(new BudgetFragment());
                return true;
            } else if (id == R.id.nav_profile) {
                loadFragment(new ProfileFragment());
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}