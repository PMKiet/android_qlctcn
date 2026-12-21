package com.example.qlctcn;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class AllTransactionsActivity extends AppCompatActivity {

    private final List<GiaoDich> allList = new ArrayList<>();
    private final List<GiaoDich> showList = new ArrayList<>();
    private final List<String> categoryOptions = new ArrayList<>();
    private final List<String> monthOptions = new ArrayList<>();

    private GiaoDichAdapter adapter;
    private ArrayAdapter<String> categoryAdapter;
    private ArrayAdapter<String> monthAdapter;

    private DatabaseHelper dbHelper;
    private String userId;
    private String currentFilter = "ALL";

    private EditText edtSearch;
    private Spinner spnFilterCategory, spnFilterMonth;
    private Button btnFilterAll, btnFilterChi, btnFilterThu;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_transactions);

        dbHelper = new DatabaseHelper();
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        userId = pref.getString("userId", "");

        ImageButton btnBack = findViewById(R.id.btnBackAll);
        edtSearch = findViewById(R.id.edtSearchTransaction);
        spnFilterCategory = findViewById(R.id.spnFilterCategory);
        spnFilterMonth = findViewById(R.id.spnFilterMonth);
        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterChi = findViewById(R.id.btnFilterChi);
        btnFilterThu = findViewById(R.id.btnFilterThu);
        tvEmpty = findViewById(R.id.tvEmptyAllTransactions);
        RecyclerView rvAll = findViewById(R.id.rvAllTransactions);

        btnBack.setOnClickListener(v -> finish());

        categoryOptions.add("Tất cả danh mục");
        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categoryOptions);
        spnFilterCategory.setAdapter(categoryAdapter);

        monthOptions.add("Tất cả tháng");
        monthAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, monthOptions);
        spnFilterMonth.setAdapter(monthAdapter);

        rvAll.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GiaoDichAdapter(showList, new GiaoDichAdapter.OnTransactionActionListener() {
            @Override
            public void onEditClick(GiaoDich item) {
                Intent intent = new Intent(AllTransactionsActivity.this, AddTransactionActivity.class);
                intent.putExtra("edit_id", item.getId());
                intent.putExtra("edit_title", item.getTenGiaoDich());
                intent.putExtra("edit_amount", item.getSoTien());
                intent.putExtra("edit_type", item.getLoaiGiaoDich());
                intent.putExtra("edit_date", item.getNgayGiaoDich());
                intent.putExtra("edit_note", item.getGhiChu());
                intent.putExtra("edit_category", item.getMaDanhMuc());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(GiaoDich item) {
                new AlertDialog.Builder(AllTransactionsActivity.this)
                        .setTitle("Xóa giao dịch")
                        .setMessage("Bạn chắc chắn muốn xóa \"" + item.getTenGiaoDich() + "\"?")
                        .setNegativeButton("Hủy", null)
                        .setPositiveButton("Xóa", (d, w) ->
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
                                }))
                        .show();
            }
        });
        rvAll.setAdapter(adapter);

        btnFilterAll.setOnClickListener(v -> {
            currentFilter = "ALL";
            updateTypeButtonUI();
            applyFilter();
        });
        btnFilterChi.setOnClickListener(v -> {
            currentFilter = "CHI";
            updateTypeButtonUI();
            applyFilter();
        });
        btnFilterThu.setOnClickListener(v -> {
            currentFilter = "THU";
            updateTypeButtonUI();
            applyFilter();
        });

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        AdapterView.OnItemSelectedListener spinnerListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilter();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        };
        spnFilterCategory.setOnItemSelectedListener(spinnerListener);
        spnFilterMonth.setOnItemSelectedListener(spinnerListener);

        updateTypeButtonUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAll();
    }

    private void updateTypeButtonUI() {
        btnFilterAll.setBackgroundColor(Color.parseColor("ALL".equals(currentFilter) ? "#16A34A" : "#E5E7EB"));
        btnFilterAll.setTextColor(Color.parseColor("ALL".equals(currentFilter) ? "#FFFFFF" : "#374151"));

        btnFilterChi.setBackgroundColor(Color.parseColor("CHI".equals(currentFilter) ? "#DC2626" : "#FDE8E8"));
        btnFilterChi.setTextColor(Color.parseColor("CHI".equals(currentFilter) ? "#FFFFFF" : "#DC2626"));

        btnFilterThu.setBackgroundColor(Color.parseColor("THU".equals(currentFilter) ? "#059669" : "#ECFDF5"));
        btnFilterThu.setTextColor(Color.parseColor("THU".equals(currentFilter) ? "#FFFFFF" : "#059669"));
    }

    private void loadAll() {
        if (userId.isEmpty()) return;
        dbHelper.layTheoDieuKien("GiaoDich", "ma_nguoi_dung", userId, new DatabaseHelper.GetListCallback() {
            @Override
            public void onLoaded(List<DocumentSnapshot> documents) {
                allList.clear();
                Set<String> catSet = new LinkedHashSet<>();
                List<String> monthList = new ArrayList<>();

                for (DocumentSnapshot doc : documents) {
                    Long soTien = doc.getLong("so_tien");
                    String dm = doc.getString("ma_danh_muc");
                    String ngay = doc.getString("ngay_giao_dich");

                    if (dm != null && !dm.isEmpty()) {
                        catSet.add(dm);
                    }
                    if (ngay != null && ngay.length() >= 7) {
                        String ym = ngay.substring(0, 7);
                        if (!monthList.contains(ym)) {
                            monthList.add(ym);
                        }
                    }

                    allList.add(new GiaoDich(
                            doc.getId(),
                            doc.getString("ten_giao_dich"),
                            soTien != null ? soTien : 0,
                            doc.getString("loai_giao_dich"),
                            ngay != null ? ngay : "",
                            doc.getString("ghi_chu"),
                            dm != null ? dm : "",
                            userId
                    ));
                }

                String prevCat = spnFilterCategory.getSelectedItem() != null
                        ? spnFilterCategory.getSelectedItem().toString() : "Tất cả danh mục";
                categoryOptions.clear();
                categoryOptions.add("Tất cả danh mục");
                categoryOptions.addAll(catSet);
                categoryAdapter.notifyDataSetChanged();
                int catIdx = categoryOptions.indexOf(prevCat);
                if (catIdx >= 0) spnFilterCategory.setSelection(catIdx);

                Collections.sort(monthList, Collections.reverseOrder());
                String prevMonth = spnFilterMonth.getSelectedItem() != null
                        ? spnFilterMonth.getSelectedItem().toString() : "Tất cả tháng";
                monthOptions.clear();
                monthOptions.add("Tất cả tháng");
                monthOptions.addAll(monthList);
                monthAdapter.notifyDataSetChanged();
                int monthIdx = monthOptions.indexOf(prevMonth);
                if (monthIdx >= 0) spnFilterMonth.setSelection(monthIdx);

                applyFilter();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(AllTransactionsActivity.this, "Lỗi: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyFilter() {
        String keyword = edtSearch.getText().toString().trim().toLowerCase();
        String selectedCategory = spnFilterCategory.getSelectedItem() != null
                ? spnFilterCategory.getSelectedItem().toString() : "Tất cả danh mục";
        String selectedMonth = spnFilterMonth.getSelectedItem() != null
                ? spnFilterMonth.getSelectedItem().toString() : "Tất cả tháng";

        showList.clear();
        for (GiaoDich g : allList) {
            boolean matchType = "ALL".equals(currentFilter)
                    || currentFilter.equalsIgnoreCase(g.getLoaiGiaoDich());

            boolean matchKeyword = keyword.isEmpty()
                    || (g.getTenGiaoDich() != null && g.getTenGiaoDich().toLowerCase().contains(keyword));

            boolean matchCategory = "Tất cả danh mục".equals(selectedCategory)
                    || selectedCategory.equalsIgnoreCase(g.getMaDanhMuc());

            boolean matchMonth = "Tất cả tháng".equals(selectedMonth)
                    || (g.getNgayGiaoDich() != null && g.getNgayGiaoDich().startsWith(selectedMonth));

            if (matchType && matchKeyword && matchCategory && matchMonth) {
                showList.add(g);
            }
        }
        tvEmpty.setVisibility(showList.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.notifyDataSetChanged();
    }
}
