package com.example.coffeeshop;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.OrderViewHolder> {
    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }
    private final List<Order> orderList;
    private final OnOrderClickListener listener;

    public OrderHistoryAdapter(List<Order> orderList, OnOrderClickListener listener) {
        this.orderList = orderList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order_history, parent, false);
        return new OrderViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order o = orderList.get(position);
        holder.tvOrderId.setText("Mã đơn: #" + o.getId());
        holder.tvOrderStatus.setText("Trạng thái: " + o.getStatus());
        String timeStr = new SimpleDateFormat("HH:mm, dd/MM/yyyy", Locale.getDefault())
                .format(o.getPickupTime());
        holder.tvOrderTime.setText("Nhận lúc: " + timeStr);
        int total = 0;
        if (o.getDiscountedTotal() > 0) {
            total = o.getDiscountedTotal();
        } else if (o.getProductList() != null) {
            for (CartItem item : o.getProductList()) {
                total += item.price * item.quantity;
            }
        }
        holder.tvOrderTotal.setText("Tổng: " + String.format("%,d đ", total));
        holder.itemView.setOnClickListener(v -> listener.onOrderClick(o));
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvOrderStatus, tvOrderTime, tvOrderTotal;
        OrderViewHolder(View v) {
            super(v);
            tvOrderId = v.findViewById(R.id.tvOrderId);
            tvOrderStatus = v.findViewById(R.id.tvOrderStatus);
            tvOrderTime = v.findViewById(R.id.tvOrderTime);
            tvOrderTotal = v.findViewById(R.id.tvOrderTotal);
        }
    }
} 