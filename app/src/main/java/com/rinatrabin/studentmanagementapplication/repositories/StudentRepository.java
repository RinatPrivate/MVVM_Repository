package com.rinatrabin.studentmanagementapplication.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.rinatrabin.studentmanagementapplication.models.Student;

public class StudentRepository {

    private static final StudentRepository instance =
            new StudentRepository();

    // Data source
    private final MutableLiveData<Student> student =
            new MutableLiveData<>();

    private StudentRepository() {
        student.setValue(
                new Student("Daniel", "Cohen", 85)
        );
    }

    public static StudentRepository getInstance() {
        return instance;
    }

    public LiveData<Student> getStudent() {
        return student;
    }

    public void updateStudent(Student updatedStudent) {

        student.setValue(updatedStudent);
    }
}
