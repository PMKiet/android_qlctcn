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

        openFragment(new TransactionFragment());

        navView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_transaction) {
                openFragment(new TransactionFragment());
                return true;
            } else if (id == R.id.nav_budget) {
                openFragment(new BudgetFragment());
                return true;
            } else if (id == R.id.nav_category) {
                openFragment(new CategoryFragment());
                return true;
            } else if (id == R.id.nav_statistic) {
                openFragment(new StatisticFragment());
                return true;
            } else if (id == R.id.nav_profile) {
                openFragment(new ProfileFragment());
                return true;
            }
            return false;
        });
    }

    private void openFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, fragment)
                .commit();
    }
}
