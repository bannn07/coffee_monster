package com.example.coffeeshop;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotiVH> {
    private final List<CustomerHomeActivity.NotificationItem> data;
    private final OnDeleteListener onDeleteListener;
    public interface OnDeleteListener { void onDelete(int position); }
    public NotificationAdapter(List<CustomerHomeActivity.NotificationItem> data, OnDeleteListener onDeleteListener) {
        this.data = data;
        this.onDeleteListener = onDeleteListener;
    }

    @NonNull
    @Override
    public NotiVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_notification, parent, false);
        return new NotiVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull NotiVH h, int pos) {
        CustomerHomeActivity.NotificationItem n = data.get(pos);
        if (n.message.contains("voucher mới")) {
            h.tvTitle.setText("🎁 Voucher mới");
        } else if (n.message.contains("giao bởi shipper")) {
            h.tvTitle.setText("🚚 Đơn hàng đang giao");
        } else if (n.message.contains("chuyển sang trạng thái")) {
            h.tvTitle.setText("✅ Đơn hàng cập nhật");
        } else if (n.message.contains("HUỶ")) {
            h.tvTitle.setText("❌ Đơn hàng bị huỷ");
        } else {
            h.tvTitle.setText("Thông báo");
        }
        h.tvContent.setText(n.message.replaceFirst("^- ", ""));
        h.tvTime.setText(android.text.format.DateFormat.format("HH:mm, dd/MM/yyyy", n.timestamp));
        h.btnDelete.setOnClickListener(v -> {
            if (onDeleteListener != null) onDeleteListener.onDelete(h.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class NotiVH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvContent, tvTime;
        ImageButton btnDelete;
        NotiVH(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvNotificationTitle);
            tvContent = v.findViewById(R.id.tvNotificationContent);
            tvTime = v.findViewById(R.id.tvNotificationTime);
            btnDelete = v.findViewById(R.id.btnDeleteNotification);
        }
    }
} 