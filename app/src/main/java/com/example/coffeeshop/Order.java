package com.example.coffeeshop;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;
import androidx.annotation.NonNull;

import java.util.List;
@Entity(tableName = "orders")
@TypeConverters({CartItemListConverter.class})
public class Order {
    @PrimaryKey
    @NonNull
    private String id;
    private String customerId;
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private String shipperId;
    private List<CartItem> productList;
    private String status; // processing, delivering, done
    private long pickupTime; // timestamp
    private String address; // địa chỉ nhận hàng (nếu ship)
    private String qrCode;
    private boolean isDeleted = false;
    private int discountedTotal = 0;
    private String voucherCode;

    public Order() {}

    public Order(String id, String customerId, String customerName, String customerPhone, String customerEmail, String shipperId, List<CartItem> productList, String status, long pickupTime, String address, String qrCode) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.customerEmail = customerEmail;
        this.shipperId = shipperId;
        this.productList = productList;
        this.status = status;
        this.pickupTime = pickupTime;
        this.address = address;
        this.qrCode = qrCode;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public String getShipperId() { return shipperId; }
    public void setShipperId(String shipperId) { this.shipperId = shipperId; }
    public List<CartItem> getProductList() { return productList; }
    public void setProductList(List<CartItem> productList) { this.productList = productList; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getPickupTime() { return pickupTime; }
    public void setPickupTime(long pickupTime) { this.pickupTime = pickupTime; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getQrCode() { return qrCode; }
    public void setQrCode(String qrCode) { this.qrCode = qrCode; }
    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }
    public int getDiscountedTotal() { return discountedTotal; }
    public void setDiscountedTotal(int discountedTotal) { this.discountedTotal = discountedTotal; }
    public String getVoucherCode() { return voucherCode; }
    public void setVoucherCode(String voucherCode) { this.voucherCode = voucherCode; }
} 