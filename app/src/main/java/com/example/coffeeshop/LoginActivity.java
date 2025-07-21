package com.example.coffeeshop;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {
    TextInputEditText etEmail, etPassword;
    TextInputLayout layoutEmail, layoutPassword;
    MaterialButton btnLogin;
    TextView tvSignup;

    private UserDao userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPassword = findViewById(R.id.layoutPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignup = findViewById(R.id.tvSignup);

        userDao = AppDatabase.getInstance(this).userDao();

        btnLogin.setOnClickListener(v -> login());
        tvSignup.setOnClickListener(v -> startActivity(new Intent(this, SignUpActivity.class)));
    }

    private void login() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String pass  = etPassword.getText() != null ? etPassword.getText().toString() : "";
        boolean valid = true;
        layoutEmail.setError(null);
        layoutPassword.setError(null);

        if (email.isEmpty()) {
            layoutEmail.setError("Vui lòng nhập email");
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError("Email không hợp lệ");
            valid = false;
        }
        if (pass.isEmpty()) {
            layoutPassword.setError("Vui lòng nhập mật khẩu");
            valid = false;
        } else if (pass.length() < 6) {
            layoutPassword.setError("Mật khẩu tối thiểu 6 ký tự");
            valid = false;
        }
        if (!valid) return;

        Log.d("LoginActivity", "=== BẮT ĐẦU ĐĂNG NHẬP ===");
        Log.d("LoginActivity", "Email nhập: " + email);
        Log.d("LoginActivity", "Password nhập: " + pass);
        
        // Kiểm tra tất cả user trong database
        java.util.List<User> allUsers = userDao.getAllUsers();
        Log.d("LoginActivity", "Tổng số user trong database: " + allUsers.size());
        for (User u : allUsers) {
            Log.d("LoginActivity", "User: " + u.email + " - Role: " + u.role + " - Password: " + u.password);
        }
        
        User user = userDao.getUserByEmail(email);
        Log.d("LoginActivity", "Tìm user với email: " + email + ", kết quả: " + (user != null));
        
        if (user == null || !pass.equals(user.password)) {
            layoutPassword.setError("Sai tài khoản hoặc mật khẩu");
            return;
        }
        
        Log.d("LoginActivity", "Tìm thấy user: " + user.email + " - Role: " + user.role);
        Log.d("LoginActivity", "So sánh password: '" + pass + "' vs '" + user.password + "'");
        Log.d("LoginActivity", "Password khớp: " + pass.equals(user.password));
        
        // Lưu trạng thái đăng nhập
        getSharedPreferences("user", MODE_PRIVATE)
            .edit()
            .putString("current_user_email", user.email)
            .apply();
        
        // Đăng nhập thành công, chuyển màn hình theo role
        if (user.role != null) {
            Intent i;
            switch (user.role) {
                case "admin":
                    i = new Intent(this, AdminDashboardActivity.class); 
                    Log.d("LoginActivity", "Chuyển đến AdminDashboardActivity");
                    break;
                case "shipper":
                    i = new Intent(this, ShipperOrdersActivity.class); 
                    Log.d("LoginActivity", "Chuyển đến ShipperOrdersActivity");
                    break;
                default:
                    i = new Intent(this, CustomerHomeActivity.class); 
                    Log.d("LoginActivity", "Chuyển đến CustomerHomeActivity");
                    break;
            }
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        }
    }
}

