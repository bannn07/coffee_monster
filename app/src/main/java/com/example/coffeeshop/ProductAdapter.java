package com.example.coffeeshop;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final List<Product> productList;
    private final OnItemClickListener listener;
    private final OnAddToCartListener addToCartListener;

    public interface OnItemClickListener {
        void onClick(Product p); // click vào item
    }
    public interface OnAddToCartListener {
        void onAddToCart(Product p); // click nút thêm vào giỏ
    }

    public ProductAdapter(List<Product> list, OnItemClickListener listener, OnAddToCartListener addToCartListener) {
        this.productList = list;
        this.listener = listener;
        this.addToCartListener = addToCartListener;
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name, price;
        Button btnAddToCart;
        ProductViewHolder(View v) {
            super(v);
            image = v.findViewById(R.id.imgThumb);
            name  = v.findViewById(R.id.productName);
            price = v.findViewById(R.id.productPrice);
            btnAddToCart = v.findViewById(R.id.btnAddToCart);
        }
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder h, int pos) {
        Product p = productList.get(pos);
        h.name.setText(p.name);
        h.price.setText(String.format("%,d đ", p.price));

        Glide.with(h.itemView.getContext())
                .load(p.imageUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_foreground)
                .into(h.image);

        h.itemView.setOnClickListener(v -> listener.onClick(p));
        h.btnAddToCart.setOnClickListener(v -> addToCartListener.onAddToCart(p));
    }

    @Override public int getItemCount() {
        return productList.size();
    }
}
