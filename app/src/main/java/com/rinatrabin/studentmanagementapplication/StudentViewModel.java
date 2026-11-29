package com.rinatrabin.studentmanagementapplication;

import androidx.lifecycle.ViewModel;

import androidx.lifecycle.ViewModel;

public class StudentViewModel extends ViewModel {

    private Student student =
            new Student("Daniel", "Cohen", 85);

    public Student getStudent() {
        return student;
    }

    public boolean updateGrade(int grade) {

        if (grade < 0 || grade > 100) {
            return false;
        }

        student.setGrade(grade);

        return true;
    }
}

