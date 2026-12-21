package com.example.qlctcn;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AllTransactionsActivity extends AppCompatActivity {

    private final List<GiaoDich> allList = new ArrayList<>();
    private final List<GiaoDich> showList = new ArrayList<>();
    private GiaoDichAdapter adapter;
    private DatabaseHelper dbHelper;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_transactions);

        dbHelper = new DatabaseHelper();
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = pref.getString("userId", "");

        ImageButton btnBack = findViewById(R.id.btnBackAll);
        Button btnFilterAll = findViewById(R.id.btnFilterAll);
        Button btnFilterChi = findViewById(R.id.btnFilterChi);
        Button btnFilterThu = findViewById(R.id.btnFilterThu);
        RecyclerView rvAll = findViewById(R.id.rvAllTransactions);

        btnBack.setOnClickListener(v -> finish());

        rvAll.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GiaoDichAdapter(showList, item -> {
            dbHelper.xoaItem("GiaoDich", item.getId(), new DatabaseHelper.ActionCallback() {
                @Override
                public void onSuccess() {
                    Toast.makeText(AllTransactionsActivity.this, "Đã xóa!", Toast.LENGTH_SHORT).show();
                    loadAll();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(AllTransactionsActivity.this, "Lỗi: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });
        rvAll.setAdapter(adapter);

        btnFilterAll.setOnClickListener(v -> applyFilter("ALL"));
        btnFilterChi.setOnClickListener(v -> applyFilter("CHI"));
        btnFilterThu.setOnClickListener(v -> applyFilter("THU"));

        loadAll();
    }

    private void loadAll() {
        dbHelper.layTheoDieuKien("GiaoDich", "ma_nguoi_dung", userId, new DatabaseHelper.GetListCallback() {
            @Override
            public void onLoaded(List<DocumentSnapshot> documents) {
                allList.clear();
                for (DocumentSnapshot doc : documents) {
                    Long soTien = doc.getLong("so_tien");
                    allList.add(new GiaoDich(
                            doc.getId(),
                            doc.getString("ten_giao_dich"),
                            soTien != null ? soTien : 0,
                            doc.getString("loai_giao_dich"),
                            doc.getString("ngay_giao_dich"),
                            doc.getString("ghi_chu"),
                            doc.getString("ma_danh_muc"),
                            userId
                    ));
                }
                applyFilter("ALL");
            }

            @Override
            public void onError(String error) {
                Toast.makeText(AllTransactionsActivity.this, "Lỗi: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyFilter(String type) {
        showList.clear();
        for (GiaoDich g : allList) {
            if ("ALL".equals(type) || type.equalsIgnoreCase(g.getLoaiGiaoDich())) {
                showList.add(g);
            }
        }
        adapter.notifyDataSetChanged();
    }
}
