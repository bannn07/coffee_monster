package com.example.coffeeshop;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RedeemVoucherAdapter extends RecyclerView.Adapter<RedeemVoucherAdapter.VoucherVH> {
    public interface OnRedeemListener {
        void onRedeem(Voucher voucher);
    }

    private final List<Voucher> vouchers;
    private final int userPoints;
    private final OnRedeemListener listener;

    public RedeemVoucherAdapter(List<Voucher> vouchers, int userPoints, OnRedeemListener listener) {
        this.vouchers = vouchers;
        this.userPoints = userPoints;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VoucherVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_redeem_voucher, parent, false);
        return new VoucherVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VoucherVH h, int pos) {
        Voucher v = vouchers.get(pos);
        h.tvCode.setText(v.getCode());
        h.tvDesc.setText(v.getDescription());
        h.tvPoints.setText("Cần: " + v.getRequiredPoints() + " điểm");
        h.tvRedeemed.setVisibility(View.GONE); // Không cần hiển thị đã đổi
        h.btnRedeem.setEnabled(userPoints >= v.getRequiredPoints());
        h.btnRedeem.setText(userPoints >= v.getRequiredPoints() ? "Đổi" : "Không đủ điểm");
        h.btnRedeem.setOnClickListener(view -> {
            if (userPoints >= v.getRequiredPoints()) {
                listener.onRedeem(v);
            }
        });
    }

    @Override
    public int getItemCount() {
        return vouchers.size();
    }

    static class VoucherVH extends RecyclerView.ViewHolder {
        TextView tvCode, tvDesc, tvPoints, tvRedeemed;
        Button btnRedeem;
        VoucherVH(View v) {
            super(v);
            tvCode = v.findViewById(R.id.tvVoucherCode);
            tvDesc = v.findViewById(R.id.tvVoucherDesc);
            tvPoints = v.findViewById(R.id.tvVoucherPoints);
            tvRedeemed = v.findViewById(R.id.tvVoucherRedeemed);
            btnRedeem = v.findViewById(R.id.btnRedeemVoucher);
        }
    }
} 