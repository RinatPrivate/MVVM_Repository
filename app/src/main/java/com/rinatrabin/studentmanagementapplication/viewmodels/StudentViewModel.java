package com.rinatrabin.studentmanagementapplication.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.rinatrabin.studentmanagementapplication.callbacks.DataCallback;
import com.rinatrabin.studentmanagementapplication.models.Student;
import com.rinatrabin.studentmanagementapplication.repositories.StudentRepository;

public class StudentViewModel extends ViewModel {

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

    public void loadStudent() {

        if (repository == null ||
                Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }

        errorMessage.setValue("");
        isUpdating.setValue(true);

        repository.getStudent(STUDENT_ID,
                new DataCallback<Student>() {

                    @Override
                    public void onSuccess(Student result) {

                        student.setValue(result);
                        isUpdating.setValue(false);
                    }

                    @Override
                    public void onError(Exception e) {

                        errorMessage.setValue(e.getMessage());
                        isUpdating.setValue(false);
                    }
                });
    }


    public void updateGrade(int grade) {

        if (Boolean.TRUE.equals(isUpdating.getValue())) {
            return;
        }

        if (grade < 0 || grade > 100) {
//            return false;
            errorMessage.setValue("Grade must be 0-100");
            return;
        }

        //student.setGrade(grade);
        Student currentStudent = student.getValue();

//        if (currentStudent == null) {
//            return false;
//        }

        if (repository == null || currentStudent == null) {

            errorMessage.setValue("Student not loaded");
            return;
        }

        errorMessage.setValue("");
        isUpdating.setValue(true);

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

                        Student updatedStudent = new Student(
                                currentStudent.getFirstName(),
                                currentStudent.getLastName(),
                                grade
                        );

                        student.setValue(updatedStudent);
                        isUpdating.setValue(false);
                    }

                    @Override
                    public void onError(Exception e) {

                        errorMessage.setValue(e.getMessage());
                        isUpdating.setValue(false);
                    }
                });

    }
}


