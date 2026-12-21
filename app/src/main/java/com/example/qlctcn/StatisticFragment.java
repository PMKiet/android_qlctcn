package com.example.qlctcn;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.DocumentSnapshot;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StatisticFragment extends Fragment {

    private TextView tvStatIncome, tvStatExpense, tvStatBalance, tvRatio, tvCategorySummary;
    private ProgressBar progressRatio;
    private DatabaseHelper dbHelper;
    private String userId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_statistic, container, false);

        dbHelper = new DatabaseHelper();
        SharedPreferences pref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = pref.getString("userId", "");

        tvStatIncome = view.findViewById(R.id.tvStatIncome);
        tvStatExpense = view.findViewById(R.id.tvStatExpense);
        tvStatBalance = view.findViewById(R.id.tvStatBalance);
        tvRatio = view.findViewById(R.id.tvRatio);
        tvCategorySummary = view.findViewById(R.id.tvCategorySummary);
        progressRatio = view.findViewById(R.id.progressRatio);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStats();
    }

    private void loadStats() {
        if (userId.isEmpty()) return;

        dbHelper.layTheoDieuKien("GiaoDich", "ma_nguoi_dung", userId, new DatabaseHelper.GetListCallback() {
            @Override
            public void onLoaded(List<DocumentSnapshot> documents) {
                if (!isAdded()) return;
                long thu = 0, chi = 0;
                Map<String, Long> byCategory = new HashMap<>();

                for (DocumentSnapshot doc : documents) {
                    String loai = doc.getString("loai_giao_dich");
                    Long tienObj = doc.getLong("so_tien");
                    long tien = tienObj != null ? tienObj : 0;
                    String dm = doc.getString("ma_danh_muc");
                    if (dm == null || dm.isEmpty()) dm = "Khác";

                    if ("THU".equalsIgnoreCase(loai)) {
                        thu += tien;
                    } else {
                        chi += tien;
                        byCategory.put(dm, byCategory.getOrDefault(dm, 0L) + tien);
                    }
                }

                NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
                tvStatIncome.setText(nf.format(thu) + " đ");
                tvStatExpense.setText(nf.format(chi) + " đ");
                tvStatBalance.setText(nf.format(thu - chi) + " đ");

                int percent = thu > 0 ? (int) Math.min((chi * 100) / thu, 100) : (chi > 0 ? 100 : 0);
                progressRatio.setProgress(percent);
                tvRatio.setText("Tỷ lệ chi / thu: " + percent + "%");

                StringBuilder sb = new StringBuilder();
                if (byCategory.isEmpty()) {
                    sb.append("Chưa có dữ liệu chi tiêu.");
                } else {
                    for (Map.Entry<String, Long> e : byCategory.entrySet()) {
                        sb.append("• ").append(e.getKey()).append(": ")
                                .append(nf.format(e.getValue())).append(" đ ");
                    }
                }
                tvCategorySummary.setText(sb.toString().trim());
            }

            @Override
            public void onError(String error) {}
        });
    }
}
