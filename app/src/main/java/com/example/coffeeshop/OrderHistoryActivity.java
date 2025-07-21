package com.example.coffeeshop;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private OrderHistoryAdapter adapter;
    private List<Order> orderList = new ArrayList<>();
    private AppDatabase db;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        recyclerView = findViewById(R.id.recyclerOrderHistory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderHistoryAdapter(orderList, order -> showOrderDetail(order));
        recyclerView.setAdapter(adapter);

        db = AppDatabase.getInstance(this);
        String email = getSharedPreferences("user", MODE_PRIVATE).getString("current_user_email", null);
        if (email == null) {
            Toast.makeText(this, "Không tìm thấy tài khoản!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        currentUser = db.userDao().getUserByEmail(email);
        if (currentUser == null) {
            Toast.makeText(this, "Không tìm thấy tài khoản!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        loadOrders();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void loadOrders() {
        orderList.clear();
        orderList.addAll(db.orderDao().getAllByCustomer(currentUser.getUid()));
        adapter.notifyDataSetChanged();
    }

    private void showOrderDetail(Order order) {
        // Có thể mở dialog hoặc activity chi tiết đơn hàng
        StringBuilder sb = new StringBuilder();
        sb.append("Mã đơn: #").append(order.getId()).append("\n");
        sb.append("Trạng thái: ").append(order.getStatus()).append("\n");
        sb.append("Nhận lúc: ").append(android.text.format.DateFormat.format("HH:mm, dd/MM/yyyy", order.getPickupTime())).append("\n");
        sb.append("Sản phẩm: ");
        if (order.getProductList() != null) {
            for (CartItem item : order.getProductList()) {
                sb.append(item.name).append(" x").append(item.quantity).append(", ");
            }
        }
        sb.append("\nTổng tiền: ");
        int total = 0;
        if (order.getDiscountedTotal() > 0) {
            total = order.getDiscountedTotal();
        } else if (order.getProductList() != null) {
            for (CartItem item : order.getProductList()) {
                total += item.price * item.quantity;
            }
        }
        sb.append(String.format("%,d đ", total));
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Chi tiết đơn hàng")
                .setMessage(sb.toString())
                .setPositiveButton("OK", null)
                .show();
    }
} 