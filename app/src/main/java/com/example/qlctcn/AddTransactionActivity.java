package com.example.qlctcn;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AddTransactionActivity extends AppCompatActivity {

    private EditText edtAmount, edtTitle, edtDate, edtNote;
    private Button btnExpense, btnIncome;
    private Spinner spnCategory;
    private boolean isExpense = true;
    private String editId = null;
    private String editCategory = null;
    private final List<String> categoryNames = new ArrayList<>();
    private ArrayAdapter<String> categoryAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        DatabaseHelper dbHelper = new DatabaseHelper();
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userId = pref.getString("userId", "");

        TextView tvHeader = findViewById(R.id.tvAddHeader);
        ImageButton btnClose = findViewById(R.id.btnClose);
        btnExpense = findViewById(R.id.btnExpense);
        btnIncome = findViewById(R.id.btnIncome);
        edtAmount = findViewById(R.id.edtAmount);
        edtTitle = findViewById(R.id.edtTitle);
        edtDate = findViewById(R.id.edtDate);
        edtNote = findViewById(R.id.edtNote);
        spnCategory = findViewById(R.id.spnCategory);
        Button btnSave = findViewById(R.id.btnSaveTransaction);

        // Mặc định hôm nay
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        edtDate.setText(sdf.format(cal.getTime()));

        // Mặc định danh mục dự phòng
        categoryNames.addAll(Arrays.asList("Ăn uống", "Di chuyển", "Mua sắm", "Hóa đơn & Tiện ích", "Lương thưởng", "Khác"));
        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categoryNames);
        spnCategory.setAdapter(categoryAdapter);

        // Kiểm tra chế độ SỬA
        if (getIntent().hasExtra("edit_id")) {
            editId = getIntent().getStringExtra("edit_id");
            tvHeader.setText("Chỉnh sửa giao dịch");
            btnSave.setText("✓ Cập nhật giao dịch");
            edtTitle.setText(getIntent().getStringExtra("edit_title"));
            edtAmount.setText(String.valueOf(getIntent().getLongExtra("edit_amount", 0)));
            edtDate.setText(getIntent().getStringExtra("edit_date"));
            edtNote.setText(getIntent().getStringExtra("edit_note"));
            editCategory = getIntent().getStringExtra("edit_category");
            String type = getIntent().getStringExtra("edit_type");
            if ("THU".equalsIgnoreCase(type)) {
                setIncomeUI();
            } else {
                setExpenseUI();
            }
            selectCategoryInSpinner(editCategory);
        }

        // Tải thêm danh mục động từ Firestore (collection DanhMuc)
        if (!userId.isEmpty()) {
            dbHelper.layTheoDieuKien("DanhMuc", "ma_nguoi_dung", userId, new DatabaseHelper.GetListCallback() {
                @Override
                public void onLoaded(List<DocumentSnapshot> documents) {
                    if (!documents.isEmpty()) {
                        categoryNames.clear();
                        for (DocumentSnapshot doc : documents) {
                            String ten = doc.getString("ten_danh_muc");
                            if (ten != null && !ten.isEmpty()) {
                                categoryNames.add(ten);
                            }
                        }
                        if (categoryNames.isEmpty()) {
                            categoryNames.add("Khác");
                        }
                        categoryAdapter.notifyDataSetChanged();
                        selectCategoryInSpinner(editCategory);
                    }
                }

                @Override
                public void onError(String error) {}
            });
        }

        btnClose.setOnClickListener(v -> finish());
        btnExpense.setOnClickListener(v -> setExpenseUI());
        btnIncome.setOnClickListener(v -> setIncomeUI());

        findViewById(R.id.btn50k).setOnClickListener(v -> addMoney(50000));
        findViewById(R.id.btn100k).setOnClickListener(v -> addMoney(100000));
        findViewById(R.id.btn200k).setOnClickListener(v -> addMoney(200000));
        findViewById(R.id.btn500k).setOnClickListener(v -> addMoney(500000));

        edtDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                String formatted = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, day);
                edtDate.setText(formatted);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnSave.setOnClickListener(v -> {
            String title = edtTitle.getText().toString().trim();
            String amountStr = edtAmount.getText().toString().replaceAll("[^0-9]", "");
            String date = edtDate.getText().toString().trim();
            String note = edtNote.getText().toString().trim();
            String category = spnCategory.getSelectedItem() != null ? spnCategory.getSelectedItem().toString() : "Khác";

            if (title.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên giao dịch và số tiền!", Toast.LENGTH_SHORT).show();
                return;
            }

            long amount = Long.parseLong(amountStr);
            Map<String, Object> data = new HashMap<>();
            data.put("ten_giao_dich", title);
            data.put("so_tien", amount);
            data.put("loai_giao_dich", isExpense ? "CHI" : "THU");
            data.put("ngay_giao_dich", date);
            data.put("ghi_chu", note);
            data.put("ma_danh_muc", category);
            data.put("ma_nguoi_dung", userId);

            btnSave.setEnabled(false);
            DatabaseHelper.ActionCallback cb = new DatabaseHelper.ActionCallback() {
                @Override
                public void onSuccess() {
                    Toast.makeText(AddTransactionActivity.this,
                            editId != null ? "Đã cập nhật giao dịch!" : "Đã lưu giao dịch!", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(String error) {
                    btnSave.setEnabled(true);
                    Toast.makeText(AddTransactionActivity.this, "Lỗi lưu: " + error, Toast.LENGTH_SHORT).show();
                }
            };

            if (editId != null) {
                dbHelper.suaItem("GiaoDich", editId, data, cb);
            } else {
                dbHelper.themItem("GiaoDich", data, cb);
            }
        });
    }

    private void setExpenseUI() {
        isExpense = true;
        btnExpense.setBackgroundColor(Color.parseColor("#FDE8E8"));
        btnExpense.setTextColor(Color.parseColor("#DC2626"));
        btnIncome.setBackgroundColor(Color.parseColor("#FFFFFF"));
        btnIncome.setTextColor(Color.parseColor("#374151"));
    }

    private void setIncomeUI() {
        isExpense = false;
        btnIncome.setBackgroundColor(Color.parseColor("#ECFDF5"));
        btnIncome.setTextColor(Color.parseColor("#059669"));
        btnExpense.setBackgroundColor(Color.parseColor("#FFFFFF"));
        btnExpense.setTextColor(Color.parseColor("#374151"));
    }

    private void selectCategoryInSpinner(String target) {
        if (target == null) return;
        for (int i = 0; i < categoryNames.size(); i++) {
            if (categoryNames.get(i).equalsIgnoreCase(target)) {
                spnCategory.setSelection(i);
                return;
            }
        }
    }

    private void addMoney(long amount) {
        String currentText = edtAmount.getText().toString().replaceAll("[^0-9]", "");
        long current = currentText.isEmpty() ? 0 : Long.parseLong(currentText);
        edtAmount.setText(String.valueOf(current + amount));
    }
}
