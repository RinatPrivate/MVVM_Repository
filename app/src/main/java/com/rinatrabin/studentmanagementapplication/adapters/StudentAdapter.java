package com.rinatrabin.studentmanagementapplication.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.rinatrabin.studentmanagementapplication.models.Student;

import java.util.List;
import java.util.ArrayList;

public class StudentAdapter extends
        RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    public interface OnStudentClickListener {

        void onStudentClick(Student student);
    }

    private List<Student> students = new ArrayList<>();

    private final OnStudentClickListener listener;

    public StudentAdapter(OnStudentClickListener listener) {

        this.listener = listener;
    }

    public void setStudents(List<Student> students) {

        this.students = new ArrayList<>(students);

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2,
                        parent, false);

        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull StudentViewHolder holder, int position) {

        Student student = students.get(position);

        holder.tvName.setText(
                student.getFirstName() + " " +
                        student.getLastName());

        holder.tvGrade.setText(
                "Grade: " + student.getGrade());

        holder.itemView.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        listener.onStudentClick(student);
                    }
                });
    }

    @Override
    public int getItemCount() {

        return students.size();
    }

    public static class StudentViewHolder
            extends RecyclerView.ViewHolder {

        private final TextView tvName;
        private final TextView tvGrade;

        public StudentViewHolder(@NonNull View itemView) {

            super(itemView);

            tvName = itemView.findViewById(android.R.id.text1);
            tvGrade = itemView.findViewById(android.R.id.text2);
        }
    }
}