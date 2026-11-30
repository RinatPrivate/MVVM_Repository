package com.rinatrabin.studentmanagementapplication.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.rinatrabin.studentmanagementapplication.models.Student;
import com.rinatrabin.studentmanagementapplication.repositories.StudentRepository;

public class StudentViewModel extends ViewModel {

    //private Student student =
    //        new Student("Daniel", "Cohen", 85);

    private final StudentRepository repository =
            StudentRepository.getInstance();

    public LiveData<Student> getStudent() {
        return repository.getStudent();
    }

    public boolean updateGrade(int grade) {

        if (grade < 0 || grade > 100) {
            return false;
        }

        //student.setGrade(grade);
        Student currentStudent = repository.getStudent().getValue();

        if (currentStudent == null) {
            return false;
        }

        Student updatedStudent = new Student(
                currentStudent.getFirstName(),
                currentStudent.getLastName(),
                grade
        );

        //OLD: student.setValue(updatedStudent);
        repository.updateStudent(updatedStudent);

        return true;
    }
}


