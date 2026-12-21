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
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddTransactionActivity extends AppCompatActivity {

    private EditText edtAmount, edtTitle, edtDate, edtNote;
    private Button btnExpense, btnIncome;
    private boolean isExpense = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        DatabaseHelper dbHelper = new DatabaseHelper();
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userId = pref.getString("userId", "");

        ImageButton btnClose = findViewById(R.id.btnClose);
        btnExpense = findViewById(R.id.btnExpense);
        btnIncome = findViewById(R.id.btnIncome);
        edtAmount = findViewById(R.id.edtAmount);
        edtTitle = findViewById(R.id.edtTitle);
        edtDate = findViewById(R.id.edtDate);
        edtNote = findViewById(R.id.edtNote);
        Spinner spnCategory = findViewById(R.id.spnCategory);
        Button btnSave = findViewById(R.id.btnSaveTransaction);

        // Mặc định hôm nay
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        edtDate.setText(sdf.format(cal.getTime()));

        btnClose.setOnClickListener(v -> finish());

        btnExpense.setOnClickListener(v -> {
            isExpense = true;
            btnExpense.setBackgroundColor(Color.parseColor("#FDE8E8"));
            btnExpense.setTextColor(Color.parseColor("#DC2626"));
            btnIncome.setBackgroundColor(Color.parseColor("#FFFFFF"));
            btnIncome.setTextColor(Color.parseColor("#374151"));
        });

        btnIncome.setOnClickListener(v -> {
            isExpense = false;
            btnIncome.setBackgroundColor(Color.parseColor("#ECFDF5"));
            btnIncome.setTextColor(Color.parseColor("#059669"));
            btnExpense.setBackgroundColor(Color.parseColor("#FFFFFF"));
            btnExpense.setTextColor(Color.parseColor("#374151"));
        });

        findViewById(R.id.btn50k).setOnClickListener(v -> addMoney(50000));
        findViewById(R.id.btn100k).setOnClickListener(v -> addMoney(100000));
        findViewById(R.id.btn200k).setOnClickListener(v -> addMoney(200000));
        findViewById(R.id.btn500k).setOnClickListener(v -> addMoney(500000));

        String[] categories = {"Ăn uống", "Di chuyển", "Mua sắm", "Hóa đơn & Tiện ích", "Lương thưởng", "Khác"};
        spnCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories));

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
            String category = spnCategory.getSelectedItem().toString();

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
            dbHelper.themItem("GiaoDich", data, new DatabaseHelper.ActionCallback() {
                @Override
                public void onSuccess() {
                    Toast.makeText(AddTransactionActivity.this, "Đã lưu giao dịch!", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(String error) {
                    btnSave.setEnabled(true);
                    Toast.makeText(AddTransactionActivity.this, "Lỗi lưu: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void addMoney(long amount) {
        String currentText = edtAmount.getText().toString().replaceAll("[^0-9]", "");
        long current = currentText.isEmpty() ? 0 : Long.parseLong(currentText);
        edtAmount.setText(String.valueOf(current + amount));
    }
}
