package com.rinatrabin.studentmanagementapplication.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.rinatrabin.studentmanagementapplication.callbacks.DataCallback;
import com.rinatrabin.studentmanagementapplication.callbacks.DataSubscription;
import com.rinatrabin.studentmanagementapplication.dao.StudentDAO;
import com.rinatrabin.studentmanagementapplication.models.Student;

import java.util.List;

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

    public void getStudents(
            DataCallback<List<Student>> callback) {

        dao.getStudents(callback);
    }

    public void addStudent(
            Student student,
            DataCallback<Void> callback) {

        dao.addStudent(student, callback);
    }

    public void deleteStudent(
            String studentId,
            DataCallback<Void> callback) {

        dao.deleteStudent(studentId, callback);
    }

    public DataSubscription listenToStudent(
            String studentId,
            DataCallback<Student> callback) {

        return dao.listenToStudent(studentId, callback);
    }

    public DataSubscription listenToStudents(
            DataCallback<List<Student>> callback) {

        return dao.listenToStudents(callback);
    }

}

