package com.example.qlctcn;

import android.app.AlertDialog;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransactionFragment extends Fragment {

    private TextView tvTotalBalance, tvTotalIncome, tvTotalExpense, tvEmpty;
    private GiaoDichAdapter adapter;
    private final List<GiaoDich> list = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private String userId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transaction, container, false);

        dbHelper = new DatabaseHelper();
        SharedPreferences pref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        userId = pref.getString("userId", "");

        tvTotalBalance = view.findViewById(R.id.tvTotalBalance);
        tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        tvTotalExpense = view.findViewById(R.id.tvTotalExpense);
        tvEmpty = view.findViewById(R.id.tvEmptyTransactions);
        RecyclerView rvTransactions = view.findViewById(R.id.rvRecentTransactions);
        Button btnAdd = view.findViewById(R.id.btnOpenAddTransaction);
        TextView tvViewAll = view.findViewById(R.id.tvViewAllTransactions);

        rvTransactions.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new GiaoDichAdapter(list, new GiaoDichAdapter.OnTransactionActionListener() {
            @Override
            public void onEditClick(GiaoDich item) {
                Intent intent = new Intent(getActivity(), AddTransactionActivity.class);
                intent.putExtra("edit_id", item.getId());
                intent.putExtra("edit_title", item.getTenGiaoDich());
                intent.putExtra("edit_amount", item.getSoTien());
                intent.putExtra("edit_type", item.getLoaiGiaoDich());
                intent.putExtra("edit_date", item.getNgayGiaoDich());
                intent.putExtra("edit_note", item.getGhiChu());
                intent.putExtra("edit_category", item.getMaDanhMuc());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(GiaoDich item) {
                new AlertDialog.Builder(getContext())
                        .setTitle("Xóa giao dịch")
                        .setMessage("Bạn chắc chắn muốn xóa " + item.getTenGiaoDich() + "?")
                        .setNegativeButton("Hủy", null)
                        .setPositiveButton("Xóa", (d, w) ->
                                dbHelper.xoaItem("GiaoDich", item.getId(), new DatabaseHelper.ActionCallback() {
                                    @Override
                                    public void onSuccess() {
                                        Toast.makeText(getContext(), "Đã xóa giao dịch", Toast.LENGTH_SHORT).show();
                                        loadTransactions();
                                    }

                                    @Override
                                    public void onError(String error) {
                                        Toast.makeText(getContext(), "Lỗi xóa: " + error, Toast.LENGTH_SHORT).show();
                                    }
                                }))
                        .show();
            }
        });
        rvTransactions.setAdapter(adapter);

        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), AddTransactionActivity.class)));

        tvViewAll.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), AllTransactionsActivity.class)));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTransactions();
    }

    private void loadTransactions() {
        if (userId.isEmpty()) return;

        dbHelper.layTheoDieuKien("GiaoDich", "ma_nguoi_dung", userId, new DatabaseHelper.GetListCallback() {
            @Override
            public void onLoaded(List<DocumentSnapshot> documents) {
                if (!isAdded()) return;
                list.clear();
                long tongThu = 0;
                long tongChi = 0;

                for (DocumentSnapshot doc : documents) {
                    String ten = doc.getString("ten_giao_dich");
                    Long soTien = doc.getLong("so_tien");
                    String loai = doc.getString("loai_giao_dich");
                    String ngay = doc.getString("ngay_giao_dich");
                    String ghiChu = doc.getString("ghi_chu");
                    String maDm = doc.getString("ma_danh_muc");
                    long tien = soTien != null ? soTien : 0;

                    if ("THU".equalsIgnoreCase(loai)) {
                        tongThu += tien;
                    } else {
                        tongChi += tien;
                    }

                    list.add(new GiaoDich(doc.getId(), ten != null ? ten : "", tien,
                            loai != null ? loai : "CHI", ngay != null ? ngay : "",
                            ghiChu != null ? ghiChu : "", maDm != null ? maDm : "", userId));
                }

                NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
                tvTotalIncome.setText(nf.format(tongThu) + " đ");
                tvTotalExpense.setText(nf.format(tongChi) + " đ");
                tvTotalBalance.setText(nf.format(tongThu - tongChi) + " đ");
                tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onError(String error) {
                if (isAdded()) {
                    Toast.makeText(getContext(), "Lỗi tải dữ liệu: " + error, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
