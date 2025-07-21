package com.example.coffeeshop;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;
import androidx.appcompat.app.AlertDialog;

public class CustomerHomeActivity extends AppCompatActivity {
    private RecyclerView rvProducts;
    private ProductAdapter adapter;
    private List<Product> productList = new ArrayList<>();
    private AppDatabase db;
    private String currentUserId;
    private List<NotificationItem> notificationList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_home);

        rvProducts = findViewById(R.id.rvProducts);
        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(productList,
            p -> {
                // Xem chi tiết sản phẩm
                Intent i = new Intent(CustomerHomeActivity.this, ProductDetailsActivity.class);
                i.putExtra("productId", p.id);
                startActivity(i);
            },
            p -> addToCart(p)
        );
        rvProducts.setAdapter(adapter);

        db = AppDatabase.getInstance(this);
        
        // Lấy email của user đang đăng nhập từ SharedPreferences
        String currentUserEmail = getSharedPreferences("user", MODE_PRIVATE)
                .getString("current_user_email", null);
        
        Log.d("CustomerHomeActivity", "Email từ SharedPreferences: " + currentUserEmail);
        
        User user = null;
        if (currentUserEmail != null) {
            user = db.userDao().getCurrentUserByEmail(currentUserEmail);
            Log.d("CustomerHomeActivity", "User từ email: " + (user != null ? user.email : "null"));
        }
        
        if (user == null) {
            Toast.makeText(this, "Không tìm thấy thông tin người dùng!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        currentUserId = user.getUid();
        Log.d("CustomerHomeActivity", "Customer hiện tại: " + user.getEmail() + " với ID: " + currentUserId);
        
        loadProducts();
        setupBottomNav();
        Button btnNotification = findViewById(R.id.btnNotification);
        btnNotification.setOnClickListener(v -> {
            if (notificationList.isEmpty()) {
                Toast.makeText(this, "Không có thông báo nào!", Toast.LENGTH_SHORT).show();
                return;
            }
            RecyclerView rv = new RecyclerView(this);
            rv.setLayoutManager(new LinearLayoutManager(this));
            androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Thông báo")
                .setView(rv)
                .setPositiveButton("OK", null)
                .show();
            final NotificationAdapter[] adapter = new NotificationAdapter[1];
            adapter[0] = new NotificationAdapter(notificationList, pos -> {
                notificationList.remove(pos);
                adapter[0].notifyItemRemoved(pos);
                if (notificationList.isEmpty()) dialog.dismiss();
            });
            rv.setAdapter(adapter[0]);
        });
        loadVoucherNotifications();
        loadOrderNotifications();
    }

    private void loadProducts() {
        productList.clear();
        productList.addAll(db.productDao().getAll());
        adapter.notifyDataSetChanged();
    }

    private void addToCart(Product p) {
        CartItem item = new CartItem(p.id, p.name, 1, p.price);
        db.cartDao().insert(item);
        Toast.makeText(this, "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
    }

    private void setupBottomNav() {
        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                // Đã ở Home, không làm gì cả!
                return true;
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(this, CartActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
//            } else if (id == R.id.nav_chat) {
//                startActivity(new Intent(this, ChatActivity.class));
//                return true;
            } else if (id == R.id.nav_map) {
                startActivity(new Intent(this, MapActivity.class));
                return true;
            }
            return false;
        });
        nav.setSelectedItemId(R.id.nav_home);
    }

    private void loadVoucherNotifications() {
        List<Voucher> vouchers = db.voucherDao().getAllVouchers();
        long now = System.currentTimeMillis();
        notificationList.removeIf(n -> n.message != null && n.message.contains("voucher mới")); // Xóa thông báo voucher cũ (nếu có)
        // Lấy danh sách voucherCode đã dùng
        List<Order> orders = db.orderDao().getAllByCustomer(currentUserId);
        java.util.Set<String> usedVouchers = new java.util.HashSet<>();
        for (Order o : orders) {
            if (o.getVoucherCode() != null && !o.getVoucherCode().isEmpty()) {
                usedVouchers.add(o.getVoucherCode());
            }
        }
        for (Voucher v : vouchers) {
            if (v.isActive() && v.getExpiry() > now && !usedVouchers.contains(v.getCode())) {
                String type = "percent".equals(v.getDiscountType()) ? (v.getDiscountValue() + "%") : (v.getDiscountValue() + "đ");
                String msg = "- Bạn vừa nhận được voucher mới: " + v.getCode()
                    + "\n  • Loại: " + type
                    + "\n  • Đơn tối thiểu: " + String.format("%,d", v.getMinOrder()) + "đ"
                    + (v.getMinOrders() > 0 ? ("\n  • Áp dụng cho khách đã mua ≥ " + v.getMinOrders() + " đơn") : "")
                    + "\n  • HSD: " + android.text.format.DateFormat.format("dd/MM/yyyy", v.getExpiry());
                notificationList.add(new NotificationItem(msg, now));
            }
        }
    }

    private void loadOrderNotifications() {
        String key = "notifications_" + currentUserId;
        android.content.SharedPreferences prefs = getSharedPreferences("notifications", MODE_PRIVATE);
        String all = prefs.getString(key, "");
        if (!all.isEmpty()) {
            String[] notis = all.split("\\|\\|");
            for (String n : notis) {
                if (!n.trim().isEmpty()) {
                    notificationList.add(new NotificationItem(n, System.currentTimeMillis()));
                }
            }
        }
        // Bổ sung: Thông báo chi tiết cho đơn hàng bị canceled
        List<Order> orders = db.orderDao().getAllByCustomer(currentUserId);
        for (Order o : orders) {
            if ("canceled".equals(o.getStatus())) {
                String msg = "- Đơn hàng #" + o.getId() + " của bạn đã bị HUỶ vào lúc "
                        + android.text.format.DateFormat.format("HH:mm, dd/MM/yyyy", o.getPickupTime())
                        + ". Nếu có thắc mắc, vui lòng liên hệ cửa hàng.";
                boolean exists = false;
                for (NotificationItem n : notificationList) {
                    if (n.message.contains("#" + o.getId()) && n.message.contains("HUỶ")) {
                        exists = true; break;
                    }
                }
                if (!exists) {
                    notificationList.add(new NotificationItem(msg, System.currentTimeMillis()));
                }
            }
        }
    }

    public static class NotificationItem {
        public String message;
        public long timestamp;
        public NotificationItem(String message, long timestamp) {
            this.message = message;
            this.timestamp = timestamp;
        }
    }
}
