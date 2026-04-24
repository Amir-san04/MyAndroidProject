// Файл: app/src/main/java/com/example/intentfilter/ListItemAdapter.java
package com.example.intentfilter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ListItemAdapter extends RecyclerView.Adapter<ListItemAdapter.VH> {

    private final List<ListItem> items;

    public ListItemAdapter(List<ListItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_list, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        ListItem item = items.get(position);
        holder.tvText.setText(item.text);
        holder.tvText.setTextColor(item.color);
        holder.tvText.setTextSize(item.fontSize);
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvText;
        VH(View v) {
            super(v);
            tvText = v.findViewById(R.id.tvListItemText);
        }
    }
}