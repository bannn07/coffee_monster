package com.example.coffeeshop;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    private UserDao userDao;
    private ProductDao productDao;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        AppDatabase db = AppDatabase.getInstance(this);
        userDao = db.userDao();
        productDao = db.productDao();

        Log.d("SplashActivity", "=== BẮT ĐẦU KHỞI TẠO APP ===");
        
        // Thêm dữ liệu mẫu cho Product nếu database trống
        
        Log.d("SplashActivity", "Kiểm tra số lượng sản phẩm: " + productDao.getAll().size());
        
        // Chỉ tạo dữ liệu mẫu nếu user và product đều rỗng
        if (userDao.getAllUsers().isEmpty() && productDao.getAll().isEmpty()) {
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
            Log.d("SplashActivity", "Đã tạo sản phẩm mẫu");
        }

        // Tạo sẵn tài khoản admin nếu chưa có
        
        Log.d("SplashActivity", "Kiểm tra số lượng user: " + userDao.getAllUsers().size());
        
        User existingAdmin = userDao.getUserByEmail("admin1907@gmail.com");
        Log.d("SplashActivity", "Kiểm tra admin tồn tại: " + (existingAdmin != null));
        
        if (existingAdmin == null) {
            User admin = new User("admin1907@gmail.com", "admin1907@gmail.com", "Admin", "Hà Nội", "0123456789", "admin", "123456");
            try {
                userDao.insertUser(admin);
                Log.d("SplashActivity", "Đã tạo tài khoản admin thành công");
            } catch (Exception e) {
                Log.e("SplashActivity", "Lỗi khi tạo admin: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            Log.d("SplashActivity", "Admin đã tồn tại: " + existingAdmin.email);
        }
        
        // Tạo sẵn 2 tài khoản shipper nếu chưa có
        User existingShipper1 = userDao.getUserByEmail("shipper01@gmail.com");
        if (existingShipper1 == null) {
            User shipper1 = new User("shipper01@gmail.com", "shipper01@gmail.com", "Shipper 01", "Hà Nội", "0900000001", "shipper", "123456");
            try {
                userDao.insertUser(shipper1);
                Log.d("SplashActivity", "Đã tạo tài khoản shipper 01");
            } catch (Exception e) {
                Log.e("SplashActivity", "Lỗi khi tạo shipper 01: " + e.getMessage());
            }
        }
        
        User existingShipper2 = userDao.getUserByEmail("shipper02@gmail.com");
        if (existingShipper2 == null) {
            User shipper2 = new User("shipper02@gmail.com", "shipper02@gmail.com", "Shipper 02", "Hà Nội", "0900000002", "shipper", "123456");
            try {
                userDao.insertUser(shipper2);
                Log.d("SplashActivity", "Đã tạo tài khoản shipper 02");
            } catch (Exception e) {
                Log.e("SplashActivity", "Lỗi khi tạo shipper 02: " + e.getMessage());
            }
        }

        // Kiểm tra lại sau khi tạo
        Log.d("SplashActivity", "Số lượng user sau khi tạo: " + userDao.getAllUsers().size());
        User adminCheck = userDao.getUserByEmail("admin1907@gmail.com");
        Log.d("SplashActivity", "Kiểm tra lại admin: " + (adminCheck != null) + (adminCheck != null ? " - " + adminCheck.email : ""));

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            String email = getSharedPreferences("user", MODE_PRIVATE).getString("current_user_email", null);
            User user = null;
            if (email != null) {
                user = db.userDao().getUserByEmail(email);
            }
            if (user == null) {
                Log.d("SplashActivity", "Không tìm thấy user đã đăng nhập, chuyển đến LoginActivity");
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            } else {
                Log.d("SplashActivity", "Tìm thấy user đã đăng nhập: " + user.email + " với role: " + user.role);
                String role = user.getRole();
                Intent i;
                switch (role) {
                    case "admin":
                        i = new Intent(this, AdminDashboardActivity.class); 
                        Log.d("SplashActivity", "Chuyển đến AdminDashboardActivity");
                        break;
                    case "shipper":
                        i = new Intent(this, ShipperOrdersActivity.class); 
                        Log.d("SplashActivity", "Chuyển đến ShipperOrdersActivity");
                        break;
                    default:
                        i = new Intent(this, CustomerHomeActivity.class); 
                        Log.d("SplashActivity", "Chuyển đến CustomerHomeActivity");
                        break;
                }
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                finish();
            }
        }, 2500); // 2.5 giây
    }
} 