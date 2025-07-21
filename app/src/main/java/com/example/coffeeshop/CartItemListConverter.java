package com.example.coffeeshop;

import androidx.room.TypeConverter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.List;

public class CartItemListConverter {
    @TypeConverter
    public String fromList(List<CartItem> list) {
        return new Gson().toJson(list);
    }
    @TypeConverter
    public List<CartItem> toList(String data) {
        return new Gson().fromJson(data, new TypeToken<List<CartItem>>(){}.getType());
    }
} 