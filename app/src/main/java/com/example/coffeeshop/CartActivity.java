package com.example.coffeeshop;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {
    private RecyclerView recycler;
    private TextView totalTv, tvVoucherDiscount;
    private EditText etVoucherCode;
    private Button btnApplyVoucher;
    private CartAdapter adapter;
    private List<CartItem> cartItems = new ArrayList<>();
    private CartDao cartDao;
    private OrderDao orderDao;
    private VoucherDao voucherDao;
    private int totalAmount = 0;
    private Voucher appliedVoucher = null;
    private int discountAmount = 0;
    private UserDao userDao;
    private RadioGroup radioGroupDelivery;
    private RadioButton radioPickup, radioDelivery;
    private EditText etDeliveryAddress;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_cart);

        recycler = findViewById(R.id.cartRecyclerView);
        totalTv  = findViewById(R.id.cartTotalTv);
        tvVoucherDiscount = findViewById(R.id.tvVoucherDiscount);
        etVoucherCode = findViewById(R.id.etVoucherCode);
        btnApplyVoucher = findViewById(R.id.btnApplyVoucher);
        Button payBtn = findViewById(R.id.payBtn);

        // Nút quay lại
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
        });

        cartDao = AppDatabase.getInstance(this).cartDao();
        orderDao = AppDatabase.getInstance(this).orderDao();
        voucherDao = AppDatabase.getInstance(this).voucherDao();
        userDao = AppDatabase.getInstance(this).userDao();

        adapter = new CartAdapter(cartItems, this::refreshTotal);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        btnApplyVoucher.setOnClickListener(v -> applyVoucher());
        payBtn.setOnClickListener(v -> handleOrder());
        loadCart();

        radioGroupDelivery = findViewById(R.id.radioGroupDelivery);
        radioPickup = findViewById(R.id.radioPickup);
        radioDelivery = findViewById(R.id.radioDelivery);
        etDeliveryAddress = findViewById(R.id.etDeliveryAddress);
        // Ẩn/hiện EditText địa chỉ theo lựa chọn
        radioGroupDelivery.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioDelivery) {
                etDeliveryAddress.setVisibility(View.VISIBLE);
            } else {
                etDeliveryAddress.setVisibility(View.GONE);
            }
        });

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setSelectedItemId(R.id.nav_cart);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, CustomerHomeActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_cart) {
                return true;
            } else if (id == R.id.nav_map) {
                startActivity(new Intent(this, MapActivity.class));
                finish();
                return true;
//            } else if (id == R.id.nav_chat) {
//                startActivity(new Intent(this, ChatActivity.class));
//                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }

    private void loadCart() {
        cartItems.clear();
        cartItems.addAll(cartDao.getAll());
        adapter.notifyDataSetChanged();
        refreshTotal();
    }

    private void refreshTotal() {
        totalAmount = 0;
        for (CartItem c : cartItems) {
            totalAmount += c.price * c.quantity;
        }
        // Tính giảm giá nếu có voucher
        int finalTotal = totalAmount;
        discountAmount = 0;
        boolean voucherValid = false;
        if (appliedVoucher != null) {
            if (appliedVoucher.isActive() && appliedVoucher.getExpiry() > System.currentTimeMillis() && finalTotal >= appliedVoucher.getMinOrder()) {
                // Kiểm tra số đơn hàng đã mua (nếu có minOrders)
                String currentUserEmail = getSharedPreferences("user", MODE_PRIVATE).getString("current_user_email", null);
                User currentUser = userDao.getUserByEmail(currentUserEmail);
                int ordersCount = 0;
                if (currentUser != null) {
                    ordersCount = orderDao.getAllByCustomer(currentUser.getUid()).size();
                }
                if (ordersCount >= appliedVoucher.getMinOrders()) {
                    if ("percent".equals(appliedVoucher.getDiscountType())) {
                        discountAmount = finalTotal * appliedVoucher.getDiscountValue() / 100;
                    } else {
                        discountAmount = appliedVoucher.getDiscountValue();
                    }
                    if (discountAmount > finalTotal) discountAmount = finalTotal;
                    tvVoucherDiscount.setText("Giảm giá: -" + NumberFormat.getNumberInstance(new Locale("vi", "VN")).format(discountAmount) + " đ");
                    voucherValid = true;
                }
            }
            if (!voucherValid) {
                // Chỉ reset nếu thực sự không hợp lệ
                tvVoucherDiscount.setText("Voucher không hợp lệ hoặc không đủ điều kiện!");
                appliedVoucher = null;
                discountAmount = 0;
            }
        } else {
            tvVoucherDiscount.setText("");
        }
        int pay = totalAmount - discountAmount;
        String money = NumberFormat.getNumberInstance(new Locale("vi", "VN"))
                .format(pay) + " đ";
        totalTv.setText("Tổng: " + money);
    }

    private void applyVoucher() {
        String code = etVoucherCode.getText().toString().trim();
        if (code.isEmpty()) {
            tvVoucherDiscount.setText("Vui lòng nhập mã voucher!");
            appliedVoucher = null;
            refreshTotal();
            return;
        }
        Voucher v = voucherDao.getByCode(code);
        if (v == null || !v.isActive() || v.getExpiry() < System.currentTimeMillis()) {
            tvVoucherDiscount.setText("Mã voucher không hợp lệ hoặc đã hết hạn!");
            appliedVoucher = null;
            refreshTotal();
            return;
        }
        // Kiểm tra đã dùng voucher này chưa
        String currentUserEmail = getSharedPreferences("user", MODE_PRIVATE).getString("current_user_email", null);
        User currentUser = userDao.getUserByEmail(currentUserEmail);
        if (currentUser != null) {
            java.util.List<Order> orders = orderDao.getAllByCustomer(currentUser.getUid());
            for (Order o : orders) {
                if (v.getCode().equals(o.getVoucherCode())) {
                    tvVoucherDiscount.setText("Bạn đã sử dụng voucher này rồi!");
                    appliedVoucher = null;
                    refreshTotal();
                    return;
                }
            }
        }
        // Kiểm tra giới hạn số người dùng
        if (v.getUserLimit() > 0 && v.getUsedCount() >= v.getUserLimit()) {
            tvVoucherDiscount.setText("Voucher đã đạt giới hạn số người sử dụng!");
            appliedVoucher = null;
            refreshTotal();
            return;
        }
        int total = 0;
        for (CartItem c : cartItems) total += c.price * c.quantity;
        if (total < v.getMinOrder()) {
            tvVoucherDiscount.setText("Đơn hàng chưa đủ điều kiện áp dụng!");
            appliedVoucher = null;
            refreshTotal();
            return;
        }
        // Kiểm tra số đơn hàng đã mua
        int ordersCount = 0;
        if (currentUser != null) {
            ordersCount = orderDao.getAllByCustomer(currentUser.getUid()).size();
        }
        if (ordersCount < v.getMinOrders()) {
            tvVoucherDiscount.setText("Bạn cần mua ít nhất " + v.getMinOrders() + " đơn để áp dụng voucher này!");
            appliedVoucher = null;
            refreshTotal();
            return;
        }
        // Nếu hợp lệ, chỉ set lại khi mã khác mã hiện tại hoặc chưa có voucher
        if (appliedVoucher == null || !v.getCode().equals(appliedVoucher.getCode())) {
            appliedVoucher = v;
        }
        tvVoucherDiscount.setText("Đã áp dụng voucher: " + v.getCode());
        refreshTotal();
    }

    private Bitmap generateQr(String content) {
        try {
            BarcodeEncoder encoder = new BarcodeEncoder();
            return encoder.encodeBitmap(content, BarcodeFormat.QR_CODE, 700, 700);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void handleOrder() {
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Giỏ hàng trống!", Toast.LENGTH_SHORT).show();
            return;
        }
        // Hiển thị dialog chọn ngày nhận hàng
        Calendar now = Calendar.getInstance();
        now.add(Calendar.MINUTE, 20);
        DatePickerDialog datePicker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            // Sau khi chọn ngày, mở tiếp TimePickerDialog
            Calendar selected = Calendar.getInstance();
            selected.set(Calendar.YEAR, year);
            selected.set(Calendar.MONTH, month);
            selected.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            int hour = now.get(Calendar.HOUR_OF_DAY);
            int minute = now.get(Calendar.MINUTE);
            TimePickerDialog timePicker = new TimePickerDialog(this, (TimePicker v, int h, int m) -> {
                selected.set(Calendar.HOUR_OF_DAY, h);
                selected.set(Calendar.MINUTE, m);
                selected.set(Calendar.SECOND, 0);
                selected.set(Calendar.MILLISECOND, 0);
                if (selected.getTimeInMillis() < now.getTimeInMillis()) {
                    Toast.makeText(this, "Thời gian nhận hàng phải sau 20 phút!", Toast.LENGTH_SHORT).show();
                    return;
                }
                confirmOrder(selected.getTimeInMillis());
            }, hour, minute, true);
            timePicker.setTitle("Chọn giờ nhận hàng (sau 20 phút)");
            timePicker.show();
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        datePicker.getDatePicker().setMinDate(now.getTimeInMillis());
        datePicker.setTitle("Chọn ngày nhận hàng (sau 20 phút)");
        datePicker.show();
    }

    private void confirmOrder(long pickupTime) {
        // Lấy thông tin user hiện tại
        User currentUser = userDao.getUserByEmail(
            getSharedPreferences("user", MODE_PRIVATE).getString("current_user_email", null)
        );
        if (currentUser == null) {
            Toast.makeText(this, "Không tìm thấy thông tin người dùng!", Toast.LENGTH_SHORT).show();
            Log.e("CartActivity", "Không tìm thấy user khi đặt hàng!");
            return;
        }
        // Lấy hình thức nhận hàng và địa chỉ
        String address = null;
        String status = "processing";
        if (radioDelivery.isChecked()) {
            address = etDeliveryAddress.getText().toString().trim();
            if (address.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập địa chỉ nhận hàng!", Toast.LENGTH_SHORT).show();
                Log.e("CartActivity", "Chưa nhập địa chỉ khi chọn giao hàng!");
                return;
            }
            status = "processing"; // hoặc "waiting_delivery"
        } else {
            address = "Nhận tại shop";
            status = "waiting_pickup";
        }
        String orderId = "ORDER" + System.currentTimeMillis();
        String qrContent = "ORDER|" + orderId + "|" + currentUser.getUid() + "|" + pickupTime;

        // Tính lại tổng tiền và giảm giá
        int totalAmount = 0;
        for (CartItem c : cartItems) {
            totalAmount += c.price * c.quantity;
        }
        int discountAmount = 0;
        if (appliedVoucher != null && appliedVoucher.isActive() && appliedVoucher.getExpiry() > System.currentTimeMillis() && totalAmount >= appliedVoucher.getMinOrder()) {
            if ("percent".equals(appliedVoucher.getDiscountType())) {
                discountAmount = totalAmount * appliedVoucher.getDiscountValue() / 100;
            } else {
                discountAmount = appliedVoucher.getDiscountValue();
            }
            if (discountAmount > totalAmount) discountAmount = totalAmount;
        }
        int pay = totalAmount - discountAmount;

        Order order = new Order(
            orderId,
            currentUser.getUid(),
            currentUser.getUsername(),
            currentUser.getPhone(),
            currentUser.getEmail(),
            null,
            new ArrayList<>(cartItems),
            status,
            pickupTime,
            address,
            qrContent
        );
        order.setDiscountedTotal(pay);
        if (appliedVoucher != null) {
            order.setVoucherCode(appliedVoucher.getCode());
            // Tăng usedCount nếu có giới hạn
            if (appliedVoucher.getUserLimit() > 0) {
                appliedVoucher.setUsedCount(appliedVoucher.getUsedCount() + 1);
                voucherDao.updateVoucher(appliedVoucher);
            }
        }
        try {
            orderDao.insert(order);
            Log.d("CartActivity", "Đã insert order: " + order.getId() + " - customerId: " + order.getCustomerId() + " - status: " + order.getStatus() + " - address: " + order.getAddress());
            Log.d("CartActivity", "Đã tạo đơn hàng: " + orderId + " cho user: " + currentUser.getEmail());
        } catch (Exception e) {
            Log.e("CartActivity", "Lỗi khi insert order: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(this, "Lỗi khi tạo đơn hàng: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }
        // Xóa giỏ hàng
        cartDao.clear();
        cartItems.clear();
        adapter.notifyDataSetChanged();
        refreshTotal();
        showQrDialog(qrContent, pickupTime);
    }

    private void showQrDialog(String qrContent, long pickupTime) {
        View qrView = getLayoutInflater().inflate(R.layout.dialog_qr, null);
        ImageView qrImg = qrView.findViewById(R.id.qrImage);
        qrImg.setImageBitmap(generateQr(qrContent));
        String timeStr = android.text.format.DateFormat.format("HH:mm, dd/MM/yyyy", pickupTime).toString();
        new AlertDialog.Builder(this)
                .setTitle("Mã QR nhận hàng\nThời gian: " + timeStr)
                .setView(qrView)
                .setPositiveButton("OK", null)
                .show();
    }
}
