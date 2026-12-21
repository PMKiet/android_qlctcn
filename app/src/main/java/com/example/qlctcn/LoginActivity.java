package com.example.qlctcn;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        if (pref.getBoolean("isLoggedIn", false)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);
        dbHelper = new DatabaseHelper();

        EditText edtUsername = findViewById(R.id.edtLoginUsername);
        EditText edtPassword = findViewById(R.id.edtLoginPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvGoToRegister = findViewById(R.id.tvGoToRegister);
        TextView tvForgot = findViewById(R.id.tvForgotPassword);

        btnLogin.setOnClickListener(v -> {
            String user = edtUsername.getText().toString().trim();
            String pass = edtPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!", Toast.LENGTH_SHORT).show();
                return;
            }

            btnLogin.setEnabled(false);

            dbHelper.layTheoDieuKien("NguoiDung", "ten_dang_nhap", user, new DatabaseHelper.GetListCallback() {
                @Override
                public void onLoaded(List<DocumentSnapshot> documents) {
                    btnLogin.setEnabled(true);
                    if (documents.isEmpty()) {
                        Toast.makeText(LoginActivity.this, "Tài khoản không tồn tại!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    DocumentSnapshot doc = documents.get(0);
                    String savedPass = doc.getString("mat_khau");
                    String hoTen = doc.getString("ho_ten");
                    String email = doc.getString("Email");
                    String soDienThoai = doc.getString("so_dien_thoai");

                    if (pass.equals(savedPass)) {
                        pref.edit()
                                .putBoolean("isLoggedIn", true)
                                .putString("userId", doc.getId())
                                .putString("username", user)
                                .putString("fullName", hoTen != null ? hoTen : user)
                                .putString("email", email != null ? email : "")
                                .putString("phone", soDienThoai != null ? soDienThoai : "")
                                .apply();

                        Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Sai mật khẩu!", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(String error) {
                    btnLogin.setEnabled(true);
                    Toast.makeText(LoginActivity.this, "Lỗi kết nối: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        tvGoToRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));

        tvForgot.setOnClickListener(v -> showForgotPasswordDialog());
    }

    private void showForgotPasswordDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 8);

        EditText edtUser = new EditText(this);
        edtUser.setHint("Tên đăng nhập");
        edtUser.setTextColor(Color.parseColor("#111827"));
        edtUser.setHintTextColor(Color.parseColor("#6B7280"));

        EditText edtEmail = new EditText(this);
        edtEmail.setHint("Email đã đăng ký");
        edtEmail.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        edtEmail.setTextColor(Color.parseColor("#111827"));
        edtEmail.setHintTextColor(Color.parseColor("#6B7280"));

        EditText edtNewPass = new EditText(this);
        edtNewPass.setHint("Mật khẩu mới (tối thiểu 6 ký tự)");
        edtNewPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        edtNewPass.setTextColor(Color.parseColor("#111827"));
        edtNewPass.setHintTextColor(Color.parseColor("#6B7280"));

        layout.addView(edtUser);
        layout.addView(edtEmail);
        layout.addView(edtNewPass);

        new AlertDialog.Builder(this)
                .setTitle("Đặt lại mật khẩu")
                .setView(layout)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xác nhận", (d, w) -> {
                    String user = edtUser.getText().toString().trim();
                    String email = edtEmail.getText().toString().trim();
                    String newPass = edtNewPass.getText().toString().trim();
                    if (user.isEmpty() || email.isEmpty() || newPass.length() < 6) {
                        Toast.makeText(this, "Vui lòng nhập đủ thông tin (mật khẩu >= 6 ký tự)!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    dbHelper.layTheoDieuKien("NguoiDung", "ten_dang_nhap", user, new DatabaseHelper.GetListCallback() {
                        @Override
                        public void onLoaded(List<DocumentSnapshot> documents) {
                            if (documents.isEmpty()) {
                                Toast.makeText(LoginActivity.this, "Không tìm thấy tài khoản!", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            DocumentSnapshot doc = documents.get(0);
                            String savedEmail = doc.getString("Email");
                            if (savedEmail != null && savedEmail.equalsIgnoreCase(email)) {
                                Map<String, Object> update = new HashMap<>();
                                update.put("mat_khau", newPass);
                                dbHelper.suaItem("NguoiDung", doc.getId(), update, new DatabaseHelper.ActionCallback() {
                                    @Override
                                    public void onSuccess() {
                                        Toast.makeText(LoginActivity.this, "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();
                                    }

                                    @Override
                                    public void onError(String error) {
                                        Toast.makeText(LoginActivity.this, "Lỗi: " + error, Toast.LENGTH_SHORT).show();
                                    }
                                });
                            } else {
                                Toast.makeText(LoginActivity.this, "Email không khớp với tài khoản!", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(LoginActivity.this, "Lỗi kết nối: " + error, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }
}
