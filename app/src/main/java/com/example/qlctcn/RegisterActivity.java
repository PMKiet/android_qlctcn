package com.example.qlctcn;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        DatabaseHelper dbHelper = new DatabaseHelper();

        EditText edtFullName = findViewById(R.id.edtFullName);
        EditText edtEmail = findViewById(R.id.edtRegEmail);
        EditText edtPhone = findViewById(R.id.edtRegPhone);
        EditText edtUsername = findViewById(R.id.edtRegUsername);
        EditText edtPassword = findViewById(R.id.edtRegPassword);
        EditText edtConfirm = findViewById(R.id.edtConfirmPassword);
        CheckBox chkAgree = findViewById(R.id.chkAgree);
        Button btnRegister = findViewById(R.id.btnRegister);

        findViewById(R.id.btnBackLogin).setOnClickListener(v -> finish());
        findViewById(R.id.tvGoToLogin).setOnClickListener(v -> finish());

        btnRegister.setOnClickListener(v -> {
            String name = edtFullName.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            String user = edtUsername.getText().toString().trim();
            String pass = edtPassword.getText().toString().trim();
            String confirm = edtConfirm.getText().toString().trim();

            if (name.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin bắt buộc!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (pass.length() < 6) {
                Toast.makeText(this, "Mật khẩu phải từ 6 ký tự trở lên!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!pass.equals(confirm)) {
                Toast.makeText(this, "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!chkAgree.isChecked()) {
                Toast.makeText(this, "Bạn cần đồng ý điều khoản!", Toast.LENGTH_SHORT).show();
                return;
            }

            btnRegister.setEnabled(false);

            dbHelper.layTheoDieuKien("NguoiDung", "ten_dang_nhap", user, new DatabaseHelper.GetListCallback() {
                @Override
                public void onLoaded(List<DocumentSnapshot> documents) {
                    if (!documents.isEmpty()) {
                        btnRegister.setEnabled(true);
                        Toast.makeText(RegisterActivity.this, "Tên đăng nhập đã tồn tại!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Map<String, Object> data = new HashMap<>();
                    data.put("ho_ten", name);
                    data.put("Email", email);
                    data.put("so_dien_thoai", phone);
                    data.put("ten_dang_nhap", user);
                    data.put("mat_khau", pass);

                    dbHelper.themItem("NguoiDung", data, new DatabaseHelper.ActionCallback() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(RegisterActivity.this, "Đăng ký thành công! Hãy đăng nhập.", Toast.LENGTH_SHORT).show();
                            finish();
                        }

                        @Override
                        public void onError(String error) {
                            btnRegister.setEnabled(true);
                            Toast.makeText(RegisterActivity.this, "Lỗi: " + error, Toast.LENGTH_SHORT).show();
                        }
                    });
                }

                @Override
                public void onError(String error) {
                    btnRegister.setEnabled(true);
                    Toast.makeText(RegisterActivity.this, "Lỗi kết nối: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
