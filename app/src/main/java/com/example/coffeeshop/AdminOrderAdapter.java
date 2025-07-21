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
import android.util.Log;

public class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.OrderVH> {
    public interface OnOrderActionListener {
        void onAssignShipper(Order order);
        void onViewDetail(Order order);
        void onDeleteOrder(Order order);
        void onUpdateStatus(Order order);
    }

    private final List<Order> orders;
    private final OnOrderActionListener listener;

    public AdminOrderAdapter(List<Order> orders, OnOrderActionListener listener) {
        this.orders = orders;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Log.d("AdminOrderAdapter", "onCreateViewHolder được gọi - parent width: " + parent.getWidth() + ", height: " + parent.getHeight());
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_order, parent, false);
        Log.d("AdminOrderAdapter", "Đã inflate view: " + v.getWidth() + "x" + v.getHeight());
        return new OrderVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderVH h, int pos) {
        Order o = orders.get(pos);
        Log.d("AdminOrderAdapter", "Binding order " + pos + ": " + o.getId());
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
        // Ẩn nút phân shipper nếu đã có shipper, đã done/canceled, hoặc nhận tại shop
        if (o.getShipperId() != null && !o.getShipperId().isEmpty() || "done".equals(o.getStatus()) || "canceled".equals(o.getStatus()) || "Nhận tại shop".equals(o.getAddress())) {
            h.btnAssignShipper.setVisibility(View.GONE);
        } else {
            h.btnAssignShipper.setVisibility(View.VISIBLE);
        }
        h.btnUpdateStatus.setVisibility("waiting_pickup".equals(o.getStatus()) ? View.VISIBLE : View.GONE);
        h.btnAssignShipper.setOnClickListener(v -> listener.onAssignShipper(o));
        h.btnUpdateStatus.setOnClickListener(v -> listener.onUpdateStatus(o));
        h.btnViewDetail.setOnClickListener(v -> listener.onViewDetail(o));
        Button btnDelete = h.itemView.findViewById(R.id.btnDeleteOrder);
        btnDelete.setEnabled("done".equals(o.getStatus()) || "canceled".equals(o.getStatus()));
        btnDelete.setAlpha(btnDelete.isEnabled() ? 1f : 0.5f);
        btnDelete.setOnClickListener(v -> {
            if (btnDelete.isEnabled()) listener.onDeleteOrder(o);
        });
        h.btnUpdateStatus.setEnabled(!"done".equals(o.getStatus()) && !"canceled".equals(o.getStatus()));
        h.btnUpdateStatus.setAlpha(h.btnUpdateStatus.isEnabled() ? 1f : 0.5f);
    }

    @Override
    public int getItemCount() {
        Log.d("AdminOrderAdapter", "getItemCount: " + orders.size());
        return orders.size();
    }

    static class OrderVH extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvCustomerInfo, tvOrderProducts, tvOrderTime, tvOrderStatus;
        Button btnAssignShipper, btnViewDetail, btnDeleteOrder, btnUpdateStatus;
        OrderVH(View v) {
            super(v);
            tvOrderId = v.findViewById(R.id.tvOrderId);
            tvCustomerInfo = v.findViewById(R.id.tvCustomerInfo);
            tvOrderProducts = v.findViewById(R.id.tvOrderProducts);
            tvOrderTime = v.findViewById(R.id.tvOrderTime);
            tvOrderStatus = v.findViewById(R.id.tvOrderStatus);
            btnAssignShipper = v.findViewById(R.id.btnAssignShipper);
            btnViewDetail = v.findViewById(R.id.btnViewDetail);
            btnDeleteOrder = v.findViewById(R.id.btnDeleteOrder);
            btnUpdateStatus = v.findViewById(R.id.btnUpdateStatus);
        }
    }
} 