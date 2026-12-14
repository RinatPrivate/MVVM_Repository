package com.rinatrabin.studentmanagementapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.rinatrabin.studentmanagementapplication.models.Student;
import com.rinatrabin.studentmanagementapplication.viewmodels.StudentViewModel;

public class MainActivity extends AppCompatActivity {

    private TextView tvStudentName;
    private TextView tvGrade;
    private EditText etGrade;
    private Button btnUpdateGrade;
    private TextView tvError;
    private ProgressBar progressBar;
    private Button btnReload;

    //OLD: private Student student;
    private StudentViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();

        //OLD: student = new Student("Daniel", "Cohen", 85);
        viewModel = new ViewModelProvider(this)
                .get(StudentViewModel.class);


        observeStudent();
        observeErrors();
        observeUpdating();

//        displayStudent();

        setListeners();

        updateButtonState();
    }

    private void initViews() {
        tvStudentName = findViewById(R.id.tvStudentName);
        tvGrade = findViewById(R.id.tvGrade);
        etGrade = findViewById(R.id.etGrade);
        btnUpdateGrade = findViewById(R.id.btnUpdateGrade);
        tvError = findViewById(R.id.tvError);
        progressBar = findViewById(R.id.progressBar);
        btnReload = findViewById(R.id.btnReload);
    }

    private void setListeners() {
        btnUpdateGrade.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        updateGrade();
                    }
                });

        btnReload.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        viewModel.loadStudent();
                    }
                });
    }

    private void observeStudent() {

        viewModel.getStudent().observe(this,
                new Observer<Student>() {

                    @Override
                    public void onChanged(Student student) {

                        if (student != null) {
                            displayStudent(student);
                        } else {
                            tvStudentName.setText("");
                            tvGrade.setText("");
                        }
                        updateButtonState();
                    }
                });
    }

    private void observeErrors() {

        viewModel.getErrorMessage().observe(this,
                new Observer<String>() {

                    @Override
                    public void onChanged(String message) {

                        if (message == null || message.isEmpty()) {

                            tvError.setVisibility(View.GONE);

                        } else {

                            tvError.setText(message);
                            tvError.setVisibility(View.VISIBLE);
                        }
                    }
                });
    }

    // Observe the isUpdating LiveData to show/hide the progress bar and enable/disable buttons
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

                        updateButtonState();
                    }
                });
    }

    private void displayStudent(Student student) {

        //NEW:
        //Student student = viewModel.getStudent().getValue();

        tvStudentName.setText(
                student.getFirstName() + " " +
                        student.getLastName());

        tvGrade.setText(
                String.valueOf(student.getGrade()));
    }

    private void updateButtonState() {

        boolean updating = Boolean.TRUE.equals(
                viewModel.getIsUpdating().getValue());

        boolean studentLoaded =
                viewModel.getStudent().getValue() != null;

        btnUpdateGrade.setEnabled(
                !updating && studentLoaded);

        btnReload.setEnabled(!updating);
    }

    private void updateGrade() {
        String input = etGrade.getText().toString().trim();

        try {
            int grade = Integer.parseInt(input);

            /* OLD:
            if (grade < 0 || grade > 100) {
                etGrade.setError("Grade must be 0-100");
                return;
            }


            student.setGrade(grade);

            displayStudent();

            etGrade.setText("");
             */

//            if (viewModel.updateGrade(grade)) {
//
////                displayStudent();
//                etGrade.setText("");
//
//            } else {
//                etGrade.setError("Grade must be 0-100");
//            }
            viewModel.updateGrade(grade);


        } catch (NumberFormatException e) {
            etGrade.setError("Enter a valid grade");
        }
    }
}
