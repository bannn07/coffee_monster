package com.example.coffeeshop;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import java.util.List;

@Dao
public interface VoucherDao {
    @Query("SELECT * FROM vouchers")
    List<Voucher> getAllVouchers();

    @Insert
    void insertVoucher(Voucher voucher);

    @Update
    void updateVoucher(Voucher voucher);

    @Delete
    void deleteVoucher(Voucher voucher);

    @Query("SELECT * FROM vouchers WHERE id = :id LIMIT 1")
    Voucher getVoucherById(int id);

    @Query("SELECT * FROM vouchers WHERE code = :code LIMIT 1")
    Voucher getVoucherByCode(String code);

    @Query("SELECT * FROM vouchers WHERE code = :code LIMIT 1")
    Voucher getByCode(String code);
} 