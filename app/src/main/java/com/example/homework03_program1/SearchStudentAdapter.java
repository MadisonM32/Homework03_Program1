package com.example.homework03_program1;

/*
 * Name: Madison McKinney
 * Date: November 27, 2026
 * Description: Shows full student details in each search result row.
 */

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

public class SearchStudentAdapter extends BaseAdapter {
    private final Context context;
    private final ArrayList<Student> students;

    public SearchStudentAdapter(Context context, ArrayList<Student> students) {
        this.context = context;
        this.students = students;
    }

    @Override
    public int getCount() {
        return students.size();
    }

    @Override
    public Student getItem(int position) {
        return students.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View rowView = convertView;

        if (rowView == null) {
            rowView = LayoutInflater.from(context).inflate(
                    R.layout.search_student_row, parent, false);
        }

        TextView detailsTextView = rowView.findViewById(
                R.id.searchStudentDetailsTextView);
        Student currentStudent = students.get(position);

        String studentDetails = "Name: " + currentStudent.firstName + " "
                + currentStudent.lastName
                + "\nUsername: " + currentStudent.username
                + "\nEmail: " + currentStudent.email
                + "\nAge: " + currentStudent.age
                + "\nGPA: " + String.format(Locale.US, "%.2f", currentStudent.gpa)
                + "\nMajor: " + currentStudent.major;

        detailsTextView.setText(studentDetails);
        return rowView;
    }
}
