package com.example.coffeeshop;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface OrderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Order... orders);

    @Query("SELECT * FROM orders")
    List<Order> getAll();

    @Query("SELECT * FROM orders WHERE isDeleted = 0")
    List<Order> getAllActive();

    @Query("SELECT * FROM orders WHERE shipperId = :shipperId")
    List<Order> getByShipper(String shipperId);

    @Query("SELECT * FROM orders WHERE shipperId = :shipperId AND isDeleted = 0")
    List<Order> getByShipperActive(String shipperId);

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    Order getById(String id);

    @Query("SELECT * FROM orders WHERE customerId = :customerId ORDER BY pickupTime DESC")
    java.util.List<Order> getAllByCustomer(String customerId);

    @Update
    void update(Order order);

    @Delete
    void delete(Order order);

    @Query("UPDATE orders SET isDeleted = 1 WHERE id = :orderId")
    void softDelete(String orderId);
} 