package com.example.coffeeshop;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {
    @PrimaryKey
    @NonNull
    public String uid;

    public String email;
    public String username;
    public String address;
    public String phone;
    public String avatarBase64;
    public String role; // "admin", "shipper", "customer"
    public int points;
    public String password;

    // Constructor mặc định (Firebase yêu cầu)
    public User() {}

    // Constructor đầy đủ
    public User(String uid, String email, String username,
                String address, String phone, String role, String password) {
        this.uid = uid;
        this.email = email;
        this.username = username;
        this.address = address;
        this.phone = phone;
        this.avatarBase64 = ""; // mặc định rỗng
        this.role = role;
        this.points = 0;
        this.password = password;
    }

    // Getter và Setter
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAvatarBase64() { return avatarBase64; }
    public void setAvatarBase64(String avatarBase64) { this.avatarBase64 = avatarBase64; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

