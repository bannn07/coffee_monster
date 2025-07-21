package com.example.coffeeshop;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartVH> {

    private final List<CartItem> data;
    private final Runnable onCartChange;
    private final CartDao cartDao;

    public CartAdapter(List<CartItem> data, Runnable onCartChange) {
        this.data = data;
        this.onCartChange = onCartChange;
        this.cartDao = AppDatabase.getInstance(
                data.size() > 0 ? null : null // context sẽ được lấy từ ViewHolder khi cần
        ).cartDao();
        setHasStableIds(true);
    }

    @Override
    public long getItemId(int pos) {
        return data.get(pos).id;
    }

    @NonNull
    @Override
    public CartVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Lấy context từ parent để khởi tạo cartDao nếu cần
        if (cartDao == null && parent.getContext() != null) {
            AppDatabase db = AppDatabase.getInstance(parent.getContext());
        }
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartVH holder, int pos) {
        CartItem item = data.get(pos);

        holder.name.setText(item.name);
        holder.quantity.setText(String.valueOf(item.quantity));
        holder.subtotal.setText(formatMoney(item.price * item.quantity));

        holder.btnPlus.setOnClickListener(v -> {
            item.quantity++;
            cartDao.update(item);
            notifyItemChanged(holder.getAdapterPosition());
            onCartChange.run();
        });

        holder.btnMinus.setOnClickListener(v -> {
            if (item.quantity > 1) {
                item.quantity--;
                cartDao.update(item);
                notifyItemChanged(holder.getAdapterPosition());
                onCartChange.run();
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            int position = holder.getAdapterPosition();
            cartDao.delete(item);
            data.remove(position);
            notifyItemRemoved(position);
            onCartChange.run();
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    private String formatMoney(int amount) {
        return NumberFormat.getNumberInstance(new Locale("vi", "VN")).format(amount) + " đ";
    }

    static class CartVH extends RecyclerView.ViewHolder {
        TextView name, subtotal, quantity;
        TextView btnPlus, btnMinus;
        ImageButton btnDelete;

        CartVH(View v) {
            super(v);
            name      = v.findViewById(R.id.itemName);
            subtotal  = v.findViewById(R.id.itemSubtotal);
            quantity  = v.findViewById(R.id.itemQuantity);
            btnPlus   = v.findViewById(R.id.btnPlus);
            btnMinus  = v.findViewById(R.id.btnMinus);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
