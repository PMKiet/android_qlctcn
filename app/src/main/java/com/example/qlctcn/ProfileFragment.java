package com.example.qlctcn;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.List;

public class ProfileFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        TextView tvUserFullName = view.findViewById(R.id.tvUserFullName);
        TextView tvUserEmail = view.findViewById(R.id.tvUserEmail);
        TextView tvUserPhone = view.findViewById(R.id.tvUserPhone);
        TextView tvUsername = view.findViewById(R.id.tvUsername);
        Button btnLogout = view.findViewById(R.id.btnLogout);

        SharedPreferences pref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String username = pref.getString("username", "");
        String fullName = pref.getString("fullName", username);
        String email = pref.getString("email", "");
        String phone = pref.getString("phone", "");

        tvUserFullName.setText(!fullName.isEmpty() ? fullName : "Người dùng");
        tvUserEmail.setText(!email.isEmpty() ? email : "Chưa cập nhật email");
        tvUserPhone.setText(!phone.isEmpty() ? phone : "Chưa cập nhật SĐT");
        tvUsername.setText(!username.isEmpty() ? "@" + username : "");

        if (!username.isEmpty()) {
            DatabaseHelper dbHelper = new DatabaseHelper();
            dbHelper.layTheoDieuKien("NguoiDung", "ten_dang_nhap", username, new DatabaseHelper.GetListCallback() {
                @Override
                public void onLoaded(List<DocumentSnapshot> documents) {
                    if (!isAdded() || documents.isEmpty()) return;
                    DocumentSnapshot doc = documents.get(0);
                    String hoTenMoi = doc.getString("ho_ten");
                    String emailMoi = doc.getString("Email");
                    String sdtMoi = doc.getString("so_dien_thoai");

                    if (hoTenMoi != null && !hoTenMoi.isEmpty()) tvUserFullName.setText(hoTenMoi);
                    tvUserEmail.setText((emailMoi != null && !emailMoi.isEmpty()) ? emailMoi : "Chưa cập nhật email");
                    tvUserPhone.setText((sdtMoi != null && !sdtMoi.isEmpty()) ? sdtMoi : "Chưa cập nhật SĐT");

                    pref.edit()
                            .putString("fullName", hoTenMoi != null ? hoTenMoi : fullName)
                            .putString("email", emailMoi != null ? emailMoi : "")
                            .putString("phone", sdtMoi != null ? sdtMoi : "")
                            .apply();
                }

                @Override
                public void onError(String error) {}
            });
        }

        btnLogout.setOnClickListener(v -> {
            pref.edit().clear().apply();
            Toast.makeText(getContext(), "Đã đăng xuất!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(getActivity(), LoginActivity.class));
            requireActivity().finish();
        });

        return view;
    }
}
