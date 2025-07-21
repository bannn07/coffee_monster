package com.example.coffeeshop;

import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.*;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatVH> {

    private final List<ChatMessage> list;
    private final List<String> keys;
    private final OnMessageLongClick listener;

    public interface OnMessageLongClick {
        void onLongClick(ChatMessage m, String key);
    }

    public ChatAdapter(List<ChatMessage> list, List<String> keys,
                       OnMessageLongClick listener) {
        this.list = list;
        this.keys = keys;
        this.listener = listener;
    }

    @NonNull @Override
    public ChatVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat, parent, false);
        return new ChatVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatVH holder, int pos) {
        ChatMessage m = list.get(pos);
        holder.name.setText(m.getSender());
        holder.content.setText(m.getContent());
        holder.time.setText(
                new SimpleDateFormat("HH:mm dd/MM", Locale.getDefault())
                        .format(new Date(m.getTimestamp()))
        );
        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(m, keys.get(pos));
            return true;
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ChatVH extends RecyclerView.ViewHolder {
        TextView name, content, time;
        ChatVH(View v) {
            super(v);
            name    = v.findViewById(R.id.messageName);
            content = v.findViewById(R.id.messageContent);
            time    = v.findViewById(R.id.messageTime);
        }
    }
}
