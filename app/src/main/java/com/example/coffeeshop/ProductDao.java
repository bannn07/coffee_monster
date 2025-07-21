package com.example.coffeeshop;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Product... products);

    @Query("SELECT * FROM products")
    List<Product> getAll();
    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    Product getById(int id);
    @Query("SELECT * FROM products WHERE name = :code LIMIT 1")
    Product getByCode(String code);

    @Delete
    void delete(Product product);

}
