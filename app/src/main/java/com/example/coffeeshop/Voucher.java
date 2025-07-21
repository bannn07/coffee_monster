package com.example.coffeeshop;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "vouchers")
public class Voucher {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String code;
    private String description;
    private String discountType; // "percent" hoặc "amount"
    private int discountValue;
    private int minOrder;
    private long expiry; // timestamp (millis)
    private boolean isActive;
    private int requiredPoints;
    private int minOrders = 0;
    private int userLimit = 0; // 0 = không giới hạn
    private int usedCount = 0;

    public Voucher() {}

    public Voucher(String code, String description, String discountType, int discountValue, int minOrder, long expiry, boolean isActive, int requiredPoints) {
        this.code = code;
        this.description = description;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.minOrder = minOrder;
        this.expiry = expiry;
        this.isActive = isActive;
        this.requiredPoints = requiredPoints;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDiscountType() { return discountType; }
    public void setDiscountType(String discountType) { this.discountType = discountType; }
    public int getDiscountValue() { return discountValue; }
    public void setDiscountValue(int discountValue) { this.discountValue = discountValue; }
    public int getMinOrder() { return minOrder; }
    public void setMinOrder(int minOrder) { this.minOrder = minOrder; }
    public long getExpiry() { return expiry; }
    public void setExpiry(long expiry) { this.expiry = expiry; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    public int getRequiredPoints() { return requiredPoints; }
    public void setRequiredPoints(int requiredPoints) { this.requiredPoints = requiredPoints; }
    public int getMinOrders() { return minOrders; }
    public void setMinOrders(int minOrders) { this.minOrders = minOrders; }
    public int getUserLimit() { return userLimit; }
    public void setUserLimit(int userLimit) { this.userLimit = userLimit; }
    public int getUsedCount() { return usedCount; }
    public void setUsedCount(int usedCount) { this.usedCount = usedCount; }
} 