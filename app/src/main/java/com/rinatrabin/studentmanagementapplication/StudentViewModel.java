package com.rinatrabin.studentmanagementapplication;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import androidx.lifecycle.ViewModel;

public class StudentViewModel extends ViewModel {

    //private Student student =
    //        new Student("Daniel", "Cohen", 85);
    private MutableLiveData<Student> student =
            new MutableLiveData<>(new Student("Daniel", "Cohen", 85));

    public LiveData<Student> getStudent() {
        return student;
    }

    public boolean updateGrade(int grade) {

        if (grade < 0 || grade > 100) {
            return false;
        }

        //student.setGrade(grade);
        Student currentStudent = student.getValue();

        if (currentStudent == null) {
            return false;
        }

        Student updatedStudent = new Student(
                currentStudent.getFirstName(),
                currentStudent.getLastName(),
                grade
        );

        student.setValue(updatedStudent);

        return true;
    }
}


