package com.example.qlctcn;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

public class ProfileFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        TextView tvUserFullName = view.findViewById(R.id.tvUserFullName);
        ConstraintLayout btnLogout = view.findViewById(R.id.btnLogout);

        // Hiển thị tên người dùng đã đăng nhập (nếu có)
        SharedPreferences pref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String savedUser = pref.getString("username", "Nguyễn Văn A");
        if (!savedUser.isEmpty()) {
            tvUserFullName.setText(savedUser);
        }

        // Chỉ xử lý sự kiện bấm Đăng xuất
        btnLogout.setOnClickListener(v -> {
            pref.edit().clear().apply();
            Toast.makeText(getContext(), "Đã đăng xuất!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivity(intent);
            requireActivity().finish();
        });

        return view;
    }
}