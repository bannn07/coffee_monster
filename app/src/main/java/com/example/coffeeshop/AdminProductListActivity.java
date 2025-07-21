package com.example.coffeeshop;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AdminProductListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private AdminProductAdapter adapter;
    private List<Product> productList = new ArrayList<>();
    private ProductDao productDao;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_product_list);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminProductAdapter(this, productList, new AdminProductAdapter.OnProductActionListener() {
            @Override
            public void onEdit(Product product) {
                Intent intent = new Intent(AdminProductListActivity.this, AdminAddEditProductActivity.class);
                intent.putExtra("productId", product.id);
                startActivity(intent);
            }
            @Override
            public void onDelete() {
                loadProducts();
            }
        });
        recyclerView.setAdapter(adapter);

        productDao = AppDatabase.getInstance(this).productDao();
        loadProducts();

        // Nút quay lại
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
        });

        ImageButton btnAdd = findViewById(R.id.btnAddProduct);
        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, AdminAddEditProductActivity.class);
            intent.putExtra("productId", -1); // -1: thêm mới
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void loadProducts() {
        productList.clear();
        productList.addAll(productDao.getAll());
        adapter.notifyDataSetChanged();
    }
}
