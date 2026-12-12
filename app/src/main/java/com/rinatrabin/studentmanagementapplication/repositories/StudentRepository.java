package com.rinatrabin.studentmanagementapplication.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.rinatrabin.studentmanagementapplication.callbacks.DataCallback;
import com.rinatrabin.studentmanagementapplication.dao.StudentDAO;
import com.rinatrabin.studentmanagementapplication.models.Student;

public class StudentRepository {

    private final StudentDAO dao;

    public StudentRepository(String uid) {

        dao = new StudentDAO(uid);
    }

    // Retrieve a student by ID
    public void getStudent(
            String studentId,
            DataCallback<Student> callback) {
                dao.getStudent(studentId, callback);
            }

    // Update a student's grade
    public void updateGrade(
            String studentId,
            int grade,
            DataCallback<Void> callback) {
                dao.updateGrade(studentId, grade, callback);
            }
}

