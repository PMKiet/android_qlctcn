package com.example.qlctcn;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProfileFragment extends Fragment {

    private TextView tvUserFullName, tvUserEmail, tvUserPhone, tvUsername;
    private SharedPreferences pref;
    private DatabaseHelper dbHelper;
    private String userId, username, fullName, email, phone;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        dbHelper = new DatabaseHelper();
        pref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = pref.getString("userId", "");
        username = pref.getString("username", "");
        fullName = pref.getString("fullName", username);
        email = pref.getString("email", "");
        phone = pref.getString("phone", "");

        tvUserFullName = view.findViewById(R.id.tvUserFullName);
        tvUserEmail = view.findViewById(R.id.tvUserEmail);
        tvUserPhone = view.findViewById(R.id.tvUserPhone);
        tvUsername = view.findViewById(R.id.tvUsername);
        Button btnEditProfile = view.findViewById(R.id.btnEditProfile);
        Button btnChangePassword = view.findViewById(R.id.btnChangePassword);
        Button btnLogout = view.findViewById(R.id.btnLogout);

        renderProfile();

        if (!username.isEmpty()) {
            dbHelper.layTheoDieuKien("NguoiDung", "ten_dang_nhap", username, new DatabaseHelper.GetListCallback() {
                @Override
                public void onLoaded(List<DocumentSnapshot> documents) {
                    if (!isAdded() || documents.isEmpty()) return;
                    DocumentSnapshot doc = documents.get(0);
                    userId = doc.getId();
                    String hoTenMoi = doc.getString("ho_ten");
                    String emailMoi = doc.getString("Email");
                    String sdtMoi = doc.getString("so_dien_thoai");

                    if (hoTenMoi != null) fullName = hoTenMoi;
                    if (emailMoi != null) email = emailMoi;
                    if (sdtMoi != null) phone = sdtMoi;

                    pref.edit()
                            .putString("userId", userId)
                            .putString("fullName", fullName)
                            .putString("email", email)
                            .putString("phone", phone)
                            .apply();
                    renderProfile();
                }

                @Override
                public void onError(String error) {}
            });
        }

        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());

        btnLogout.setOnClickListener(v -> {
            pref.edit().clear().apply();
            Toast.makeText(getContext(), "Đã đăng xuất!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(getActivity(), LoginActivity.class));
            requireActivity().finish();
        });

        return view;
    }

    private void renderProfile() {
        tvUserFullName.setText(!fullName.isEmpty() ? fullName : "Người dùng");
        tvUserEmail.setText(!email.isEmpty() ? email : "Chưa cập nhật email");
        tvUserPhone.setText(!phone.isEmpty() ? phone : "Chưa cập nhật SĐT");
        tvUsername.setText(!username.isEmpty() ? "@" + username : "");
    }

    private void showEditProfileDialog() {
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 8);

        EditText edtName = makeInput("Họ và tên", fullName);
        EditText edtEmail = makeInput("Email", email);
        EditText edtPhone = makeInput("Số điện thoại", phone);
        layout.addView(edtName);
        layout.addView(edtEmail);
        layout.addView(edtPhone);

        new AlertDialog.Builder(getContext())
                .setTitle("Cập nhật hồ sơ")
                .setView(layout)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (d, w) -> {
                    String newName = edtName.getText().toString().trim();
                    String newEmail = edtEmail.getText().toString().trim();
                    String newPhone = edtPhone.getText().toString().trim();

                    if (newName.isEmpty()) {
                        Toast.makeText(getContext(), "Họ tên không được để trống!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Map<String, Object> update = new HashMap<>();
                    update.put("ho_ten", newName);
                    update.put("Email", newEmail);
                    update.put("so_dien_thoai", newPhone);

                    dbHelper.suaItem("NguoiDung", userId, update, new DatabaseHelper.ActionCallback() {
                        @Override
                        public void onSuccess() {
                            fullName = newName;
                            email = newEmail;
                            phone = newPhone;
                            pref.edit()
                                    .putString("fullName", fullName)
                                    .putString("email", email)
                                    .putString("phone", phone)
                                    .apply();
                            renderProfile();
                            Toast.makeText(getContext(), "Đã cập nhật hồ sơ!", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(getContext(), "Lỗi: " + error, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    private void showChangePasswordDialog() {
        EditText edtNewPass = makeInput("Mật khẩu mới (tối thiểu 6 ký tự)", "");
        edtNewPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        edtNewPass.setPadding(48, 30, 48, 30);

        new AlertDialog.Builder(getContext())
                .setTitle("Đổi mật khẩu")
                .setView(edtNewPass)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đổi", (d, w) -> {
                    String newPass = edtNewPass.getText().toString().trim();
                    if (newPass.length() < 6) {
                        Toast.makeText(getContext(), "Mật khẩu phải từ 6 ký tự!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Map<String, Object> update = new HashMap<>();
                    update.put("mat_khau", newPass);
                    dbHelper.suaItem("NguoiDung", userId, update, new DatabaseHelper.ActionCallback() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(getContext(), "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(getContext(), "Lỗi: " + error, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    private EditText makeInput(String hint, String value) {
        EditText edt = new EditText(getContext());
        edt.setHint(hint);
        edt.setText(value);
        edt.setTextColor(Color.parseColor("#111827"));
        edt.setHintTextColor(Color.parseColor("#6B7280"));
        return edt;
    }
}
