package com.example.coffeeshop;

import android.util.Log;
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

public class ShipperOrderAdapter extends RecyclerView.Adapter<ShipperOrderAdapter.OrderVH> {
    public interface OnOrderActionListener {
        void onUpdateStatus(Order order);
    }

    private final List<Order> orders;
    private final OnOrderActionListener listener;

    public ShipperOrderAdapter(List<Order> orders, OnOrderActionListener listener) {
        this.orders = orders;
        this.listener = listener;
        Log.d("ShipperOrderAdapter", "Adapter created với " + orders.size() + " orders");
    }

    @NonNull
    @Override
    public OrderVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Log.d("ShipperOrderAdapter", "onCreateViewHolder called");
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shipper_order, parent, false);
        return new OrderVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderVH h, int pos) {
        Log.d("ShipperOrderAdapter", "onBindViewHolder cho position " + pos);
        Order o = orders.get(pos);
        Log.d("ShipperOrderAdapter", "Binding order: " + o.getId() + " - " + o.getCustomerName());
        
        h.tvOrderId.setText("Mã đơn: #" + o.getId());
        String customerInfo = "Khách: " + (o.getCustomerName() != null ? o.getCustomerName() : "-") +
                " | " + (o.getCustomerPhone() != null ? o.getCustomerPhone() : "-");
        h.tvCustomerInfo.setText(customerInfo);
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
        h.btnUpdateStatus.setOnClickListener(v -> listener.onUpdateStatus(o));
        h.btnUpdateStatus.setEnabled(!"done".equals(o.getStatus()) && !"canceled".equals(o.getStatus()));
        h.btnUpdateStatus.setAlpha(h.btnUpdateStatus.isEnabled() ? 1f : 0.5f);
        
        Log.d("ShipperOrderAdapter", "Đã bind xong order " + o.getId());
    }

    @Override
    public int getItemCount() {
        Log.d("ShipperOrderAdapter", "getItemCount: " + orders.size());
        return orders.size();
    }

    static class OrderVH extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvCustomerInfo, tvOrderProducts, tvOrderTime, tvOrderStatus;
        Button btnUpdateStatus;
        OrderVH(View v) {
            super(v);
            tvOrderId = v.findViewById(R.id.tvOrderId);
            tvCustomerInfo = v.findViewById(R.id.tvCustomerInfo);
            tvOrderProducts = v.findViewById(R.id.tvOrderProducts);
            tvOrderTime = v.findViewById(R.id.tvOrderTime);
            tvOrderStatus = v.findViewById(R.id.tvOrderStatus);
            btnUpdateStatus = v.findViewById(R.id.btnUpdateStatus);
        }
    }
} 