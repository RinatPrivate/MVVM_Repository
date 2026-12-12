package com.rinatrabin.studentmanagementapplication.viewmodels;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.rinatrabin.studentmanagementapplication.models.Student;
import com.rinatrabin.studentmanagementapplication.callbacks.DataCallback;
import com.rinatrabin.studentmanagementapplication.repositories.StudentRepository;

import java.util.List;
import java.util.ArrayList;

public class StudentsViewModel extends ViewModel {

    private final MutableLiveData<List<Student>> students =
            new MutableLiveData<>(new ArrayList<>());

    private final MutableLiveData<Boolean> isUpdating =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> errorMessage =
            new MutableLiveData<>("");

    private final StudentRepository repository;

    public StudentsViewModel() {

        /*
        FirebaseUser user = FirebaseAuth.getInstance()
                .getCurrentUser();

        if (user == null) {

            repository = null;
            errorMessage.setValue("Sign in first");
            return;
        }

        repository = new StudentRepository(user.getUid());
        */

        repository = new StudentRepository("userUID");

        loadStudents();
    }

    public LiveData<List<Student>> getStudents() {
        return students;
    }

    public LiveData<Boolean> getIsUpdating() {
        return isUpdating;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    private boolean beginOperation() {

        if (repository == null) {
            return false;
        }

        if (Boolean.TRUE.equals(isUpdating.getValue())) {
            return false;
        }

        errorMessage.setValue("");
        isUpdating.setValue(true);

        return true;
    }

    public void loadStudents() {

        if (!beginOperation()) {
            return;
        }

        refreshStudents(false);
    }

    private void refreshStudents(boolean afterWrite) {

        repository.getStudents(
                new DataCallback<List<Student>>() {

                    @Override
                    public void onSuccess(List<Student> result) {

                        students.setValue(result);
                        isUpdating.setValue(false);
                    }

                    @Override
                    public void onError(Exception e) {

                        if (afterWrite) {

                            errorMessage.setValue(
                                    "Saved, but refresh failed: "
                                            + e.getMessage());

                        } else {

                            errorMessage.setValue(e.getMessage());
                        }

                        isUpdating.setValue(false);
                    }
                });
    }

    public void addStudent(Student student) {

        if (student == null ||
                student.getFirstName() == null ||
                student.getLastName() == null ||
                student.getFirstName().trim().isEmpty() ||
                student.getLastName().trim().isEmpty() ||
                student.getGrade() < 0 ||
                student.getGrade() > 100) {

            errorMessage.setValue("Invalid student details");
            return;
        }

        if (!beginOperation()) {
            return;
        }

        repository.addStudent(student, getWriteCallback());
    }

    public void updateGrade(String studentId, int grade) {

        if (studentId == null || grade < 0 || grade > 100) {

            errorMessage.setValue("Invalid student or grade");
            return;
        }

        if (!beginOperation()) {
            return;
        }

        repository.updateGrade(
                studentId, grade, getWriteCallback());
    }

    public void deleteStudent(String studentId) {

        if (studentId == null) {

            errorMessage.setValue("Select a student");
            return;
        }

        if (!beginOperation()) {
            return;
        }

        repository.deleteStudent(
                studentId, getWriteCallback());
    }

    private DataCallback<Void> getWriteCallback() {

        return new DataCallback<Void>() {

            @Override
            public void onSuccess(Void result) {

                refreshStudents(true);
            }

            @Override
            public void onError(Exception e) {

                errorMessage.setValue(e.getMessage());
                isUpdating.setValue(false);
            }
        };
    }
}

