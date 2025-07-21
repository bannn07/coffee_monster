package com.example.coffeeshop;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import android.content.Intent;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ShipperOrdersActivity extends AppCompatActivity {
    private RecyclerView rvOrders;
    private ShipperOrderAdapter adapter;
    private List<Order> orderList = new ArrayList<>();
    private AppDatabase db;
    private String shipperId;
    private static final String CHANNEL_ID = "shipper_order_channel";
    private UserDao userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shipper_orders);

        Log.d("ShipperOrdersActivity", "=== BẮT ĐẦU KHỞI TẠO SHIPPER ORDERS ===");

        rvOrders = findViewById(R.id.rvShipperOrders);
        Log.d("ShipperOrdersActivity", "RecyclerView found: " + (rvOrders != null));
        
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ShipperOrderAdapter(orderList, this::onUpdateStatus);
        rvOrders.setAdapter(adapter);
        Log.d("ShipperOrdersActivity", "Adapter set với " + orderList.size() + " items");

        // Xử lý nút logout
        Button btnLogout = findViewById(R.id.btnLogoutShipper);
        btnLogout.setOnClickListener(v -> {
            Log.d("ShipperOrdersActivity", "Shipper logout");
            getSharedPreferences("user", MODE_PRIVATE)
                .edit()
                .remove("current_user_email")
                .apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        db = AppDatabase.getInstance(this);
        
        // Lấy email của user đang đăng nhập từ SharedPreferences
        String currentUserEmail = getSharedPreferences("user", MODE_PRIVATE)
                .getString("current_user_email", null);
        
        Log.d("ShipperOrdersActivity", "Email từ SharedPreferences: " + currentUserEmail);
        
        User user = null;
        if (currentUserEmail != null) {
            user = db.userDao().getCurrentUserByEmail(currentUserEmail);
            Log.d("ShipperOrdersActivity", "User từ email: " + (user != null ? user.email : "null"));
        }
        
        if (user == null) {
            Log.e("ShipperOrdersActivity", "Không tìm thấy user hiện tại!");
            Toast.makeText(this, "Không tìm thấy thông tin shipper!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        shipperId = user.getUid();
        Log.d("ShipperOrdersActivity", "Shipper hiện tại: " + user.getEmail() + " với ID: " + shipperId);
        Log.d("ShipperOrdersActivity", "Role: " + user.role);
        
        userDao = db.userDao();
        loadOrders();
        createNotificationChannel();
        
        Log.d("ShipperOrdersActivity", "=== KẾT THÚC KHỞI TẠO SHIPPER ORDERS ===");
    }

    private void loadOrders() {
        Log.d("ShipperOrdersActivity", "=== BẮT ĐẦU LOAD ORDERS ===");
        Log.d("ShipperOrdersActivity", "Shipper ID: " + shipperId);
        
        // Lấy tất cả đơn hàng từ database
        List<Order> allOrders = db.orderDao().getAll();
        Log.d("ShipperOrdersActivity", "Tổng số đơn hàng trong DB: " + allOrders.size());
        
        // Log chi tiết từng đơn hàng
        for (Order order : allOrders) {
            Log.d("ShipperOrdersActivity", "Order ID: " + order.getId() + 
                  ", ShipperID: " + order.getShipperId() + 
                  ", Status: " + order.getStatus() + 
                  ", Customer: " + order.getCustomerName());
        }
        
        // Lấy đơn hàng của shipper này
        List<Order> shipperOrders = db.orderDao().getByShipper(shipperId);
        Log.d("ShipperOrdersActivity", "Số đơn hàng của shipper " + shipperId + ": " + shipperOrders.size());
        
        orderList.clear();
        for (Order o : shipperOrders) {
            Log.d("ShipperOrdersActivity", "Kiểm tra order " + o.getId() + " với status: " + o.getStatus());
            if (!"done".equals(o.getStatus())) {
                orderList.add(o);
                Log.d("ShipperOrdersActivity", "Thêm order " + o.getId() + " vào danh sách hiển thị");
            } else {
                Log.d("ShipperOrdersActivity", "Bỏ qua order " + o.getId() + " vì đã done");
            }
        }
        
        Log.d("ShipperOrdersActivity", "Số đơn hàng sẽ hiển thị: " + orderList.size());
        adapter.notifyDataSetChanged();
        Log.d("ShipperOrdersActivity", "Đã notify adapter");
        
        // Kiểm tra RecyclerView
        Log.d("ShipperOrdersActivity", "RecyclerView width: " + rvOrders.getWidth() + ", height: " + rvOrders.getHeight());
        Log.d("ShipperOrdersActivity", "RecyclerView visibility: " + rvOrders.getVisibility());
        
        Log.d("ShipperOrdersActivity", "=== KẾT THÚC LOAD ORDERS ===");
        
        // Nếu không có đơn hàng nào, tạo test order
        if (orderList.isEmpty()) {
            Log.d("ShipperOrdersActivity", "Không có đơn hàng nào, tạo test order");
            // createTestOrderForShipper(); // XÓA DÒNG SAU (nếu có):
        }
    }

    private void showOrderNotification(Order order, boolean isNew) {
        String title = isNew ? "Đơn hàng mới được phân công" : "Cập nhật trạng thái đơn hàng";
        String content = isNew ?
                ("Bạn vừa được phân công đơn #" + order.getId()) :
                ("Đơn #" + order.getId() + " đã chuyển sang trạng thái: " + order.getStatus());
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_cart)
                .setContentTitle(title)
                .setContentText(content)
                .setPriority(NotificationCompat.PRIORITY_HIGH);
        NotificationManagerCompat manager = NotificationManagerCompat.from(this);
        manager.notify(order.getId().hashCode(), builder.build());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Shipper Order";
            String description = "Thông báo đơn hàng cho shipper";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void onUpdateStatus(Order order) {
        String currentStatus = order.getStatus();
        if ("done".equals(currentStatus) || "canceled".equals(currentStatus)) {
            Toast.makeText(this, "Đơn đã hoàn thành hoặc đã huỷ, không thể thay đổi trạng thái!", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] options;
        if ("processing".equals(currentStatus)) {
            options = new String[]{"Chuyển sang delivering", "Huỷ đơn hàng"};
        } else if ("delivering".equals(currentStatus)) {
            options = new String[]{"Chuyển sang done", "Huỷ đơn hàng"};
        } else {
            Toast.makeText(this, "Đơn đã hoàn thành hoặc đã huỷ!", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Cập nhật trạng thái đơn hàng")
                .setItems(options, (dialog, which) -> {
                    if (options[which].contains("delivering")) {
                        order.setStatus("delivering");
                    } else if (options[which].contains("done")) {
                        order.setStatus("done");
                    } else if (options[which].contains("Huỷ")) {
                        order.setStatus("canceled");
                    }
                    db.orderDao().update(order);
                    Toast.makeText(this, "Đã cập nhật trạng thái!", Toast.LENGTH_SHORT).show();
                    if ("done".equals(order.getStatus())) {
                        rewardPointsToCustomer(order);
                    }
                    loadOrders();
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void rewardPointsToCustomer(Order order) {
        // Tính điểm: 1 điểm cho mỗi 10.000đ tổng đơn
        int total = 0;
        if (order.getProductList() != null) {
            for (CartItem item : order.getProductList()) {
                total += item.price * item.quantity;
            }
        }
        int points = total / 10000;
        if (points <= 0) return;
        String customerId = order.getCustomerId();
        User user = userDao.getUserById(customerId);
        if (user != null) {
            user.points += points;
            userDao.insertUser(user);
            Toast.makeText(this, "Khách đã được cộng " + points + " điểm!", Toast.LENGTH_SHORT).show();
        }
    }
}
