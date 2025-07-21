package com.example.coffeeshop;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

public class AdminAddEditProductActivity extends AppCompatActivity {

    private EditText edtName, edtDescription, edtPrice, edtImageUrl;
    private Button btnSave;

    private ProductDao productDao;
    private int productId = -1; // -1: thêm mới, còn lại là sửa

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_edit_product);

        edtName = findViewById(R.id.edtProductName);
        edtDescription = findViewById(R.id.edtProductDescription);
        edtPrice = findViewById(R.id.edtProductPrice);
        edtImageUrl = findViewById(R.id.edtProductImageUrl);
        btnSave = findViewById(R.id.btnSaveProduct);

        productDao = AppDatabase.getInstance(this).productDao();

        // Nút quay lại
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
        });

        // Nhận dữ liệu để edit nếu có
        Intent intent = getIntent();
        productId = intent.getIntExtra("productId", -1);
        if (productId != -1) {
            Product p = productDao.getById(productId);
            if (p != null) {
                edtName.setText(p.name);
                edtDescription.setText(p.description);
                edtPrice.setText(String.valueOf(p.price));
                edtImageUrl.setText(p.imageUrl);
            }
        }

        btnSave.setOnClickListener(v -> {
            String name = edtName.getText().toString().trim();
            String desc = edtDescription.getText().toString().trim();
            String priceStr = edtPrice.getText().toString().trim();
            String imageUrl = edtImageUrl.getText().toString().trim();

            if (name.isEmpty() || desc.isEmpty() || priceStr.isEmpty() || imageUrl.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            int price;
            try {
                price = Integer.parseInt(priceStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Giá phải là số", Toast.LENGTH_SHORT).show();
                return;
            }

            Product product = new Product(name, desc, price, imageUrl);
            if (productId != -1) {
                product.id = productId;
            }
            productDao.insert(product);
            Toast.makeText(this, productId == -1 ? "Đã thêm sản phẩm" : "Đã cập nhật sản phẩm", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
