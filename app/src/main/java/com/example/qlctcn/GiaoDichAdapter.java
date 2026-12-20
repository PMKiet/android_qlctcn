package com.example.qlctcn;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.util.List;

public class GiaoDichAdapter extends RecyclerView.Adapter<GiaoDichAdapter.ViewHolder> {

    private List<GiaoDich> list;
    private final Runnable onDataChanged; // Báo cho màn hình cha cập nhật lại danh sách & số dư sau khi xóa
    private final DecimalFormat df = new DecimalFormat("#,###");

    public GiaoDichAdapter(List<GiaoDich> list, Runnable onDataChanged) {
        this.list = list;
        this.onDataChanged = onDataChanged;
    }

    public void capNhatDanhSach(List<GiaoDich> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        GiaoDich gd = list.get(position);
        h.tvTitle.setText(gd.tenGiaoDich);

        String sub = gd.ngay + " • " + gd.danhMuc;
        if (gd.ghiChu != null && !gd.ghiChu.isEmpty()) {
            sub += " (" + gd.ghiChu + ")";
        }
        h.tvSub.setText(sub);

        String tienFormat = df.format(gd.soTien).replace(",", ".");
        if ("THU".equals(gd.loai)) {
            h.tvAmount.setText("+" + tienFormat + " đ");
            h.tvAmount.setTextColor(Color.parseColor("#16A34A"));
            h.tvIcon.setText("💰");
        } else {
            h.tvAmount.setText("-" + tienFormat + " đ");
            h.tvAmount.setTextColor(Color.parseColor("#DC2626"));
            h.tvIcon.setText("💸");
        }

        // Nhấn giữ vào giao dịch -> hiện 2 option Sửa và Xóa
        h.itemView.setOnLongClickListener(v -> {
            Context context = v.getContext();
            PopupMenu popup = new PopupMenu(context, v);
            popup.getMenu().add("Sửa");
            popup.getMenu().add("Xóa");

            popup.setOnMenuItemClickListener(item -> {
                String chon = item.getTitle().toString();

                if ("Sửa".equals(chon)) {
                    // Mở màn AddTransactionActivity và truyền ID giao dịch cần sửa sang
                    Intent intent = new Intent(context, AddTransactionActivity.class);
                    intent.putExtra("EDIT_ID", gd.id);
                    context.startActivity(intent);
                } else if ("Xóa".equals(chon)) {
                    // Hỏi xác nhận trước khi xóa
                    new AlertDialog.Builder(context)
                            .setTitle("Xác nhận xóa")
                            .setMessage("Bạn có chắc muốn xóa giao dịch \"" + gd.tenGiaoDich + "\" không?")
                            .setPositiveButton("Xóa", (dialog, which) -> {
                                // Sau này nối Firestore chỉ cần thay bằng: db.collection("transactions").document(gd.id).delete()
                                DuLieuTam.danhSachGiaoDich.remove(gd);
                                Toast.makeText(context, "Đã xóa giao dịch!", Toast.LENGTH_SHORT).show();
                                if (onDataChanged != null) {
                                    onDataChanged.run();
                                }
                            })
                            .setNegativeButton("Hủy", null)
                            .show();
                }
                return true;
            });
            popup.show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvIcon, tvTitle, tvSub, tvAmount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIcon = itemView.findViewById(R.id.tvItemIcon);
            tvTitle = itemView.findViewById(R.id.tvItemTitle);
            tvSub = itemView.findViewById(R.id.tvItemSub);
            tvAmount = itemView.findViewById(R.id.tvItemAmount);
        }
    }
}