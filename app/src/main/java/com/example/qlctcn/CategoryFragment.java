package com.example.qlctcn;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CategoryFragment extends Fragment {

    private final List<DanhMuc> allList = new ArrayList<>();
    private final List<DanhMuc> showList = new ArrayList<>();
    private DanhMucAdapter adapter;
    private DatabaseHelper dbHelper;
    private String userId;
    private TextView tvEmpty;
    private EditText edtSearch;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category, container, false);

        dbHelper = new DatabaseHelper();
        SharedPreferences pref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = pref.getString("userId", "");

        tvEmpty = view.findViewById(R.id.tvEmptyCategories);
        edtSearch = view.findViewById(R.id.edtSearchCategory);
        RecyclerView rv = view.findViewById(R.id.rvCategories);
        Button btnAdd = view.findViewById(R.id.btnAddNewCategory);

        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new DanhMucAdapter(showList, new DanhMucAdapter.OnCategoryActionListener() {
            @Override
            public void onEdit(DanhMuc item) {
                showCategoryDialog(item);
            }

            @Override
            public void onDelete(DanhMuc item) {
                new AlertDialog.Builder(getContext())
                        .setTitle("Xóa danh mục")
                        .setMessage("Bạn chắc chắn muốn xóa danh mục " + item.getTenDanhMuc() + "?")
                        .setNegativeButton("Hủy", null)
                        .setPositiveButton("Xóa", (d, w) ->
                                dbHelper.xoaItem("DanhMuc", item.getId(), new DatabaseHelper.ActionCallback() {
                                    @Override
                                    public void onSuccess() {
                                        Toast.makeText(getContext(), "Đã xóa danh mục!", Toast.LENGTH_SHORT).show();
                                        loadCategories();
                                    }

                                    @Override
                                    public void onError(String error) {
                                        Toast.makeText(getContext(), "Lỗi: " + error, Toast.LENGTH_SHORT).show();
                                    }
                                }))
                        .show();
            }
        });
        rv.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> showCategoryDialog(null));

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadCategories();
        return view;
    }

    private void loadCategories() {
        if (userId.isEmpty()) return;
        dbHelper.layTheoDieuKien("DanhMuc", "ma_nguoi_dung", userId, new DatabaseHelper.GetListCallback() {
            @Override
            public void onLoaded(List<DocumentSnapshot> documents) {
                if (!isAdded()) return;
                allList.clear();
                for (DocumentSnapshot doc : documents) {
                    String ten = doc.getString("ten_danh_muc");
                    allList.add(new DanhMuc(doc.getId(), ten != null ? ten : "", userId));
                }
                filter(edtSearch.getText().toString());
            }

            @Override
            public void onError(String error) {
                if (isAdded()) {
                    Toast.makeText(getContext(), "Lỗi tải danh mục: " + error, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void filter(String query) {
        String q = query.trim().toLowerCase();
        showList.clear();
        for (DanhMuc dm : allList) {
            if (q.isEmpty() || dm.getTenDanhMuc().toLowerCase().contains(q)) {
                showList.add(dm);
            }
        }
        tvEmpty.setVisibility(showList.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.notifyDataSetChanged();
    }

    private void showCategoryDialog(DanhMuc existing) {
        EditText edt = new EditText(getContext());
        edt.setHint("Nhập tên danh mục (VD: Ăn uống)");
        edt.setTextColor(Color.parseColor("#111827"));
        edt.setHintTextColor(Color.parseColor("#6B7280"));
        edt.setPadding(40, 30, 40, 30);
        if (existing != null) edt.setText(existing.getTenDanhMuc());

        new AlertDialog.Builder(getContext())
                .setTitle(existing != null ? "Sửa danh mục" : "Thêm danh mục mới")
                .setView(edt)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (d, w) -> {
                    String name = edt.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(getContext(), "Tên danh mục không được để trống!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Map<String, Object> data = new HashMap<>();
                    data.put("ten_danh_muc", name);
                    data.put("ma_nguoi_dung", userId);

                    DatabaseHelper.ActionCallback cb = new DatabaseHelper.ActionCallback() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(getContext(), existing != null ? "Đã cập nhật!" : "Đã thêm danh mục!", Toast.LENGTH_SHORT).show();
                            loadCategories();
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(getContext(), "Lỗi: " + error, Toast.LENGTH_SHORT).show();
                        }
                    };

                    if (existing != null) {
                        dbHelper.suaItem("DanhMuc", existing.getId(), data, cb);
                    } else {
                        dbHelper.themItem("DanhMuc", data, cb);
                    }
                })
                .show();
    }
}
