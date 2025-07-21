package com.example.coffeeshop;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    // Tọa độ quán cà phê – bạn có thể thay đổi theo địa chỉ thực tế
    private final LatLng shopLocation = new LatLng(21.013714, 105.525006);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Load bản đồ
        FragmentManager fm = getSupportFragmentManager();
        SupportMapFragment mapFragment = (SupportMapFragment) fm.findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // Thanh điều hướng
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_map);
        setupBottomNav(bottomNav);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        // Đặt marker tại vị trí quán
        googleMap.addMarker(new MarkerOptions()
                .position(shopLocation)
                .title("Quán CoffeeShop của tôi"));

        // Zoom đến vị trí
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(shopLocation, 17f));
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
                return true; // Đang ở map
//            } else if (id == R.id.nav_chat) {
//                startActivity(new Intent(this, ChatActivity.class));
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
