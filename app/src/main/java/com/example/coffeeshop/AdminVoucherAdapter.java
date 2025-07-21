package com.example.coffeeshop;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class AdminVoucherAdapter extends RecyclerView.Adapter<AdminVoucherAdapter.VoucherVH> {
    public interface OnVoucherActionListener {
        void onEdit(Voucher voucher);
        void onDelete(Voucher voucher);
        void onToggleActive(Voucher voucher);
    }

    private final List<Voucher> vouchers;
    private final OnVoucherActionListener listener;

    public AdminVoucherAdapter(List<Voucher> vouchers, OnVoucherActionListener listener) {
        this.vouchers = vouchers;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VoucherVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_voucher, parent, false);
        return new VoucherVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VoucherVH h, int pos) {
        Voucher v = vouchers.get(pos);
        h.tvCode.setText(v.getCode());
        h.tvDesc.setText(v.getDescription());
        h.tvType.setText("Loại: " + ("percent".equals(v.getDiscountType()) ? "%" : "VNĐ"));
        h.tvValue.setText("Giá trị: " + v.getDiscountValue() + ("percent".equals(v.getDiscountType()) ? "%" : "đ"));
        String expiry = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(v.getExpiry());
        h.tvExpiry.setText("HSD: " + expiry);
        h.tvStatus.setText(v.isActive() ? "Đang hoạt động" : "Đã tắt");
        h.tvStatus.setTextColor(v.isActive() ? 0xFF388E3C : 0xFFD32F2F);
        h.btnEdit.setOnClickListener(view -> listener.onEdit(v));
        h.btnDelete.setOnClickListener(view -> listener.onDelete(v));
        h.tvLimit.setText("Đã dùng: " + v.getUsedCount() + "/" + (v.getUserLimit() == 0 ? "∞" : v.getUserLimit()));
        h.btnToggleActive.setText(v.isActive() ? "Tắt" : "Bật");
        h.btnToggleActive.setOnClickListener(view -> listener.onToggleActive(v));
    }

    @Override
    public int getItemCount() {
        return vouchers.size();
    }

    static class VoucherVH extends RecyclerView.ViewHolder {
        TextView tvCode, tvDesc, tvType, tvValue, tvExpiry, tvStatus, tvLimit;
        Button btnEdit, btnDelete, btnToggleActive;
        VoucherVH(View v) {
            super(v);
            tvCode = v.findViewById(R.id.tvVoucherCode);
            tvDesc = v.findViewById(R.id.tvVoucherDesc);
            tvType = v.findViewById(R.id.tvVoucherType);
            tvValue = v.findViewById(R.id.tvVoucherValue);
            tvExpiry = v.findViewById(R.id.tvVoucherExpiry);
            tvStatus = v.findViewById(R.id.tvVoucherStatus);
            tvLimit = v.findViewById(R.id.tvVoucherLimit);
            btnEdit = v.findViewById(R.id.btnEditVoucher);
            btnDelete = v.findViewById(R.id.btnDeleteVoucher);
            btnToggleActive = v.findViewById(R.id.btnToggleActiveVoucher);
        }
    }
} 