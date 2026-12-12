package com.rinatrabin.studentmanagementapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.rinatrabin.studentmanagementapplication.models.Student;
import com.rinatrabin.studentmanagementapplication.adapters.StudentAdapter;
import com.rinatrabin.studentmanagementapplication.viewmodels.StudentsViewModel;

import java.util.List;

public class StudentsActivity extends AppCompatActivity {

    private RecyclerView rvStudents;
    private StudentAdapter adapter;

    private EditText etFirstName;
    private EditText etLastName;
    private EditText etGrade;

    private TextView tvSelected;
    private TextView tvError;

    private Button btnAdd;
    private Button btnUpdate;
    private Button btnDelete;
    private Button btnReload;

    private ProgressBar progressBar;

    private StudentsViewModel viewModel;

    private String selectedStudentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_students);

        initViews();

        if (savedInstanceState != null) {

            selectedStudentId =
                    savedInstanceState.getString("selectedId");
        }

        viewModel = new ViewModelProvider(this)
                .get(StudentsViewModel.class);

        initRecyclerView();

        observeStudents();
        observeUpdating();
        observeErrors();

        setListeners();
        updateButtons();
    }

    private void initViews() {

        rvStudents = findViewById(R.id.rvStudents);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etGrade = findViewById(R.id.etGrade);

        tvSelected = findViewById(R.id.tvSelected);
        tvError = findViewById(R.id.tvError);

        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnReload = findViewById(R.id.btnReload);

        progressBar = findViewById(R.id.progressBar);
    }

    private void initRecyclerView() {

        adapter = new StudentAdapter(
                new StudentAdapter.OnStudentClickListener() {

                    @Override
                    public void onStudentClick(Student student) {

                        selectedStudentId = student.getId();

                        etFirstName.setText(student.getFirstName());
                        etLastName.setText(student.getLastName());
                        etGrade.setText(String.valueOf(student.getGrade()));

                        tvSelected.setText(
                                "Selected: " + student.getFirstName()
                                        + " " + student.getLastName());

                        updateButtons();
                    }
                });

        rvStudents.setLayoutManager(
                new LinearLayoutManager(this));

        rvStudents.setAdapter(adapter);
    }

    private void observeStudents() {

        viewModel.getStudents().observe(this,
                new Observer<List<Student>>() {

                    @Override
                    public void onChanged(List<Student> students) {

                        adapter.setStudents(students);

                        Student selected = null;

                        for (Student student : students) {

                            if (student.getId().equals(selectedStudentId)) {

                                selected = student;
                                break;
                            }
                        }

                        if (selected == null) {

                            selectedStudentId = null;
                            tvSelected.setText("Select a student");

                        } else {

                            tvSelected.setText(
                                    "Selected: " + selected.getFirstName()
                                            + " " + selected.getLastName());
                        }

                        updateButtons();
                    }
                });
    }

    private void observeUpdating() {

        viewModel.getIsUpdating().observe(this,
                new Observer<Boolean>() {

                    @Override
                    public void onChanged(Boolean updating) {

                        if (Boolean.TRUE.equals(updating)) {

                            progressBar.setVisibility(View.VISIBLE);

                        } else {

                            progressBar.setVisibility(View.GONE);
                        }

                        updateButtons();
                    }
                });
    }

    private void observeErrors() {

        viewModel.getErrorMessage().observe(this,
                new Observer<String>() {

                    @Override
                    public void onChanged(String message) {

                        tvError.setText(message);
                    }
                });
    }

    private void updateButtons() {

        boolean busy = Boolean.TRUE.equals(
                viewModel.getIsUpdating().getValue());

        boolean selected = selectedStudentId != null;

        btnAdd.setEnabled(!busy);
        btnReload.setEnabled(!busy);

        btnUpdate.setEnabled(!busy && selected);
        btnDelete.setEnabled(!busy && selected);
    }

    private void setListeners() {

        btnAdd.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        addStudent();
                    }
                });

        btnUpdate.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        updateStudent();
                    }
                });

        btnDelete.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        viewModel.deleteStudent(selectedStudentId);
                    }
                });

        btnReload.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        viewModel.loadStudents();
                    }
                });
    }

    private void addStudent() {

        try {

            int grade = Integer.parseInt(
                    etGrade.getText().toString().trim());

            Student student = new Student(
                    etFirstName.getText().toString().trim(),
                    etLastName.getText().toString().trim(),
                    grade
            );

            viewModel.addStudent(student);

        } catch (NumberFormatException e) {

            etGrade.setError("Enter a valid grade");
        }
    }

    private void updateStudent() {

        try {

            int grade = Integer.parseInt(
                    etGrade.getText().toString().trim());

            viewModel.updateGrade(selectedStudentId, grade);

        } catch (NumberFormatException e) {

            etGrade.setError("Enter a valid grade");
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putString("selectedId", selectedStudentId);

        super.onSaveInstanceState(outState);
    }
}
