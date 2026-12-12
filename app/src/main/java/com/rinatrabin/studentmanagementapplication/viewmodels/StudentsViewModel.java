package com.rinatrabin.studentmanagementapplication.viewmodels;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.rinatrabin.studentmanagementapplication.callbacks.DataSubscription;
import com.rinatrabin.studentmanagementapplication.models.Student;
import com.rinatrabin.studentmanagementapplication.callbacks.DataCallback;
import com.rinatrabin.studentmanagementapplication.repositories.StudentRepository;

import java.util.List;
import java.util.ArrayList;

public class StudentsViewModel extends ViewModel {

    private DataSubscription subscription;

    private boolean waitingForSnapshot = false;
    private boolean writing = false;
    private boolean cleared = false;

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

    private void updateLoadingState() {

        isUpdating.setValue(
                waitingForSnapshot || writing);
    }

    private boolean beginOperation() {

        if (repository == null || cleared) {
            return false;
        }

        if (Boolean.TRUE.equals(isUpdating.getValue())) {
            return false;
        }

        if (subscription == null) {

            errorMessage.setValue(
                    "Reload students before updating");

            return false;
        }

        errorMessage.setValue("");

        // Old:
        // isUpdating.setValue(true);

        // New: Set writing to true and update loading state
        writing = true;
        updateLoadingState();

        return true;
    }

    public void loadStudents() {

        if (repository == null || cleared ||
                Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }

        stopListening();

        errorMessage.setValue("");

        waitingForSnapshot = true;

        updateLoadingState();

        subscription = repository.listenToStudents(
                new DataCallback<List<Student>>() {

                    @Override
                    public void onSuccess(List<Student> result) {

                        if (cleared) {
                            return;
                        }

                        students.setValue(result);

                        waitingForSnapshot = false;

                        updateLoadingState();
                    }

                    @Override
                    public void onError(Exception e) {

                        if (cleared) {
                            return;
                        }

                        stopListening();

                        errorMessage.setValue(e.getMessage());

                        waitingForSnapshot = false;

                        updateLoadingState();
                    }
                });
    }

    private void stopListening() {

        if (subscription != null) {

            subscription.remove();

            subscription = null;
        }
    }

    public void loadStudentsOld() {

        if (!beginOperation()) {
            return;
        }

        refreshStudents_toBeDeleted(false);
    }

    private void refreshStudents_toBeDeleted(boolean afterWrite) {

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

                // old:
                // refreshStudents_toBeDeleted(true);

                // new: Set writing to false and update loading state
                if (cleared) {
                    return;
                }
                writing = false;
                updateLoadingState();
            }

            @Override
            public void onError(Exception e) {

                if (cleared) {
                    return;
                }

                errorMessage.setValue(e.getMessage());

                // old:
                // isUpdating.setValue(false);

                // new: Set writing to false and update loading state
                writing = false;
                updateLoadingState();
            }
        };
    }

    // Override the onCleared method to clean up resources when the ViewModel is destroyed
    @Override
    protected void onCleared() {

        cleared = true;

        stopListening();

        super.onCleared();
    }

}

