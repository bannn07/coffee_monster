package com.example.coffeeshop;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CartDao {

    @Query("SELECT * FROM cart_items")
    List<CartItem> getAll();

    /** Trả về 0 nếu trống */
    @Query("SELECT * FROM cart_items WHERE productId = :pid LIMIT 1")
    CartItem findByProductId(int pid);

    /** Thêm mới */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(CartItem... items);

    /** Cập nhật (ví dụ đổi quantity) */
    @Update
    void update(CartItem item);

    @Delete
    void delete(CartItem item);

    /** ✅ Thêm mới: Xoá toàn bộ giỏ hàng */
    @Query("DELETE FROM cart_items")
    void clear();
}
