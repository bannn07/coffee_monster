package com.example.coffeeshop;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AdminVoucherActivity extends AppCompatActivity {
    private RecyclerView rvVouchers;
    private AdminVoucherAdapter adapter;
    private List<Voucher> voucherList = new ArrayList<>();
    private AppDatabase db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_voucher);

        rvVouchers = findViewById(R.id.rvVouchers);
        rvVouchers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminVoucherAdapter(voucherList, new AdminVoucherAdapter.OnVoucherActionListener() {
            @Override
            public void onEdit(Voucher voucher) {
                showVoucherDialog(voucher);
            }
            @Override
            public void onDelete(Voucher voucher) {
                new AlertDialog.Builder(AdminVoucherActivity.this)
                        .setTitle("Xác nhận xoá")
                        .setMessage("Bạn có chắc chắn muốn xoá voucher này?")
                        .setPositiveButton("Xoá", (d, w) -> {
                            db.voucherDao().deleteVoucher(voucher);
                            loadVouchers();
                        })
                        .setNegativeButton("Huỷ", null)
                        .show();
            }
            @Override
            public void onToggleActive(Voucher voucher) {
                voucher.setActive(!voucher.isActive());
                db.voucherDao().updateVoucher(voucher);
                loadVouchers();
            }
        });
        rvVouchers.setAdapter(adapter);

        db = AppDatabase.getInstance(this);
        loadVouchers();

        MaterialButton btnAdd = findViewById(R.id.btnAddVoucher);
        btnAdd.setOnClickListener(v -> showVoucherDialog(null));
        findViewById(R.id.btnBackVoucher).setOnClickListener(v -> finish());
    }

    private void loadVouchers() {
        voucherList.clear();
        voucherList.addAll(db.voucherDao().getAllVouchers());
        adapter.notifyDataSetChanged();
    }

    private void showVoucherDialog(@Nullable Voucher voucher) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_voucher, null);
        EditText etCode = view.findViewById(R.id.etVoucherCode);
        EditText etDesc = view.findViewById(R.id.etVoucherDesc);
        Spinner spType = view.findViewById(R.id.spVoucherType);
        EditText etValue = view.findViewById(R.id.etVoucherValue);
        EditText etMinOrder = view.findViewById(R.id.etVoucherMinOrder);
        EditText etExpiry = view.findViewById(R.id.etVoucherExpiry);
        Switch swActive = view.findViewById(R.id.swVoucherActive);
        EditText etMinOrders = view.findViewById(R.id.etVoucherMinOrders);
        Button btnRandomCode = view.findViewById(R.id.btnRandomVoucherCode);
        EditText etLimit = view.findViewById(R.id.etVoucherLimit);

        // Setup spinner
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new String[]{"percent", "amount"});
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(typeAdapter);

        // Nếu sửa thì fill dữ liệu
        if (voucher != null) {
            etCode.setText(voucher.getCode());
            etDesc.setText(voucher.getDescription());
            spType.setSelection("percent".equals(voucher.getDiscountType()) ? 0 : 1);
            etValue.setText(String.valueOf(voucher.getDiscountValue()));
            etMinOrder.setText(String.valueOf(voucher.getMinOrder()));
            etExpiry.setText(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(voucher.getExpiry()));
            etExpiry.setTag(voucher.getExpiry());
            swActive.setChecked(voucher.isActive());
            etMinOrders.setText(String.valueOf(voucher.getMinOrders()));
            etLimit.setText(String.valueOf(voucher.getUserLimit()));
        }

        // Chọn ngày hết hạn
        etExpiry.setInputType(InputType.TYPE_NULL);
        etExpiry.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view1, y, m, d) -> {
                cal.set(y, m, d);
                // Đặt giờ phút giây là 23:59:59 để hết hạn cuối ngày
                cal.set(Calendar.HOUR_OF_DAY, 23);
                cal.set(Calendar.MINUTE, 59);
                cal.set(Calendar.SECOND, 59);
                cal.set(Calendar.MILLISECOND, 999);
                etExpiry.setText(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.getTimeInMillis()));
                etExpiry.setTag(cal.getTimeInMillis());
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnRandomCode.setOnClickListener(v1 -> {
            String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
            StringBuilder sb = new StringBuilder();
            java.util.Random rand = new java.util.Random();
            int len = 8 + rand.nextInt(3); // 8-10 ký tự
            for (int i = 0; i < len; i++) {
                sb.append(chars.charAt(rand.nextInt(chars.length())));
            }
            etCode.setText(sb.toString());
        });

        new AlertDialog.Builder(this)
                .setTitle(voucher == null ? "Thêm voucher" : "Sửa voucher")
                .setView(view)
                .setPositiveButton("Lưu", (d, w) -> {
                    String code = etCode.getText().toString().trim();
                    String desc = etDesc.getText().toString().trim();
                    String type = spType.getSelectedItem().toString();
                    String valueStr = etValue.getText().toString().trim();
                    String minOrderStr = etMinOrder.getText().toString().trim();
                    String expiryStr = etExpiry.getText().toString().trim();
                    boolean isActive = swActive.isChecked();
                    int requiredPoints = 0;
                    int minOrders = 0;
                    int userLimit = 0;
                    try { minOrders = Integer.parseInt(etMinOrders.getText().toString().trim()); } catch (Exception ignored) {}
                    try { userLimit = Integer.parseInt(etLimit.getText().toString().trim()); } catch (Exception ignored) {}
                    // Validate
                    if (code.isEmpty() || code.length() > 10) {
                        Toast.makeText(this, "Mã voucher không được để trống và tối đa 10 ký tự!", Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (desc.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập mô tả!", Toast.LENGTH_LONG).show();
                        return;
                    }
                    int value, minOrder;
                    try {
                        value = Integer.parseInt(valueStr);
                        minOrder = Integer.parseInt(minOrderStr);
                    } catch (Exception e) {
                        Toast.makeText(this, "Giá trị giảm giá và đơn tối thiểu phải là số!", Toast.LENGTH_LONG).show();
                        return;
                    }
                    long expiry;
                    try {
                        expiry = etExpiry.getTag() != null ? (long) etExpiry.getTag() : System.currentTimeMillis();
                    } catch (Exception e) {
                        Toast.makeText(this, "Ngày hết hạn không hợp lệ!", Toast.LENGTH_LONG).show();
                        return;
                    }
                    // Kiểm tra trùng mã
                    Voucher existed = db.voucherDao().getByCode(code);
                    if (voucher == null && existed != null) {
                        Toast.makeText(this, "Mã voucher đã tồn tại!", Toast.LENGTH_LONG).show();
                        return;
                    }
                    try {
                        if (voucher == null) {
                            Voucher v = new Voucher(code, desc, type, value, minOrder, expiry, isActive, requiredPoints);
                            v.setMinOrders(minOrders);
                            v.setUserLimit(userLimit);
                            db.voucherDao().insertVoucher(v);
                        } else {
                            voucher.setCode(code);
                            voucher.setDescription(desc);
                            voucher.setDiscountType(type);
                            voucher.setDiscountValue(value);
                            voucher.setMinOrder(minOrder);
                            voucher.setExpiry(expiry);
                            voucher.setActive(isActive);
                            voucher.setRequiredPoints(requiredPoints);
                            voucher.setMinOrders(minOrders);
                            voucher.setUserLimit(userLimit);
                            db.voucherDao().updateVoucher(voucher);
                        }
                        loadVouchers();
                        Toast.makeText(this, "Lưu voucher thành công!", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Toast.makeText(this, "Lỗi khi lưu voucher: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        e.printStackTrace();
                    }
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }
} 