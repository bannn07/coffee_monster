package com.example.coffeeshop;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ProfileActivity extends AppCompatActivity {

    // View
    private ImageView avatarImageView;
    private TextView  tvName, tvEmail, tvAddress, tvPhone, tvPoints;
    private Button    updateBtn, logoutBtn;

    private AppDatabase db;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        /* --- Ánh xạ View --- */
        avatarImageView = findViewById(R.id.avatarImageView);
        tvName    = findViewById(R.id.profileName);
        tvEmail   = findViewById(R.id.profileEmail);
        tvAddress = findViewById(R.id.profileAddress);
        tvPhone   = findViewById(R.id.profilePhone);
        tvPoints  = findViewById(R.id.profilePoints);
        updateBtn = findViewById(R.id.updateProfileBtn);
        logoutBtn = findViewById(R.id.logoutBtn);

        db = AppDatabase.getInstance(this);
        
        // Lấy email của user đang đăng nhập từ SharedPreferences
        String currentUserEmail = getSharedPreferences("user", MODE_PRIVATE)
                .getString("current_user_email", null);
        
        Log.d("ProfileActivity", "Email từ SharedPreferences: " + currentUserEmail);
        
        if (currentUserEmail != null) {
            currentUser = db.userDao().getCurrentUserByEmail(currentUserEmail);
            Log.d("ProfileActivity", "Current user từ email: " + (currentUser != null ? currentUser.email : "null"));
        } else {
            currentUser = null;
            Log.e("ProfileActivity", "Không tìm thấy email trong SharedPreferences!");
        }
        
        loadUserData();

        /* --- Sự kiện --- */
        updateBtn.setOnClickListener(v ->
                startActivity(new Intent(this, UpdateProfileActivity.class)));

        logoutBtn.setOnClickListener(v -> {
            Log.d("ProfileActivity", "=== BẮT ĐẦU LOGOUT ===");
            Log.d("ProfileActivity", "User trước khi logout: " + (currentUser != null ? currentUser.email : "null"));
            
            // Xóa thông tin đăng nhập
            getSharedPreferences("user", MODE_PRIVATE)
                .edit()
                .remove("current_user_email")
                .apply();
            
            Log.d("ProfileActivity", "Đã xóa current_user_email khỏi SharedPreferences");
            Log.d("ProfileActivity", "=== KẾT THÚC LOGOUT ===");
            
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        Button btnOrderHistory = findViewById(R.id.btnOrderHistory);
        if (btnOrderHistory != null) {
            btnOrderHistory.setOnClickListener(v -> {
                startActivity(new Intent(this, OrderHistoryActivity.class));
            });
        }

        /* --- Bottom Navigation --- */
        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setSelectedItemId(R.id.nav_profile);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(this, ProductListActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(this, CartActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_map) {
                startActivity(new Intent(this, MapActivity.class));
                finish();
                return true;
//            } else if (id == R.id.nav_chat) {
//                startActivity(new Intent(this, ChatActivity.class));
//                finish();
//                return true;
            } else if (id == R.id.nav_profile) {
                // đang ở đây
                return true;
            }

            return false;
        });
    }

    /* Đọc dữ liệu người dùng và hiển thị */
    private void loadUserData() {
        if (currentUser == null) return;
        tvName   .setText(currentUser.username);
        tvEmail  .setText("Email: "   + currentUser.email);
        tvAddress.setText("Address: " + currentUser.address);
        tvPhone  .setText("Phone: "   + currentUser.phone);
        tvPoints .setText("Điểm thưởng: " + currentUser.points);

        if (currentUser.avatarBase64 != null && !currentUser.avatarBase64.isEmpty()) {
            byte[] bytes = Base64.decode(currentUser.avatarBase64, Base64.DEFAULT);
            Glide.with(ProfileActivity.this)
                    .load(bytes)          // truyền mảng byte
                    .circleCrop()         // bo tròn luôn
                    .into(avatarImageView);
        } else {
            avatarImageView.setImageResource(R.drawable.ic_profile);
        }
    }

    /* Tiện ích chuyển màn hình & đóng hiện tại */
    private void startNext(Class<?> cls) {
        startActivity(new Intent(this, cls));
        finish();
    }
}
