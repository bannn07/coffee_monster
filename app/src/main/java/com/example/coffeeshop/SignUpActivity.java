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

public class SignUpActivity extends AppCompatActivity {
    TextInputEditText etEmail, etPassword, etUsername, etAddress, etPhone;
    TextInputLayout layoutEmail, layoutPassword, layoutUsername, layoutAddress, layoutPhone;
    MaterialButton btnRegister;
    TextView tvLoginRedirect;

    private UserDao userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        layoutEmail = findViewById(R.id.layoutEmailSignup);
        layoutPassword = findViewById(R.id.layoutPasswordSignup);
        layoutUsername = findViewById(R.id.layoutUsernameSignup);
        layoutAddress = findViewById(R.id.layoutAddressSignup);
        layoutPhone = findViewById(R.id.layoutPhoneSignup);
        etEmail = findViewById(R.id.etEmailSignup);
        etPassword = findViewById(R.id.etPasswordSignup);
        etUsername = findViewById(R.id.etUsernameSignup);
        etAddress = findViewById(R.id.etAddressSignup);
        etPhone = findViewById(R.id.etPhoneSignup);
        btnRegister = findViewById(R.id.btnRegister);
        tvLoginRedirect = findViewById(R.id.tvLoginRedirect);

        userDao = AppDatabase.getInstance(this).userDao();

        btnRegister.setOnClickListener(v -> handleRegister());
        tvLoginRedirect.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void handleRegister() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
        String username = etUsername.getText() != null ? etUsername.getText().toString().trim() : "";
        String address = etAddress.getText() != null ? etAddress.getText().toString().trim() : "";
        String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";
        boolean valid = true;
        layoutEmail.setError(null);
        layoutPassword.setError(null);
        layoutUsername.setError(null);
        layoutAddress.setError(null);
        layoutPhone.setError(null);

        if (email.isEmpty()) {
            layoutEmail.setError("Vui lòng nhập email");
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError("Email không hợp lệ");
            valid = false;
        }
        if (password.isEmpty()) {
            layoutPassword.setError("Vui lòng nhập mật khẩu");
            valid = false;
        } else if (password.length() < 6) {
            layoutPassword.setError("Mật khẩu tối thiểu 6 ký tự");
            valid = false;
        }
        if (username.isEmpty()) {
            layoutUsername.setError("Vui lòng nhập tên người dùng");
            valid = false;
        }
        if (address.isEmpty()) {
            layoutAddress.setError("Vui lòng nhập địa chỉ");
            valid = false;
        }
        if (phone.isEmpty() || phone.length() < 9 || !phone.matches("[0-9]+")) {
            layoutPhone.setError("Số điện thoại không hợp lệ");
            valid = false;
        }
        if (!valid) return;

        // Kiểm tra email đã tồn tại chưa
        User existing = userDao.getUserByEmail(email);
        if (existing != null) {
            layoutEmail.setError("Email đã được đăng ký!");
            return;
        }
        
        // Tạo user mới (dùng email làm uid)
        User user = new User(email, email, username, address, phone, "customer", password);
        userDao.insertUser(user);
        Log.d("SignUpActivity", "Đã tạo user mới: " + email);
        
        Toast.makeText(this, "Đăng ký thành công! Vui lòng đăng nhập.", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}


