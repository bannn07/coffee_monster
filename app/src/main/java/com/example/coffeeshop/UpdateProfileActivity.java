package com.example.coffeeshop;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class UpdateProfileActivity extends AppCompatActivity {

    private ImageView avatarPicker;
    private EditText usernameEdit, addressEdit, phoneEdit;
    private Button saveBtn;

    private Uri selectedImageUri = null;
    private String avatarBase64 = "";

    private UserDao userDao;
    private String uid;

    private static final int PICK_IMAGE_REQUEST = 1234;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_profile);

        avatarPicker = findViewById(R.id.avatarPicker);
        usernameEdit = findViewById(R.id.usernameEdit);
        addressEdit  = findViewById(R.id.addressEdit);
        phoneEdit    = findViewById(R.id.phoneEdit);
        saveBtn      = findViewById(R.id.saveBtn);

        userDao = AppDatabase.getInstance(this).userDao();
        
        // Lấy email của user đang đăng nhập từ SharedPreferences
        String currentUserEmail = getSharedPreferences("user", MODE_PRIVATE)
                .getString("current_user_email", null);
        
        Log.d("UpdateProfileActivity", "Email từ SharedPreferences: " + currentUserEmail);
        
        User currentUser = null;
        if (currentUserEmail != null) {
            currentUser = userDao.getCurrentUserByEmail(currentUserEmail);
            Log.d("UpdateProfileActivity", "User từ email: " + (currentUser != null ? currentUser.email : "null"));
        }
        
        if (currentUser == null) {
            Toast.makeText(this, "Không tìm thấy tài khoản!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        uid = currentUser.getUid();
        Log.d("UpdateProfileActivity", "Đang cập nhật profile cho user: " + currentUser.getEmail());

        loadUserProfile();

        avatarPicker.setOnClickListener(v -> openImagePicker());
        saveBtn.setOnClickListener(v -> saveUserProfile());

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
                finish();
                return true;
            }
            return false;
        });
    }

    private void loadUserProfile() {
        User user = userDao.getUserById(uid);
        if (user != null) {
            usernameEdit.setText(user.username);
            addressEdit.setText(user.address);
            phoneEdit.setText(user.phone);
            if (user.avatarBase64 != null && !user.avatarBase64.isEmpty()) {
                byte[] imageBytes = Base64.decode(user.avatarBase64, Base64.DEFAULT);
                Glide.with(UpdateProfileActivity.this)
                        .asBitmap()
                        .load(imageBytes)
                        .transform(new CircleCrop())
                        .into(avatarPicker);
            }
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Chọn ảnh"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                Glide.with(this)
                        .load(bitmap)
                        .transform(new CircleCrop())
                        .into(avatarPicker);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
                byte[] imageBytes = baos.toByteArray();
                avatarBase64 = Base64.encodeToString(imageBytes, Base64.DEFAULT);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Không thể xử lý ảnh", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveUserProfile() {
        String name = usernameEdit.getText().toString().trim();
        String address = addressEdit.getText().toString().trim();
        String phone = phoneEdit.getText().toString().trim();
        if (name.isEmpty() || address.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }
        User user = userDao.getUserById(uid);
        if (user != null) {
            user.username = name;
            user.address = address;
            user.phone = phone;
            if (!avatarBase64.isEmpty()) {
                user.avatarBase64 = avatarBase64;
            }
            userDao.insertUser(user);
            Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(UpdateProfileActivity.this, ProfileActivity.class));
            finish();
        }
    }
}
