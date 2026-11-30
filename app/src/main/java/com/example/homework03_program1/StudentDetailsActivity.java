package com.example.homework03_program1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/*
 * Name: Madison McKinney
 * Date: November 27, 2026
 * Description: Shows all of the saved information for one student.
 */
public class StudentDetailsActivity extends AppCompatActivity {
    private DatabaseHelper databaseHelper;
    private String studentUsername;
    private TextView studentNameTextView;
    private TextView detailUsernameTextView;
    private TextView detailEmailTextView;
    private TextView detailAgeTextView;
    private TextView detailGpaTextView;
    private TextView detailMajorTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_details);

        databaseHelper = new DatabaseHelper(this);
        studentUsername = getIntent().getStringExtra("username");
        studentNameTextView = findViewById(R.id.studentNameTextView);
        detailUsernameTextView = findViewById(R.id.detailUsernameTextView);
        detailEmailTextView = findViewById(R.id.detailEmailTextView);
        detailAgeTextView = findViewById(R.id.detailAgeTextView);
        detailGpaTextView = findViewById(R.id.detailGpaTextView);
        detailMajorTextView = findViewById(R.id.detailMajorTextView);

        Button editStudentButton = findViewById(R.id.editStudentButton);
        Button backFromDetailsButton = findViewById(R.id.backFromDetailsButton);
        editStudentButton.setOnClickListener(view -> {
            Intent intent = new Intent(StudentDetailsActivity.this, StudentFormActivity.class);
            intent.putExtra("username", studentUsername);
            startActivity(intent);
        });
        backFromDetailsButton.setOnClickListener(view -> finish());
        loadStudentDetails();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (databaseHelper != null) {
            loadStudentDetails();
        }
    }

    private void loadStudentDetails() {
        Student student = databaseHelper.getStudent(studentUsername);
        if (student == null) {
            Toast.makeText(this, "Student was not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        studentNameTextView.setText(student.firstName + " " + student.lastName);
        detailUsernameTextView.setText("Username: " + student.username);
        detailEmailTextView.setText("Email: " + student.email);
        detailAgeTextView.setText("Age: " + student.age);
        detailGpaTextView.setText("GPA: "
                + String.format(java.util.Locale.US, "%.2f", student.gpa));
        detailMajorTextView.setText("Major: " + student.major);
    }
}
