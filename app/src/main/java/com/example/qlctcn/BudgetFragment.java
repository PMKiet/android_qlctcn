package com.example.qlctcn;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.DocumentSnapshot;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BudgetFragment extends Fragment {

    private TextView tvBudgetLimit, tvSpent, tvRemaining, tvWarningText;
    private ProgressBar progressBudget;
    private EditText edtNewBudget;
    private LinearLayout layoutWarning;
    private DatabaseHelper dbHelper;
    private String userId;
    private String currentMonth;
    private String prevMonth;
    private String currentBudgetDocId = null;
    private long currentLimit = 6000000;
    private long prevLimit = 0;
    private long currentSpent = 0;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_budget, container, false);

        dbHelper = new DatabaseHelper();
        SharedPreferences pref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = pref.getString("userId", "");

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
        currentMonth = sdf.format(new Date());
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        prevMonth = sdf.format(cal.getTime());

        tvBudgetLimit = view.findViewById(R.id.tvBudgetLimit);
        tvSpent = view.findViewById(R.id.tvSpent);
        tvRemaining = view.findViewById(R.id.tvRemaining);
        tvWarningText = view.findViewById(R.id.tvWarningText);
        progressBudget = view.findViewById(R.id.progressBudget);
        edtNewBudget = view.findViewById(R.id.edtNewBudget);
        layoutWarning = view.findViewById(R.id.layoutWarning);
        Button btnSave = view.findViewById(R.id.btnSaveBudget);
        Button btnCopyPrev = view.findViewById(R.id.btnCopyPrevMonth);

        view.findViewById(R.id.btnAdd500kBudget).setOnClickListener(v -> addMoney(500000));
        view.findViewById(R.id.btnAdd1000kBudget).setOnClickListener(v -> addMoney(1000000));
        view.findViewById(R.id.btnAdd2000kBudget).setOnClickListener(v -> addMoney(2000000));

        btnCopyPrev.setOnClickListener(v -> {
            if (prevLimit > 0) {
                edtNewBudget.setText(String.valueOf(prevLimit));
                Toast.makeText(getContext(), "Đã lấy hạn mức tháng trước!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Chưa có hạn mức tháng trước (" + prevMonth + ")", Toast.LENGTH_SHORT).show();
            }
        });

        btnSave.setOnClickListener(v -> saveBudget());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBudgetAndSpending();
    }

    private void addMoney(long add) {
        String s = edtNewBudget.getText().toString().replaceAll("[^0-9]", "");
        long val = s.isEmpty() ? 0 : Long.parseLong(s);
        edtNewBudget.setText(String.valueOf(val + add));
    }

    private void loadBudgetAndSpending() {
        if (userId.isEmpty()) return;

        dbHelper.layTheoDieuKien("HanMuc", "ma_nguoi_dung", userId, new DatabaseHelper.GetListCallback() {
            @Override
            public void onLoaded(List<DocumentSnapshot> documents) {
                prevLimit = 0;
                for (DocumentSnapshot doc : documents) {
                    String thang = doc.getString("thang_nam");
                    Long hm = doc.getLong("so_tien_han_muc");
                    if (currentMonth.equals(thang)) {
                        currentBudgetDocId = doc.getId();
                        if (hm != null) currentLimit = hm;
                    } else if (prevMonth.equals(thang)) {
                        if (hm != null) prevLimit = hm;
                    }
                }
                loadSpent();
            }

            @Override
            public void onError(String error) {
                loadSpent();
            }
        });
    }

    private void loadSpent() {
        dbHelper.layTheoDieuKien("GiaoDich", "ma_nguoi_dung", userId, new DatabaseHelper.GetListCallback() {
            @Override
            public void onLoaded(List<DocumentSnapshot> documents) {
                if (!isAdded()) return;
                currentSpent = 0;
                for (DocumentSnapshot doc : documents) {
                    String loai = doc.getString("loai_giao_dich");
                    if ("CHI".equalsIgnoreCase(loai)) {
                        Long tien = doc.getLong("so_tien");
                        if (tien != null) currentSpent += tien;
                    }
                }
                updateUI();
            }

            @Override
            public void onError(String error) {
                if (isAdded()) updateUI();
            }
        });
    }

    private void updateUI() {
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        tvBudgetLimit.setText(nf.format(currentLimit) + " đ");
        tvSpent.setText(nf.format(currentSpent) + " đ");
        long remain = currentLimit - currentSpent;
        tvRemaining.setText(nf.format(Math.max(remain, 0)) + " đ");

        int percent = currentLimit > 0 ? (int) Math.min((currentSpent * 100) / currentLimit, 100) : 0;
        progressBudget.setProgress(percent);

        if (currentSpent > currentLimit) {
            layoutWarning.setVisibility(View.VISIBLE);
            tvWarningText.setText("Bạn đã chi vượt hạn mức " + nf.format(currentSpent - currentLimit) + " đ. Vui lòng cân nhắc điều chỉnh.");
        } else {
            layoutWarning.setVisibility(View.GONE);
        }
    }

    private void saveBudget() {
        String s = edtNewBudget.getText().toString().replaceAll("[^0-9]", "");
        if (s.isEmpty()) {
            Toast.makeText(getContext(), "Vui lòng nhập số tiền hạn mức!", Toast.LENGTH_SHORT).show();
            return;
        }
        long newLimit = Long.parseLong(s);
        Map<String, Object> data = new HashMap<>();
        data.put("thang_nam", currentMonth);
        data.put("so_tien_han_muc", newLimit);
        data.put("ma_nguoi_dung", userId);

        DatabaseHelper.ActionCallback cb = new DatabaseHelper.ActionCallback() {
            @Override
            public void onSuccess() {
                currentLimit = newLimit;
                Toast.makeText(getContext(), "Đã lưu hạn mức!", Toast.LENGTH_SHORT).show();
                updateUI();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Lỗi: " + error, Toast.LENGTH_SHORT).show();
            }
        };

        if (currentBudgetDocId != null) {
            dbHelper.suaItem("HanMuc", currentBudgetDocId, data, cb);
        } else {
            dbHelper.themItem("HanMuc", data, cb);
        }
    }
}
