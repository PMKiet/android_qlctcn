package com.example.qlctcn;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class GiaoDichAdapter extends RecyclerView.Adapter<GiaoDichAdapter.ViewHolder> {

    public interface OnTransactionActionListener {
        void onEditClick(GiaoDich item);
        void onDeleteClick(GiaoDich item);
    }

    private final List<GiaoDich> list;
    private final OnTransactionActionListener listener;

    public GiaoDichAdapter(List<GiaoDich> list, OnTransactionActionListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GiaoDich item = list.get(position);
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        boolean isChi = "CHI".equalsIgnoreCase(item.getLoaiGiaoDich());

        holder.tvTitle.setText(item.getTenGiaoDich());
        String dm = (item.getMaDanhMuc() != null && !item.getMaDanhMuc().isEmpty()) ? " • " + item.getMaDanhMuc() : "";
        holder.tvDate.setText(item.getNgayGiaoDich() + dm);
        holder.tvIcon.setText(isChi ? "↗" : "↙");
        holder.tvIcon.setTextColor(Color.parseColor(isChi ? "#DC2626" : "#059669"));
        holder.tvAmount.setText((isChi ? "-" : "+") + nf.format(item.getSoTien()) + " đ");
        holder.tvAmount.setTextColor(Color.parseColor(isChi ? "#DC2626" : "#059669"));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(item);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvIcon, tvTitle, tvDate, tvAmount;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIcon = itemView.findViewById(R.id.tvItemIcon);
            tvTitle = itemView.findViewById(R.id.tvItemTitle);
            tvDate = itemView.findViewById(R.id.tvItemDate);
            tvAmount = itemView.findViewById(R.id.tvItemAmount);
            btnDelete = itemView.findViewById(R.id.btnDeleteItem);
        }
    }
}
