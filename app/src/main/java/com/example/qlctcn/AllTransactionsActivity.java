package com.example.qlctcn;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AllTransactionsActivity extends AppCompatActivity {

    private Spinner spnMonth, spnCategory;
    private EditText edtSearch;
    private GiaoDichAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_transactions);

        findViewById(R.id.btnBackAllTx).setOnClickListener(v -> finish());
        spnMonth = findViewById(R.id.spnAllMonth);
        spnCategory = findViewById(R.id.spnAllCategory);
        edtSearch = findViewById(R.id.edtSearchAllTx);
        RecyclerView rv = findViewById(R.id.rvAllTransactions);

        String[] dsThang = {"Tất cả tháng", "11/2026", "12/2026", "10/2026"};
        spnMonth.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, dsThang));

        List<String> dsDanhMucLoc = new ArrayList<>();
        dsDanhMucLoc.add("Tất cả danh mục");
        dsDanhMucLoc.addAll(DuLieuTam.danhSachDanhMuc);
        spnCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, dsDanhMucLoc));

        rv.setLayoutManager(new LinearLayoutManager(this));
        // Thay dòng: adapter = new GiaoDichAdapter(DuLieuTam.danhSachGiaoDich);
        // Bằng dòng này:
        adapter = new GiaoDichAdapter(DuLieuTam.danhSachGiaoDich, this::locTatCa);
        rv.setAdapter(adapter);

        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                locTatCa();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        spnMonth.setOnItemSelectedListener(listener);
        spnCategory.setOnItemSelectedListener(listener);

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                locTatCa();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void locTatCa() {
        String thangChon = spnMonth.getSelectedItem().toString();
        String danhMucChon = spnCategory.getSelectedItem().toString();
        String tuKhoa = edtSearch.getText().toString().trim().toLowerCase();

        List<GiaoDich> ketQua = new ArrayList<>();
        for (GiaoDich gd : DuLieuTam.danhSachGiaoDich) {
            boolean khopThang = thangChon.equals("Tất cả tháng") || gd.thangNam.equals(thangChon);
            boolean khopDanhMuc = danhMucChon.equals("Tất cả danh mục") || gd.danhMuc.equals(danhMucChon);
            boolean khopTuKhoa = tuKhoa.isEmpty() || gd.tenGiaoDich.toLowerCase().contains(tuKhoa);

            if (khopThang && khopDanhMuc && khopTuKhoa) {
                ketQua.add(gd);
            }
        }
        adapter.capNhatDanhSach(ketQua);
    }

    @Override
    protected void onResume() {
        super.onResume();
        locTatCa();
    }
}