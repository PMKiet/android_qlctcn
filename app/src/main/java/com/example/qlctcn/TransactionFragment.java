package com.example.qlctcn;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class TransactionFragment extends Fragment {

    private TextView tvBalance, tvTotalIncome, tvTotalExpense;
    private Spinner spnMonth, spnCategory;
    private EditText edtSearch;
    private GiaoDichAdapter adapter;
    private final DecimalFormat df = new DecimalFormat("#,###");

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transaction, container, false);

        TextView tvGreetingName = view.findViewById(R.id.tvGreetingName);
        Button btnOpenAddTx = view.findViewById(R.id.btnOpenAddTx);
        Button btnFilterAll = view.findViewById(R.id.btnFilterAll);
        spnMonth = view.findViewById(R.id.spnFilterMonth);
        spnCategory = view.findViewById(R.id.spnFilterCategory);
        edtSearch = view.findViewById(R.id.edtSearchTx);
        tvBalance = view.findViewById(R.id.tvBalance);
        tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        tvTotalExpense = view.findViewById(R.id.tvTotalExpense);
        TextView tvSeeAll = view.findViewById(R.id.tvSeeAllHistory);
        TextView tvSeeMore = view.findViewById(R.id.tvSeeMoreBottom);
        RecyclerView rv = view.findViewById(R.id.rvTransactions);

        SharedPreferences pref = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String user = pref.getString("username", "Nguyễn Văn A");
        tvGreetingName.setText("Xin chào, " + user);

        btnOpenAddTx.setOnClickListener(v ->
                startActivity(new Intent(getActivity(), AddTransactionActivity.class)));

        // Cài đặt Dropdown Tháng
        String[] dsThang = {"Tất cả tháng", "11/2026", "12/2026", "10/2026"};
        spnMonth.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, dsThang));

        // Cài đặt Dropdown Danh mục lấy từ DuLieuTam.danhSachDanhMuc
        List<String> dsDanhMucLoc = new ArrayList<>();
        dsDanhMucLoc.add("Tất cả danh mục");
        dsDanhMucLoc.addAll(DuLieuTam.danhSachDanhMuc);
        spnCategory.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, dsDanhMucLoc));

        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        // Thay dòng: adapter = new GiaoDichAdapter(new ArrayList<>());
        // Bằng dòng này:
        adapter = new GiaoDichAdapter(new ArrayList<>(), () -> {
            tinhTongSoDu();
            locDuLieu();
        });
        rv.setAdapter(adapter);

        // Nút Tất cả: xóa bộ lọc
        btnFilterAll.setOnClickListener(v -> {
            spnMonth.setSelection(0);
            spnCategory.setSelection(0);
            edtSearch.setText("");
            locDuLieu();
        });

        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                locDuLieu();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        spnMonth.setOnItemSelectedListener(filterListener);
        spnCategory.setOnItemSelectedListener(filterListener);

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                locDuLieu();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Cả "Xem tất cả" và "Xem thêm" đều mở sang Activity xem toàn bộ giao dịch
        View.OnClickListener moTrangXemTatCa = v ->
                startActivity(new Intent(getActivity(), AllTransactionsActivity.class));
        tvSeeAll.setOnClickListener(moTrangXemTatCa);
        tvSeeMore.setOnClickListener(moTrangXemTatCa);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        tinhTongSoDu();
        locDuLieu();
    }

    // Tính cố định trên TOÀN BỘ giao dịch, không bị thay đổi khi lọc
    private void tinhTongSoDu() {
        long tongThu = 0;
        long tongChi = 0;

        for (GiaoDich gd : DuLieuTam.danhSachGiaoDich) {
            if ("THU".equals(gd.loai)) {
                tongThu += gd.soTien;
            } else {
                tongChi += gd.soTien;
            }
        }

        long soDu = tongThu - tongChi;
        tvBalance.setText(df.format(soDu).replace(",", ".") + " đ");
        tvTotalIncome.setText("+" + df.format(tongThu).replace(",", ".") + " đ");
        tvTotalExpense.setText("-" + df.format(tongChi).replace(",", ".") + " đ");
    }

    // Lọc danh sách và chỉ hiển thị tối đa 10 giao dịch gần nhất ở trang chủ
    private void locDuLieu() {
        String thangChon = spnMonth.getSelectedItem().toString();
        String danhMucChon = spnCategory.getSelectedItem().toString();
        String tuKhoa = edtSearch.getText().toString().trim().toLowerCase();

        List<GiaoDich> ketQua = new ArrayList<>();

        for (GiaoDich gd : DuLieuTam.danhSachGiaoDich) {
            boolean khopThang = thangChon.equals("Tất cả tháng") || gd.thangNam.equals(thangChon);
            boolean khopDanhMuc = danhMucChon.equals("Tất cả danh mục") || gd.danhMuc.equals(danhMucChon);
            boolean khopTuKhoa = tuKhoa.isEmpty() || gd.tenGiaoDich.toLowerCase().contains(tuKhoa);

            if (khopThang && khopDanhMuc && khopTuKhoa) {
                ketQua.add(gd);
            }
        }

        if (ketQua.size() > 10) {
            adapter.capNhatDanhSach(ketQua.subList(0, 10));
        } else {
            adapter.capNhatDanhSach(ketQua);
        }
    }
}