package com.example.coffeeshop;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class RedeemVoucherActivity extends AppCompatActivity {
    private RecyclerView rvVouchers;
    private RedeemVoucherAdapter adapter;
    private List<Voucher> voucherList = new ArrayList<>();
    private int userPoints = 0;
    private AppDatabase db;
    private User currentUser;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_redeem_voucher);

        rvVouchers = findViewById(R.id.rvRedeemVouchers);
        rvVouchers.setLayoutManager(new LinearLayoutManager(this));
        db = AppDatabase.getInstance(this);
        loadUserPointsAndVouchers();
    }

    private void loadUserPointsAndVouchers() {
        // Lấy email của user đang đăng nhập từ SharedPreferences
        String currentUserEmail = getSharedPreferences("user", MODE_PRIVATE)
                .getString("current_user_email", null);
        
        if (currentUserEmail != null) {
            currentUser = db.userDao().getCurrentUserByEmail(currentUserEmail);
        } else {
            currentUser = null;
        }
        
        if (currentUser != null) {
            userPoints = currentUser.getPoints();
        } else {
            userPoints = 0;
        }
        loadVouchers();
    }

    private void loadVouchers() {
        voucherList = db.voucherDao().getAllVouchers();
        adapter = new RedeemVoucherAdapter(voucherList, userPoints, this::onRedeemVoucher);
        rvVouchers.setAdapter(adapter);
    }

    private void onRedeemVoucher(Voucher voucher) {
        if (userPoints < voucher.getRequiredPoints()) {
            Toast.makeText(this, "Bạn không đủ điểm để đổi voucher này!", Toast.LENGTH_SHORT).show();
            return;
        }
        // Trừ điểm user
        int newPoints = userPoints - voucher.getRequiredPoints();
        db.userDao().updatePoints(currentUser.getUid(), newPoints);
        Toast.makeText(this, "Đổi voucher thành công!", Toast.LENGTH_SHORT).show();
        loadUserPointsAndVouchers();
    }
} 