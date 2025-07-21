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

public class CustomerOrderAdapter extends RecyclerView.Adapter<CustomerOrderAdapter.OrderVH> {
    public interface OnOrderActionListener {
        void onViewDetail(Order order);
    }

    private final List<Order> orders;
    private final OnOrderActionListener listener;

    public CustomerOrderAdapter(List<Order> orders, OnOrderActionListener listener) {
        this.orders = orders;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_customer_order, parent, false);
        return new OrderVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderVH h, int pos) {
        Order o = orders.get(pos);
        h.tvOrderId.setText("Mã đơn: #" + o.getId());
        StringBuilder products = new StringBuilder("Sản phẩm: ");
        if (o.getProductList() != null) {
            for (CartItem item : o.getProductList()) {
                products.append(item.name).append(" x").append(item.quantity).append(", ");
            }
            if (products.length() > 2) products.setLength(products.length() - 2);
        }
        h.tvOrderProducts.setText(products.toString());
        String timeStr = new SimpleDateFormat("HH:mm, dd/MM/yyyy", Locale.getDefault())
                .format(o.getPickupTime());
        h.tvOrderTime.setText("Nhận lúc: " + timeStr);
        h.tvOrderStatus.setText("Trạng thái: " + o.getStatus());
        // Hiển thị shipper nếu có
        if (o.getShipperId() != null && !o.getShipperId().isEmpty()) {
            h.tvOrderShipper.setVisibility(View.VISIBLE);
            h.tvOrderShipper.setText("Shipper: " + o.getShipperId()); // Có thể lấy tên shipper nếu cần
        } else {
            h.tvOrderShipper.setVisibility(View.GONE);
        }
        h.btnOrderDetail.setOnClickListener(v -> listener.onViewDetail(o));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class OrderVH extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvOrderProducts, tvOrderTime, tvOrderStatus, tvOrderShipper;
        Button btnOrderDetail;
        OrderVH(View v) {
            super(v);
            tvOrderId = v.findViewById(R.id.tvOrderId);
            tvOrderProducts = v.findViewById(R.id.tvOrderProducts);
            tvOrderTime = v.findViewById(R.id.tvOrderTime);
            tvOrderStatus = v.findViewById(R.id.tvOrderStatus);
            tvOrderShipper = v.findViewById(R.id.tvOrderShipper);
            btnOrderDetail = v.findViewById(R.id.btnOrderDetail);
        }
    }
} 