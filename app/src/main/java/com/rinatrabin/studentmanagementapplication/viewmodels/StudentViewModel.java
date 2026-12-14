package com.rinatrabin.studentmanagementapplication.viewmodels;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.rinatrabin.studentmanagementapplication.callbacks.DataCallback;
import com.rinatrabin.studentmanagementapplication.callbacks.DataSubscription;
import com.rinatrabin.studentmanagementapplication.models.Student;
import com.rinatrabin.studentmanagementapplication.repositories.StudentRepository;

public class StudentViewModel extends ViewModel {

    private DataSubscription subscription;
    private boolean waitingForSnapshot = false;
    private boolean writing = false;
    private boolean cleared = false;

    private static final String STUDENT_ID = "student1";

    private final MutableLiveData<Student> student =
            new MutableLiveData<>();

    private final MutableLiveData<String> errorMessage =
            new MutableLiveData<>("");

    private final MutableLiveData<Boolean> isUpdating =
            new MutableLiveData<>(false);

    //private Student student =
    //        new Student("Daniel", "Cohen", 85);

    private final StudentRepository repository;
//            StudentRepository.getInstance();


    public StudentViewModel() {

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

        loadStudent();
    }

    public LiveData<Student> getStudent() {
        return student;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsUpdating() {
        return isUpdating;
    }

    private void stopListening() {

        if (subscription != null) {

            subscription.remove();

            subscription = null;

            Log.d("StudentViewModel", "Listener removed");

        }
    }

    public void loadStudent() {

        if (repository == null || cleared ||
                Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }

        stopListening();

        errorMessage.setValue("");

        waitingForSnapshot = true;

        //OLD: isUpdating.setValue(true);
        updateLoadingState();

        //OLD:
        //repository.getStudent(STUDENT_ID,
        subscription = repository.listenToStudent(STUDENT_ID,
                new DataCallback<Student>() {

                    @Override
                    public void onSuccess(Student result) {

                        if (cleared) {
                            return;
                        }

                        student.setValue(result);

                        waitingForSnapshot = false;

                        //OLD: isUpdating.setValue(false);
                        updateLoadingState();
                    }

                    @Override
                    public void onError(Exception e) {

                        if (cleared) {
                            return;
                        }

                        stopListening();

                        student.setValue(null);

                        errorMessage.setValue(e.getMessage());

                        waitingForSnapshot = false;

                        //OLD: isUpdating.setValue(false);
                        updateLoadingState();
                    }
                });
    }


    public void updateGrade(int grade) {

        if (cleared || Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }

        if (grade < 0 || grade > 100) {
//            return false;
            errorMessage.setValue("Grade must be 0-100");
            return;
        }

        //student.setGrade(grade);
        // Student currentStudent = student.getValue();

//        if (currentStudent == null) {
//            return false;
//        }

        if (repository == null || student.getValue() == null) {

            errorMessage.setValue("Student not loaded");
            return;
        }

        errorMessage.setValue("");

        writing = true;

        //OLD: isUpdating.setValue(true);
        updateLoadingState();

//        Student updatedStudent = new Student(
//                currentStudent.getFirstName(),
//                currentStudent.getLastName(),
//                grade
//        );
//
//        //OLD: student.setValue(updatedStudent);
//        repository.updateStudent(updatedStudent);
//
//        return true;

        repository.updateGrade(STUDENT_ID, grade,
                new DataCallback<Void>() {

                    @Override
                    public void onSuccess(Void result) {

                        /* Not needed: Listener will update the student automatically
                        Student updatedStudent = new Student(
                                currentStudent.getFirstName(),
                                currentStudent.getLastName(),
                                grade
                        );

                        student.setValue(updatedStudent);
                        isUpdating.setValue(false);
                    } */

                        if (cleared) {
                            return;
                        }

                        writing = false;

                        //OLD: isUpdating.setValue(false);
                        updateLoadingState();
                    }

                    @Override
                    public void onError(Exception e) {

                        if (cleared) {
                            return;
                        }

                        errorMessage.setValue(e.getMessage());

                        writing = false;

                        //OLD: isUpdating.setValue(false);
                        updateLoadingState();
                    }
                });

    }

    private void updateLoadingState() {

        isUpdating.setValue(
                waitingForSnapshot || writing);
    }

    @Override
    protected void onCleared() {

        cleared = true;

        stopListening();

        super.onCleared();
    }

}


