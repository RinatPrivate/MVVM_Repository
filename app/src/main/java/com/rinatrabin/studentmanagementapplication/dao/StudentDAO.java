package com.rinatrabin.studentmanagementapplication.dao;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.rinatrabin.studentmanagementapplication.callbacks.DataCallback;
import com.rinatrabin.studentmanagementapplication.models.Student;

public class StudentDAO {

    // Reference to the "students" collection in Firestore
    private final CollectionReference students;

    public StudentDAO(String uid) {

        students = FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .collection("students");
    }

    public void getStudent(
            String studentId,
            DataCallback<Student> callback) {

        students.document(studentId)
                .get()
                .addOnCompleteListener(
                        new OnCompleteListener<DocumentSnapshot>() {

                            @Override
                            public void onComplete(
                                    @NonNull Task<DocumentSnapshot> task) {

                                if (!task.isSuccessful()) {

                                    callback.onError(getError(task));
                                    return;
                                }

                                try {

                                    Student student = task.getResult()
                                            .toObject(Student.class);

                                    if (student != null) {

                                        callback.onSuccess(student);

                                    } else {

                                        callback.onError(
                                                new Exception("Student not found"));
                                    }

                                } catch (RuntimeException e) {

                                    callback.onError(e);
                                }
                            }
                        });
    }

    public void updateGrade(
            String studentId,
            int grade,
            DataCallback<Void> callback) {

        students.document(studentId)
                .update("grade", grade)
                .addOnCompleteListener(
                        new OnCompleteListener<Void>() {

                            @Override
                            public void onComplete(@NonNull Task<Void> task) {

                                if (task.isSuccessful()) {

                                    callback.onSuccess(null);

                                } else {

                                    callback.onError(getError(task));
                                }
                            }
                        });
    }

    private Exception getError(Task<?> task) {

        Exception error = task.getException();

        return error != null ? error :
                new Exception("Operation cancelled");
    }
}

