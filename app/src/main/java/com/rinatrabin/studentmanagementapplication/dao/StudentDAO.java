package com.rinatrabin.studentmanagementapplication.dao;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

import com.google.firebase.firestore.QuerySnapshot;

import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;

import com.rinatrabin.studentmanagementapplication.callbacks.DataSubscription;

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

    public void getStudents(
            DataCallback<List<Student>> callback) {

        students.get()
                .addOnCompleteListener(
                        new OnCompleteListener<QuerySnapshot>() {

                            @Override
                            public void onComplete(
                                    @NonNull Task<QuerySnapshot> task) {

                                if (!task.isSuccessful()) {

                                    callback.onError(getError(task));
                                    return;
                                }

                                try {

                                    List<Student> studentList =
                                            new ArrayList<>();

                                    for (DocumentSnapshot document :
                                            task.getResult()) {

                                        Student student =
                                                document.toObject(Student.class);

                                        if (student != null) {

                                            student.setId(document.getId());

                                            studentList.add(student);
                                        }
                                    }

                                    callback.onSuccess(studentList);

                                } catch (RuntimeException e) {

                                    callback.onError(e);
                                }
                            }
                        });
    }

    public void addStudent(
            Student student,
            DataCallback<Void> callback) {

        Map<String, Object> data = new HashMap<>();

        data.put("firstName", student.getFirstName());
        data.put("lastName", student.getLastName());
        data.put("grade", student.getGrade());

        students.document()
                .set(data)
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

    public void deleteStudent(
            String studentId,
            DataCallback<Void> callback) {

        students.document(studentId)
                .delete()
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

    public DataSubscription listenToStudent(
            String studentId,
            DataCallback<Student> callback) {

        // .addSnapshotListener אנחנו נרשמים להאזנה למסמך של תלמיד מסוים
        ListenerRegistration registration =
                students.document(studentId)
                        .addSnapshotListener(
                                new EventListener<DocumentSnapshot>() {

                                    @Override
                                    // Firebase מפעיל את המתודה בעת קבלת תמונת המצב הראשונית ובעקבות עדכונים רלוונטיים
                                    public void onEvent(
                                            DocumentSnapshot snapshot,
                                            FirebaseFirestoreException error) {

                                        if (error != null) {

                                            callback.onError(error);
                                            return;
                                        }

                                        if (snapshot == null) {
                                            return;
                                        }

                                        Student student;

                                        try {

                                            // המרת המסמך לאובייקט
                                            student = snapshot.toObject(Student.class);

                                        } catch (RuntimeException e) {

                                            callback.onError(e);
                                            return;
                                        }

                                        if (student != null) {

                                            // העברת הנתונים לשכבה הבאה
                                            callback.onSuccess(student);

                                        } else {

                                            callback.onError(
                                                    new Exception("Student not found"));
                                        }
                                    }
                                });

        // מתן אפשרות להפסקת ההאזנה
        // אנחנו מחזירים אובייקט שמממש את הממשק DataSubscription, מבלי לחשוף את האובייקט ListenerRegistration לשכבות האחרות.
        return new DataSubscription() {

            @Override
            public void remove() {

                registration.remove();
            }
        };
    }

    public DataSubscription listenToStudents(
            DataCallback<List<Student>> callback) {

        // 1. Listen to real-time updates in the "students" collection
        ListenerRegistration registration =
                students.addSnapshotListener(
                        new EventListener<QuerySnapshot>() {

                            // 2. Handle real-time updates to the "students" collection
                            @Override
                            public void onEvent(
                                    QuerySnapshot snapshots,
                                    FirebaseFirestoreException error) {

                                if (error != null) {

                                    callback.onError(error);
                                    return;
                                }

                                if (snapshots == null) {
                                    return;
                                }

                                // 3. Convert the QuerySnapshot to a list of Student objects
                                List<Student> studentList = new ArrayList<>();

                                try {

                                    for (DocumentSnapshot document : snapshots) {

                                        Student student =
                                                document.toObject(Student.class);

                                        if (student != null) {

                                            student.setId(document.getId());

                                            studentList.add(student);
                                        }
                                    }

                                } catch (RuntimeException e) {

                                    callback.onError(e);
                                    return;
                                }

                                // 4. Notify the callback with the updated list of students
                                callback.onSuccess(studentList);
                            }
                        });

        return new DataSubscription() {

            @Override
            public void remove() {

                // 5. Remove the listener when no longer needed
                registration.remove();
            }
        };
    }
}