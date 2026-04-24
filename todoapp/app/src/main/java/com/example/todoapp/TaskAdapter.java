package com.example.todoapp;

import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todoapp.db.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.VH> {

    public interface OnTaskCheck     { void onCheck(Task task, boolean checked); }
    public interface OnTaskClick     { void onClick(Task task); }
    public interface OnTaskLongClick { void onLongClick(Task task); }

    private final List<Task>      tasks;
    private final OnTaskCheck     checkListener;
    private final OnTaskClick     clickListener;
    private final OnTaskLongClick longClickListener;

    public TaskAdapter(List<Task> tasks, OnTaskCheck check,
                       OnTaskClick click, OnTaskLongClick longClick) {
        this.tasks             = tasks;
        this.checkListener     = check;
        this.clickListener     = click;
        this.longClickListener = longClick;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Task task = tasks.get(position);

        // Форматирование текста
        SpannableString span = new SpannableString(task.title);
        int style = Typeface.NORMAL;
        if (task.bold && task.italic) style = Typeface.BOLD_ITALIC;
        else if (task.bold)           style = Typeface.BOLD;
        else if (task.italic)         style = Typeface.ITALIC;
        span.setSpan(new StyleSpan(style), 0, task.title.length(),
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (task.underline) {
            span.setSpan(new UnderlineSpan(), 0, task.title.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        holder.tvTitle.setText(span);

        if (task.textColor != 0) holder.tvTitle.setTextColor(task.textColor);
        if (task.fontSize  != 0) holder.tvTitle.setTextSize(task.fontSize);
        if (task.align     != 0) holder.tvTitle.setGravity(task.align);
        else                     holder.tvTitle.setGravity(Gravity.START);

        // Зачёркивание
        holder.cbDone.setOnCheckedChangeListener(null);
        holder.cbDone.setChecked(task.done);
        if (task.done) {
            holder.tvTitle.setPaintFlags(
                    holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvTitle.setPaintFlags(
                    holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        // Дата и время
        boolean hasDate = task.date != null && !task.date.isEmpty();
        boolean hasTime = task.time != null && !task.time.isEmpty();
        if (hasDate || hasTime) {
            String dt = "";
            if (hasDate) dt += "📅 " + task.date;
            if (hasDate && hasTime) dt += "   ";
            if (hasTime) dt += "🕐 " + task.time;
            holder.tvDateTime.setText(dt);
            holder.tvDateTime.setVisibility(View.VISIBLE);
        } else {
            holder.tvDateTime.setVisibility(View.GONE);
        }

        // Чекбокс
        holder.cbDone.setOnCheckedChangeListener((btn, isChecked) ->
                checkListener.onCheck(task, isChecked));

        // Короткое нажатие — редактировать
        holder.tvTitle.setOnClickListener(v -> clickListener.onClick(task));

        // Долгое нажатие — сохраняем задачу + показываем контекстное меню
        holder.itemView.setOnLongClickListener(v -> {
            longClickListener.onLongClick(task);
            v.showContextMenu();
            return true;
        });
    }

    @Override
    public int getItemCount() { return tasks.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvDateTime;
        CheckBox cbDone;

        VH(View v) {
            super(v);
            tvTitle    = v.findViewById(R.id.tvTaskTitle);
            tvDateTime = v.findViewById(R.id.tvTaskDateTime);
            cbDone     = v.findViewById(R.id.cbDone);
        }
    }
}