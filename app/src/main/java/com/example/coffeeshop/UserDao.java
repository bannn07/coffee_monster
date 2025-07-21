package com.example.coffeeshop;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.coffeeshop.User;

@Dao
public interface UserDao {

    // Thêm người dùng mới hoặc cập nhật nếu đã tồn tại (theo uid)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUser(User user);

    // Lấy người dùng theo uid
    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    User getUserById(String uid);

    // Lấy tất cả người dùng
    @Query("SELECT * FROM users")
    java.util.List<User> getAllUsers();

    // Xoá tất cả người dùng (ví dụ: khi đăng xuất)
    @Query("DELETE FROM users")
    void deleteAllUsers();

    // Lấy người dùng đang đăng nhập đầu tiên (nếu lưu local) - DEPRECATED
    @Query("SELECT * FROM users LIMIT 1")
    User getCurrentUser();

    // Lấy người dùng đang đăng nhập thực sự theo email
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User getCurrentUserByEmail(String email);

    // Cập nhật điểm cho user
    @Query("UPDATE users SET points = :points WHERE uid = :uid")
    void updatePoints(String uid, int points);

    // Lấy tất cả shipper
    @Query("SELECT * FROM users WHERE role = 'shipper'")
    java.util.List<User> getAllShippers();

    // Lấy người dùng theo email
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User getUserByEmail(String email);
}
