package com.example.coffeeshop;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ProductDetailsActivity extends AppCompatActivity {

    private ImageView img;
    private TextView  name, price, desc;
    private Button    addToCartBtn;
    private Product   product;
    private ProductDao productDao;
    private CartDao cartDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_details);

        img  = findViewById(R.id.detailImage);
        name = findViewById(R.id.detailName);
        price = findViewById(R.id.detailPrice);
        desc  = findViewById(R.id.detailDesc);
        addToCartBtn = findViewById(R.id.addToCartBtn);

        // Nút quay lại
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
        setupBottomNav(bottomNav);

        productDao = AppDatabase.getInstance(this).productDao();
        cartDao = AppDatabase.getInstance(this).cartDao();

        int productId = getIntent().getIntExtra("productId", -1);
        if (productId == -1) {
            Toast.makeText(this, "Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show();
            finish(); return;
        }

        product = productDao.getById(productId);
        if (product != null) {
            Glide.with(this)
                    .load(product.imageUrl)
                    .placeholder(R.drawable.ic_launcher_background)
                    .skipMemoryCache(true)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(img);
            name.setText(product.name);
            price.setText(String.format("%,d đ", product.price));
            desc.setText(product.description);
        }

        addToCartBtn.setOnClickListener(v -> {
            if (product == null) return;
            CartItem exist = cartDao.findByProductId(product.id);
            int newQuantity = 1;
            if (exist != null) {
                newQuantity = exist.quantity + 1;
            }
            CartItem item = new CartItem(product.id, product.name, newQuantity, product.price);
            cartDao.insert(item);
            showAddedToCartDialog(product.name, newQuantity);
        });
    }

    private void showAddedToCartDialog(String productName, int quantity) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_added_to_cart, null);
        TextView dialogMessage = dialogView.findViewById(R.id.dialogMessage);
        TextView dialogTitle   = dialogView.findViewById(R.id.dialogTitle);
        dialogMessage.setText("Sản phẩm \"" + productName + "\" hiện có " + quantity + " sản phẩm trong giỏ hàng.");
        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("OK", null)
                .show();
    }

    private void setupBottomNav(BottomNavigationView bottomNav) {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, ProductListActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(this, CartActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_map) {
                startActivity(new Intent(this, MapActivity.class));
                finish();
                return true;
//            } else if (id == R.id.nav_chat) {
//                startActivity(new Intent(this, ChatActivity.class));
//                finish();
//                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }
}
