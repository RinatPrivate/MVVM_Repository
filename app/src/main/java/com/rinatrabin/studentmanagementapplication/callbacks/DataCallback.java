package com.rinatrabin.studentmanagementapplication.callbacks;

//מנגנון שאנחנו מגדירים כדי להעביר את התוצאה לשכבה שביקשה את הנתונים
public interface DataCallback<T> {
    //Generics - נוכל להשתמש ב DataCallback עם כל סוג של אובייקט
    //DataCallback<Student>
    //DataCallback<List<Student>>
    //DataCallback<Void>
    //...

    void onSuccess(T result);

    void onError(Exception e);
}

