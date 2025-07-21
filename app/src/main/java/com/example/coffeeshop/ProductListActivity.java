package com.example.coffeeshop;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class ProductListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> productList = new ArrayList<>();
    private List<Product> filteredList = new ArrayList<>();
    private ProductDao productDao;
    private SearchView searchView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        searchView = findViewById(R.id.searchView);
        recyclerView = findViewById(R.id.productRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(filteredList,
            product -> {
                Intent intent = new Intent(this, ProductDetailsActivity.class);
                intent.putExtra("productId", product.id);
                startActivity(intent);
            },
            product -> {
                // Xử lý thêm vào giỏ hàng ở đây nếu cần
                Toast.makeText(this, "Đã thêm vào giỏ hàng: " + product.name, Toast.LENGTH_SHORT).show();
            }
        );
        recyclerView.setAdapter(adapter);

        productDao = AppDatabase.getInstance(this).productDao();
        loadProducts();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterProducts(query);
                return true;
            }
            @Override
            public boolean onQueryTextChange(String newText) {
                filterProducts(newText);
                return true;
            }
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) return true;
            if (id == R.id.nav_cart) {
                startActivity(new Intent(this, CartActivity.class));
                return true;
            }
            if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
//            if (id == R.id.nav_chat) {
//                startActivity(new Intent(this, ChatActivity.class));
//                return true;
//            }
            if (id == R.id.nav_map) {
                startActivity(new Intent(this, MapActivity.class));
                return true;
            }
            return false;
        });
    }

    private void loadProducts() {
        productList.clear();
        productList.addAll(productDao.getAll());
        filterProducts(searchView.getQuery().toString());
    }

    private void filterProducts(String query) {
        filteredList.clear();
        if (query == null || query.trim().isEmpty()) {
            filteredList.addAll(productList);
        } else {
            String q = query.toLowerCase();
            for (Product p : productList) {
                if (p.name != null && p.name.toLowerCase().contains(q)) {
                    filteredList.add(p);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }
}
