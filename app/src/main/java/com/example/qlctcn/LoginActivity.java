package com.example.qlctcn;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.List;

public class LoginActivity extends AppCompatActivity {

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
        DatabaseHelper dbHelper = new DatabaseHelper();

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

        tvForgot.setOnClickListener(v ->
                Toast.makeText(this, "Vui lòng liên hệ quản trị viên để cấp lại mật khẩu.", Toast.LENGTH_SHORT).show());
    }
}
