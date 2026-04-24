package com.example.lab8;

import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.io.File;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder> {
    private List<StudentItem> students;
    private OnStudentClickListener listener;

    public interface OnStudentClickListener {
        void onDeleteClick(int id);
        void onItemClick(StudentItem student);
    }

    public StudentAdapter(List<StudentItem> students, OnStudentClickListener listener) {
        this.students = students;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StudentItem student = students.get(position);
        holder.tvName.setText(student.name);
        holder.tvDetails.setText("Группа: " + student.group + " | Возраст: " + student.age);

        if (student.photoPath != null && new File(student.photoPath).exists()) {
            holder.ivPhoto.setImageBitmap(BitmapFactory.decodeFile(student.photoPath));
        } else {
            holder.ivPhoto.setImageResource(R.mipmap.ic_launcher);
        }

        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(student.id));
        holder.itemView.setOnClickListener(v -> listener.onItemClick(student));
    }

    @Override
    public int getItemCount() { return students.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPhoto;
        TextView tvName, tvDetails;
        Button btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.ivStudentPhoto);
            tvName = itemView.findViewById(R.id.tvStudentName);
            tvDetails = itemView.findViewById(R.id.tvStudentDetails);
            btnDelete = itemView.findViewById(R.id.btnDeleteStudent);
        }
    }
}
