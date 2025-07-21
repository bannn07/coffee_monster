package com.example.coffeeshop;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "cart_channel_id";
    private static final int NOTIF_ID = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d("MainActivity", "=== BẮT ĐẦU KHỞI TẠO APP ===");
        
        // Thêm dữ liệu mẫu cho Product nếu database trống
        AppDatabase db = AppDatabase.getInstance(this);
        ProductDao productDao = db.productDao();
        
        Log.d("MainActivity", "Kiểm tra số lượng sản phẩm: " + productDao.getAll().size());
        
        if (productDao.getAll().isEmpty()) {
            productDao.insert(
                new Product("Cà phê đen", "Đậm đà hương vị truyền thống", 25000,
                        "https://gacoffeeandmore.com/wp-content/uploads/2022/12/Ca-Phe-Den-scaled.jpg"),
                new Product("Cà phê sữa", "Thơm ngon béo ngậy", 30000,
                        "https://down-vn.img.susercontent.com/vn-11134259-7r98o-lxwh64ce9i3f4a"),
                new Product("Latte", "Phong cách Ý hiện đại", 45000,
                        "https://th.bing.com/th/id/OIP.AjHEyCr43oyVUvpWlOr0JQHaHa?w=626&h=626&rs=1&pid=ImgDetMain"),
                new Product("Cappuccino", "Hòa quyện giữa espresso và sữa", 50000,
                        "https://www.kultbohne.de/wp-content/uploads/2024/07/Cappuccino-02.webp"),
                new Product("Mocha", "Vị socola ngọt ngào", 48000,
                        "https://thegoldenlamb.com/wp-content/uploads/2023/07/what-is-a-mocha-1024x640.jpg")
            );
            Log.d("MainActivity", "Đã tạo sản phẩm mẫu");
        }

        // Tạo sẵn tài khoản admin nếu chưa có
        UserDao userDao = db.userDao();
        
        Log.d("MainActivity", "Kiểm tra số lượng user: " + userDao.getAllUsers().size());
        
        User existingAdmin = userDao.getUserByEmail("admin1907@gmail.com");
        Log.d("MainActivity", "Kiểm tra admin tồn tại: " + (existingAdmin != null));
        
        if (existingAdmin == null) {
            User admin = new User("admin1907@gmail.com", "admin1907@gmail.com", "Admin", "Hà Nội", "0123456789", "admin", "123456");
            try {
                userDao.insertUser(admin);
                Log.d("MainActivity", "Đã tạo tài khoản admin thành công");
            } catch (Exception e) {
                Log.e("MainActivity", "Lỗi khi tạo admin: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            Log.d("MainActivity", "Admin đã tồn tại: " + existingAdmin.email);
        }
        
        // Tạo sẵn 2 tài khoản shipper nếu chưa có
        User existingShipper1 = userDao.getUserByEmail("shipper01@gmail.com");
        if (existingShipper1 == null) {
            User shipper1 = new User("shipper01@gmail.com", "shipper01@gmail.com", "Shipper 01", "Hà Nội", "0900000001", "shipper", "123456");
            try {
                userDao.insertUser(shipper1);
                Log.d("MainActivity", "Đã tạo tài khoản shipper 01");
            } catch (Exception e) {
                Log.e("MainActivity", "Lỗi khi tạo shipper 01: " + e.getMessage());
            }
        }
        
        User existingShipper2 = userDao.getUserByEmail("shipper02@gmail.com");
        if (existingShipper2 == null) {
            User shipper2 = new User("shipper02@gmail.com", "shipper02@gmail.com", "Shipper 02", "Hà Nội", "0900000002", "shipper", "123456");
            try {
                userDao.insertUser(shipper2);
                Log.d("MainActivity", "Đã tạo tài khoản shipper 02");
            } catch (Exception e) {
                Log.e("MainActivity", "Lỗi khi tạo shipper 02: " + e.getMessage());
            }
        }

        // Kiểm tra lại sau khi tạo
        Log.d("MainActivity", "Số lượng user sau khi tạo: " + userDao.getAllUsers().size());
        User adminCheck = userDao.getUserByEmail("admin1907@gmail.com");
        Log.d("MainActivity", "Kiểm tra lại admin: " + (adminCheck != null) + (adminCheck != null ? " - " + adminCheck.email : ""));

        // Điều hướng dựa trên user đang đăng nhập từ SharedPreferences
        String currentUserEmail = getSharedPreferences("user", MODE_PRIVATE)
                .getString("current_user_email", null);
        
        Log.d("MainActivity", "Email từ SharedPreferences: " + currentUserEmail);
        
        User user = null;
        if (currentUserEmail != null) {
            user = db.userDao().getCurrentUserByEmail(currentUserEmail);
            Log.d("MainActivity", "User từ email: " + (user != null ? user.email : "null"));
        }
        
        if (user != null) {
            Log.d("MainActivity", "Tìm thấy user đã đăng nhập: " + user.email);
            checkCartAndNotify();
            startActivity(new Intent(this, ProductListActivity.class));
        } else {
            Log.d("MainActivity", "Không tìm thấy user, chuyển đến LoginActivity");
            startActivity(new Intent(this, LoginActivity.class));
        }

        finish(); // Đóng MainActivity
    }

    private void checkCartAndNotify() {
        AppDatabase db = AppDatabase.getInstance(this);
        List<CartItem> cartItems = db.cartDao().getAll();

        if (!cartItems.isEmpty()) {
            createNotificationChannel();

            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_cart)
                    .setContentTitle("Giỏ hàng của bạn đang chờ")
                    .setContentText("Bạn có sản phẩm chưa thanh toán trong giỏ hàng.")
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT);

            NotificationManagerCompat manager = NotificationManagerCompat.from(this);
            manager.notify(NOTIF_ID, builder.build());
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Cart Notification";
            String description = "Thông báo khi có sản phẩm trong giỏ";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}
