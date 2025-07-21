package com.example.coffeeshop;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cart_items")
public class CartItem {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int    productId;   // để biết mặt hàng nào
    public String name;
    public int    quantity;
    public int    price;       // giá 1 đơn vị (VNĐ)

    public CartItem() {}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }

    public CartItem(int productId, String name, int quantity, int price) {
        this.productId = productId;
        this.name      = name;
        this.quantity  = quantity;
        this.price     = price;
    }
}
