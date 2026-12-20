package com.example.qlctcn;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class AddTransactionActivity extends AppCompatActivity {

    private EditText edtAmount, edtName, edtDate, edtNote;
    private Button btnExpense, btnIncome, btnSave;
    private Spinner spnCategory;
    private String loaiGiaoDich = "CHI";
    private String thangNamDaChon = "11/2026";
    private GiaoDich giaoDichDangSua = null; // null = Thêm mới, khác null = Đang sửa

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        TextView tvTitle = findViewById(R.id.tvTitleAddTx);
        btnExpense = findViewById(R.id.btnTypeExpense);
        btnIncome = findViewById(R.id.btnTypeIncome);
        edtAmount = findViewById(R.id.edtTxAmount);
        edtName = findViewById(R.id.edtTxName);
        edtDate = findViewById(R.id.edtTxDate);
        edtNote = findViewById(R.id.edtTxNote);
        spnCategory = findViewById(R.id.spnTxCategory);
        btnSave = findViewById(R.id.btnSaveTx);

        findViewById(R.id.btnCloseAddTx).setOnClickListener(v -> finish());

        btnExpense.setOnClickListener(v -> chonLoai("CHI"));
        btnIncome.setOnClickListener(v -> chonLoai("THU"));

        findViewById(R.id.btnQuick50k).setOnClickListener(v -> congTienNhanh(50000));
        findViewById(R.id.btnQuick100k).setOnClickListener(v -> congTienNhanh(100000));
        findViewById(R.id.btnQuick200k).setOnClickListener(v -> congTienNhanh(200000));
        findViewById(R.id.btnQuick500k).setOnClickListener(v -> congTienNhanh(500000));

        // Nạp danh mục từ DuLieuTam
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, DuLieuTam.danhSachDanhMuc);
        spnCategory.setAdapter(catAdapter);

        // Kiểm tra xem có phải mở lên để SỬA không
        String editId = getIntent().getStringExtra("EDIT_ID");
        if (editId != null) {
            for (GiaoDich gd : DuLieuTam.danhSachGiaoDich) {
                if (gd.id.equals(editId)) {
                    giaoDichDangSua = gd;
                    break;
                }
            }
        }

        // Nếu đang ở chế độ Sửa -> Đổ dữ liệu cũ lên giao diện
        if (giaoDichDangSua != null) {
            if (tvTitle != null) tvTitle.setText("Sửa giao dịch");
            btnSave.setText("✓ Cập nhật giao dịch");

            chonLoai(giaoDichDangSua.loai);
            edtAmount.setText(String.valueOf(giaoDichDangSua.soTien));
            edtName.setText(giaoDichDangSua.tenGiaoDich);
            edtDate.setText(giaoDichDangSua.ngay);
            edtNote.setText(giaoDichDangSua.ghiChu);
            thangNamDaChon = giaoDichDangSua.thangNam;

            int viTriDanhMuc = DuLieuTam.danhSachDanhMuc.indexOf(giaoDichDangSua.danhMuc);
            if (viTriDanhMuc >= 0) {
                spnCategory.setSelection(viTriDanhMuc);
            }
        }

        // Chọn ngày
        edtDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                String ngayStr = String.format(Locale.getDefault(), "%02d/%02d/%d", day, month + 1, year);
                thangNamDaChon = String.format(Locale.getDefault(), "%02d/%d", month + 1, year);
                edtDate.setText(ngayStr);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Nút Lưu (tự phân biệt Thêm mới hay Cập nhật)
        btnSave.setOnClickListener(v -> {
            String tienStr = edtAmount.getText().toString().trim();
            String ten = edtName.getText().toString().trim();
            String danhMuc = spnCategory.getSelectedItem().toString();
            String ngay = edtDate.getText().toString().trim();
            String ghiChu = edtNote.getText().toString().trim();

            if (tienStr.isEmpty() || ten.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập số tiền và tên giao dịch!", Toast.LENGTH_SHORT).show();
                return;
            }

            long soTien = Long.parseLong(tienStr);

            if (giaoDichDangSua != null) {
                // CẬP NHẬT giao dịch cũ (sau này nối Firestore: db.collection("transactions").document(giaoDichDangSua.id).set(...))
                giaoDichDangSua.tenGiaoDich = ten;
                giaoDichDangSua.soTien = soTien;
                giaoDichDangSua.loai = loaiGiaoDich;
                giaoDichDangSua.danhMuc = danhMuc;
                giaoDichDangSua.ngay = ngay;
                giaoDichDangSua.thangNam = thangNamDaChon;
                giaoDichDangSua.ghiChu = ghiChu;

                Toast.makeText(this, "Đã cập nhật giao dịch!", Toast.LENGTH_SHORT).show();
            } else {
                // THÊM MỚI giao dịch
                SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
                String userId = pref.getString("username", "user");

                GiaoDich gdMoi = new GiaoDich(
                        String.valueOf(System.currentTimeMillis()),
                        userId,
                        ten,
                        soTien,
                        loaiGiaoDich,
                        danhMuc,
                        ngay,
                        thangNamDaChon,
                        ghiChu
                );
                DuLieuTam.danhSachGiaoDich.add(0, gdMoi);
                Toast.makeText(this, "Đã lưu giao dịch!", Toast.LENGTH_SHORT).show();
            }

            finish();
        });
    }

    private void chonLoai(String loai) {
        loaiGiaoDich = loai;
        if ("CHI".equals(loai)) {
            btnExpense.setBackgroundColor(Color.parseColor("#FEE2E2"));
            btnExpense.setTextColor(Color.parseColor("#DC2626"));
            btnIncome.setBackgroundColor(Color.parseColor("#F3F4F6"));
            btnIncome.setTextColor(Color.parseColor("#374151"));
            edtAmount.setTextColor(Color.parseColor("#DC2626"));
        } else {
            btnIncome.setBackgroundColor(Color.parseColor("#DCFCE7"));
            btnIncome.setTextColor(Color.parseColor("#16A34A"));
            btnExpense.setBackgroundColor(Color.parseColor("#F3F4F6"));
            btnExpense.setTextColor(Color.parseColor("#374151"));
            edtAmount.setTextColor(Color.parseColor("#16A34A"));
        }
    }

    private void congTienNhanh(long them) {
        String cur = edtAmount.getText().toString().trim();
        long hienTai = cur.isEmpty() ? 0 : Long.parseLong(cur);
        edtAmount.setText(String.valueOf(hienTai + them));
    }
}