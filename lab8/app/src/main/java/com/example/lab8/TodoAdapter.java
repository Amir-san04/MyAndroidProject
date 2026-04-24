package com.example.lab8;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.ViewHolder> {
    List<TodoItem> list;
    OnDeleteClickListener listener;

    public interface OnDeleteClickListener { void onDelete(int id); }

    public TodoAdapter(List<TodoItem> list, OnDeleteClickListener listener) {
        this.list = list; this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_todo, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TodoItem item = list.get(position);
        holder.title.setText(item.title);
        holder.date.setText(item.deadline);
        holder.btn.setOnClickListener(v -> listener.onDelete(item.id));
    }

    @Override public int getItemCount() { return list.size(); }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, date; Button btn;
        public ViewHolder(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.tvTitle);
            date = v.findViewById(R.id.tvDeadline);
            btn = v.findViewById(R.id.btnDelete);
        }
    }
}