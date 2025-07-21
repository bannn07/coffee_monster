package com.example.coffeeshop;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Spinner;
import android.widget.AdapterView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import android.widget.EditText;
import android.util.Log;
import android.content.Intent;

public class AdminDashboardActivity extends AppCompatActivity {
    private RecyclerView rvOrders;
    private AdminOrderAdapter adapter;
    private List<Order> orderList = new ArrayList<>();
    private AppDatabase db;
    private static final String CHANNEL_ID = "admin_order_channel";
    private TextView tvOrderCount;
    private Spinner spinnerStatusFilter;
    private List<Order> allOrders = new ArrayList<>(); // lưu toàn bộ đơn hàng để filter

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Thông báo đăng nhập thành công
        Toast.makeText(this, "Đăng nhập thành công! Chào mừng Admin!", Toast.LENGTH_SHORT).show();

        rvOrders = findViewById(R.id.rvOrders);
        tvOrderCount = findViewById(R.id.tvOrderCount);
        spinnerStatusFilter = findViewById(R.id.spinnerStatusFilter);
        Log.d("AdminDashboard", "RecyclerView null? " + (rvOrders == null));
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminOrderAdapter(orderList, new AdminOrderAdapter.OnOrderActionListener() {
            @Override
            public void onAssignShipper(Order order) {
                showAssignShipperDialog(order);
            }
            @Override
            public void onViewDetail(Order order) {
                showOrderDetailDialog(order);
            }
            @Override
            public void onDeleteOrder(Order order) {
                if ("done".equals(order.getStatus()) || "canceled".equals(order.getStatus())) {
                    new AlertDialog.Builder(AdminDashboardActivity.this)
                        .setTitle("Xóa đơn hàng")
                        .setMessage("Bạn có chắc muốn xóa đơn này không?")
                        .setPositiveButton("Xóa", (d, w) -> {
                            db.orderDao().softDelete(order.getId());
                            Toast.makeText(AdminDashboardActivity.this, "Đã xóa đơn hàng!", Toast.LENGTH_SHORT).show();
                            loadOrders();
                        })
                        .setNegativeButton("Huỷ", null)
                        .show();
                } else {
                    Toast.makeText(AdminDashboardActivity.this, "Chỉ xóa được đơn đã hoàn thành hoặc đã huỷ!", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onUpdateStatus(Order order) {
                if ("done".equals(order.getStatus()) || "canceled".equals(order.getStatus())) {
                    Toast.makeText(AdminDashboardActivity.this, "Đơn hàng đã hoàn thành hoặc đã huỷ, không thể thay đổi trạng thái!", Toast.LENGTH_SHORT).show();
                    return;
                }
                String[] options = {"Chuyển sang done", "Huỷ đơn hàng"};
                new AlertDialog.Builder(AdminDashboardActivity.this)
                        .setTitle("Status")
                        .setItems(options, (dialog, which) -> {
                            if (which == 0) {
                                order.setStatus("done");
                            } else if (which == 1) {
                                order.setStatus("canceled");
                            }
                            db.orderDao().update(order);
                            Toast.makeText(AdminDashboardActivity.this, "Đã cập nhật trạng thái!", Toast.LENGTH_SHORT).show();
                            String msg = "Đơn hàng #" + order.getId() + " của bạn đã chuyển sang trạng thái: " + order.getStatus()
                                + " vào lúc " + android.text.format.DateFormat.format("HH:mm, dd/MM/yyyy", System.currentTimeMillis());
                            addCustomerNotification(order.getCustomerId(), msg);
                            loadOrders();
                        })
                        .setNegativeButton("Huỷ", null)
                        .show();
            }
        });
        rvOrders.setAdapter(adapter);
        Log.d("AdminDashboard", "Adapter đã set cho RecyclerView");
        Log.d("AdminDashboard", "RecyclerView visibility: " + rvOrders.getVisibility());
        Log.d("AdminDashboard", "RecyclerView width: " + rvOrders.getWidth() + ", height: " + rvOrders.getHeight());
        
        // Thêm listener để kiểm tra khi layout được vẽ
        rvOrders.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            Log.d("AdminDashboard", "RecyclerView layout completed - width: " + rvOrders.getWidth() + ", height: " + rvOrders.getHeight());
            Log.d("AdminDashboard", "RecyclerView visibility: " + rvOrders.getVisibility());
            Log.d("AdminDashboard", "RecyclerView isShown: " + rvOrders.isShown());
            Log.d("AdminDashboard", "RecyclerView parent: " + rvOrders.getParent());
        });

        db = AppDatabase.getInstance(this);
        Log.d("AdminDashboard", "Database instance: " + (db != null));
        
        loadOrders();
        createNotificationChannel();

        // Thiết lập filter trạng thái
        String[] statusOptions = {"Tất cả", "waiting_pickup", "processing", "delivering", "done", "canceled"};
        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statusOptions);
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatusFilter.setAdapter(adapterSpinner);
        spinnerStatusFilter.setSelection(0);
        spinnerStatusFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterOrders();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        findViewById(R.id.btnManageProducts).setOnClickListener(v -> {
            // Chuyển sang màn quản lý sản phẩm
            try {
                Log.d("AdminDashboard", "Nhấn nút Quản lý sản phẩm");
                startActivity(new android.content.Intent(this, AdminProductListActivity.class));
                Log.d("AdminDashboard", "Đã chuyển đến AdminProductListActivity");
            } catch (Exception e) {
                Log.e("AdminDashboard", "Lỗi khi chuyển đến AdminProductListActivity: " + e.getMessage());
                e.printStackTrace();
                Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        // Nút tạo shipper
        findViewById(R.id.btnAddShipper).setOnClickListener(v -> showCreateShipperDialog());

        // Nút logout
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            getSharedPreferences("user", MODE_PRIVATE)
                .edit()
                .remove("current_user_email")
                .apply();
            Log.d("AdminDashboard", "Admin đã logout");
            Toast.makeText(this, "Đã đăng xuất!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnManageVouchers).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminVoucherActivity.class));
        });
    }

    private void loadOrders() {
        Log.d("AdminDashboard", "=== BẮT ĐẦU LOAD ORDERS ===");
        allOrders = db.orderDao().getAllActive();
        Log.d("AdminDashboard", "Tổng số order: " + allOrders.size());
        for (Order o : allOrders) {
            Log.d("AdminDashboard", "Order: " + o.getId() + " - customerId: " + o.getCustomerId() + " - status: " + o.getStatus());
        }
        // Gọi filterOrders chỉ khi spinner đã có dữ liệu
        if (spinnerStatusFilter != null && spinnerStatusFilter.getAdapter() != null && spinnerStatusFilter.getAdapter().getCount() > 0) {
            filterOrders();
        }
        Log.d("AdminDashboard", "=== KẾT THÚC LOAD ORDERS ===");
    }

    private void filterOrders() {
        String selected = "Tất cả";
        if (spinnerStatusFilter != null && spinnerStatusFilter.getSelectedItem() != null) {
            selected = spinnerStatusFilter.getSelectedItem().toString();
        }
        orderList.clear();
        if (selected.equals("Tất cả")) {
            orderList.addAll(allOrders);
        } else {
            for (Order o : allOrders) {
                if (selected.equals(o.getStatus())) {
                    orderList.add(o);
                }
            }
        }
        // Cập nhật tổng số đơn
        if (tvOrderCount != null) tvOrderCount.setText("Tổng số đơn: " + orderList.size());
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    private void showOrderNotification(Order order, boolean isNew) {
        String title = isNew ? "Đơn hàng mới" : "Cập nhật trạng thái đơn hàng";
        String content = isNew ?
                ("Khách vừa đặt đơn #" + order.getId()) :
                ("Đơn #" + order.getId() + " đã chuyển sang trạng thái: " + order.getStatus());
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_cart)
                .setContentTitle(title)
                .setContentText(content)
                .setPriority(NotificationCompat.PRIORITY_HIGH);
        NotificationManagerCompat manager = NotificationManagerCompat.from(this);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        manager.notify(order.getId().hashCode(), builder.build());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Admin Order";
            String description = "Thông báo đơn hàng cho admin";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void showAssignShipperDialog(Order order) {
        // Lấy danh sách shipper rảnh
        List<User> shippers = db.userDao().getAllShippers();
        List<String> shipperNames = new ArrayList<>();
        for (User u : shippers) {
            shipperNames.add(u.getUsername() + " (" + u.getPhone() + ")");
        }
        if (shippers.isEmpty()) {
            Toast.makeText(this, "Không có shipper rảnh!", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Chọn shipper giao đơn này")
                .setItems(shipperNames.toArray(new String[0]), (dialog, which) -> {
                    User selected = shippers.get(which);
                    assignShipperToOrder(order, selected);
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void assignShipperToOrder(Order order, User shipper) {
        Log.d("AdminDashboard", "=== PHÂN SHIPPER CHO ĐƠN HÀNG ===");
        Log.d("AdminDashboard", "Order ID: " + order.getId());
        Log.d("AdminDashboard", "Shipper ID: " + shipper.getUid());
        Log.d("AdminDashboard", "Shipper Email: " + shipper.getEmail());
        Log.d("AdminDashboard", "Trạng thái cũ: " + order.getStatus());
        
        order.setShipperId(shipper.getUid());
        order.setStatus("delivering");
        
        Log.d("AdminDashboard", "Trạng thái mới: " + order.getStatus());
        Log.d("AdminDashboard", "ShipperId mới: " + order.getShipperId());
        
        db.orderDao().update(order);
        Log.d("AdminDashboard", "Đã update order trong database");
        
        // Kiểm tra lại xem có update thành công không
        Order checkOrder = db.orderDao().getById(order.getId());
        if (checkOrder != null) {
            Log.d("AdminDashboard", "Kiểm tra lại - Order ID: " + checkOrder.getId() + 
                  ", ShipperID: " + checkOrder.getShipperId() + 
                  ", Status: " + checkOrder.getStatus());
        } else {
            Log.e("AdminDashboard", "Không tìm thấy order sau khi update!");
        }
        
        Toast.makeText(this, "Đã phân shipper!", Toast.LENGTH_SHORT).show();
        String msg2 = "Đơn hàng #" + order.getId() + " của bạn đang được giao bởi shipper: "
            + shipper.getUsername() + " - SĐT: " + shipper.getPhone() + ". Hãy chú ý điện thoại!";
        addCustomerNotification(order.getCustomerId(), msg2);
        loadOrders();
        
        Log.d("AdminDashboard", "=== KẾT THÚC PHÂN SHIPPER ===");
    }

    private void showOrderDetailDialog(Order order) {
        View view = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_1, null);
        TextView tv = view.findViewById(android.R.id.text1);
        StringBuilder sb = new StringBuilder();
        sb.append("Mã đơn: #").append(order.getId()).append("\n");
        sb.append("Khách: ").append(order.getCustomerName()).append(" | ").append(order.getCustomerPhone()).append("\n");
        sb.append("Email: ").append(order.getCustomerEmail()).append("\n");
        sb.append("Sản phẩm: ");
        if (order.getProductList() != null) {
            for (CartItem item : order.getProductList()) {
                sb.append(item.name).append(" x").append(item.quantity).append(", ");
            }
        }
        sb.append("\nNhận lúc: ")
                .append(android.text.format.DateFormat.format("HH:mm, dd/MM/yyyy", order.getPickupTime()));
        sb.append("\nTrạng thái: ").append(order.getStatus());
        tv.setText(sb.toString());
        new AlertDialog.Builder(this)
                .setTitle("Chi tiết đơn hàng")
                .setView(view)
                .setPositiveButton("OK", null)
                .show();
    }

    // Thêm hàm tạo shipper
    private void showCreateShipperDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_shipper, null);
        EditText etEmail = view.findViewById(R.id.etShipperEmail);
        EditText etPassword = view.findViewById(R.id.etShipperPassword);
        EditText etName = view.findViewById(R.id.etShipperName);
        EditText etPhone = view.findViewById(R.id.etShipperPhone);
        EditText etAddress = view.findViewById(R.id.etShipperAddress);
        new AlertDialog.Builder(this)
                .setTitle("Tạo tài khoản shipper mới")
                .setView(view)
                .setPositiveButton("Tạo", (d, w) -> {
                    String email = etEmail.getText().toString().trim();
                    String password = etPassword.getText().toString().trim();
                    String name = etName.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    String address = etAddress.getText().toString().trim();
                    
                    Log.d("AdminDashboard", "=== TẠO TÀI KHOẢN SHIPPER ===");
                    Log.d("AdminDashboard", "Email: " + email);
                    Log.d("AdminDashboard", "Password: " + password);
                    Log.d("AdminDashboard", "Name: " + name);
                    Log.d("AdminDashboard", "Phone: " + phone);
                    Log.d("AdminDashboard", "Address: " + address);
                    
                    if (email.isEmpty() || password.isEmpty() || name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show();
                        Log.d("AdminDashboard", "Thiếu thông tin!");
                        return;
                    }
                    
                    // Kiểm tra email đã tồn tại chưa
                    User existingUser = db.userDao().getUserByEmail(email);
                    Log.d("AdminDashboard", "Kiểm tra email tồn tại: " + (existingUser != null));
                    
                    if (existingUser != null) {
                        Toast.makeText(this, "Email đã tồn tại!", Toast.LENGTH_SHORT).show();
                        Log.d("AdminDashboard", "Email đã tồn tại!");
                        return;
                    }
                    
                    // Tạo user mới
                    User newShipper = new User(email, email, name, address, phone, "shipper", password);
                    try {
                        db.userDao().insertUser(newShipper);
                        Log.d("AdminDashboard", "Đã tạo shipper thành công!");
                        
                        // Kiểm tra lại xem có tạo được không
                        User checkUser = db.userDao().getUserByEmail(email);
                        Log.d("AdminDashboard", "Kiểm tra lại: " + (checkUser != null) + (checkUser != null ? " - Role: " + checkUser.role : ""));
                        
                        Toast.makeText(this, "Đã tạo tài khoản shipper!", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Log.e("AdminDashboard", "Lỗi khi tạo shipper: " + e.getMessage());
                        e.printStackTrace();
                        Toast.makeText(this, "Lỗi khi tạo tài khoản: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void addCustomerNotification(String customerId, String message) {
        String key = "notifications_" + customerId;
        android.content.SharedPreferences prefs = getSharedPreferences("notifications", MODE_PRIVATE);
        String old = prefs.getString(key, "");
        String updated = old + message + "||";
        prefs.edit().putString(key, updated).apply();
    }
}
