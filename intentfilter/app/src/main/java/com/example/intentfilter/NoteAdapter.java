// Файл: app/src/main/java/com/example/intentfilter/NoteAdapter.java
package com.example.intentfilter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.VH> {

    private final List<Note> items;

    public NoteAdapter(List<Note> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Note note = items.get(position);
        holder.tvText.setText(note.text);
        holder.tvDateTime.setText(note.date + "  " + note.time);
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvText, tvDateTime;
        VH(View v) {
            super(v);
            tvText = v.findViewById(R.id.tvNoteText);
            tvDateTime = v.findViewById(R.id.tvNoteDateTime);
        }
    }
}