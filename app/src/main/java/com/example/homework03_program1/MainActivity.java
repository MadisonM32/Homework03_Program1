package com.example.homework03_program1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/*
 * Name: Madison McKinney
 * Date: November 26, 2026
 * Description: Shows the saved student list and opens the other app screens.
 */
public class MainActivity extends AppCompatActivity {
    private DatabaseHelper databaseHelper;
    private ArrayList<Student> studentList;
    private StudentListAdapter studentListAdapter;
    private ListView studentListView;
    private TextView emptyListTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);
        studentListView = findViewById(R.id.studentListView);
        emptyListTextView = findViewById(R.id.emptyListTextView);
        studentListView.setEmptyView(emptyListTextView);

        studentList = databaseHelper.getAllStudents();
        studentListAdapter = new StudentListAdapter(this, studentList);
        studentListView.setAdapter(studentListAdapter);

        Button addStudentButton = findViewById(R.id.addStudentButton);
        Button manageMajorsButton = findViewById(R.id.manageMajorsButton);
        Button searchStudentsButton = findViewById(R.id.searchStudentsButton);

        addStudentButton.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, StudentFormActivity.class);
            startActivity(intent);
        });

        manageMajorsButton.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, ManageMajorsActivity.class);
            startActivity(intent);
        });

        searchStudentsButton.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, SearchStudentsActivity.class);
            startActivity(intent);
        });

        studentListView.setOnItemClickListener((parent, row, position, id) -> {
            Student selectedStudent = studentList.get(position);
            Intent intent = new Intent(MainActivity.this, StudentDetailsActivity.class);
            intent.putExtra("username", selectedStudent.username);
            startActivity(intent);
        });

        studentListView.setOnItemLongClickListener((parent, row, position, id) -> {
            Student selectedStudent = studentList.get(position);
            showDeleteMessage(selectedStudent);
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (databaseHelper != null && studentListAdapter != null) {
            loadStudentList();
        }
    }

    private void loadStudentList() {
        studentList.clear();
        studentList.addAll(databaseHelper.getAllStudents());
        studentListAdapter.notifyDataSetChanged();
    }

    private void showDeleteMessage(Student student) {
        new AlertDialog.Builder(this)
                .setTitle("Delete student?")
                .setMessage("Permanently delete " + student.firstName + " " + student.lastName + "?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean wasDeleted = databaseHelper.deleteStudent(student.username);
                    if (wasDeleted) {
                        Toast.makeText(this, "Student deleted.", Toast.LENGTH_SHORT).show();
                        loadStudentList();
                    }
                })
                .show();
    }
}