package com.example.lab7;

import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private List<Student> students;
    private OnStudentClickListener listener;

    public interface OnStudentClickListener {
        void onStudentClick(int position);
    }

    public StudentAdapter(List<Student> students, OnStudentClickListener listener) {
        this.students = students;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = students.get(position);
        holder.tvName.setText(student.getName());
        holder.tvDetails.setText(String.format("%s, %d лет", student.getGroup(), student.getAge()));

        if (student.getPhotoPath() != null && !student.getPhotoPath().isEmpty()) {
            File imgFile = new File(student.getPhotoPath());
            if (imgFile.exists()) {
                holder.ivPhoto.setImageBitmap(BitmapFactory.decodeFile(imgFile.getAbsolutePath()));
            } else {
                holder.ivPhoto.setImageResource(android.R.drawable.ic_menu_report_image);
            }
        } else {
            holder.ivPhoto.setImageResource(android.R.drawable.ic_menu_report_image);
        }
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    public void updateData(List<Student> newStudents) {
        this.students = newStudents;
        notifyDataSetChanged();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDetails;
        ImageView ivPhoto;

        public StudentViewHolder(@NonNull View itemView, OnStudentClickListener listener) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvStudentName);
            tvDetails = itemView.findViewById(R.id.tvStudentDetails);
            ivPhoto = itemView.findViewById(R.id.ivStudentPhoto);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    int pos = getAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        listener.onStudentClick(pos);
                    }
                }
            });
        }
    }
}
