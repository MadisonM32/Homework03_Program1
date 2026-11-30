package com.example.homework03_program1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/*
 * Name: Madison McKinney
 * Date: November 26, 2026
 * Description: Adds a student or edits a student already saved in the database.
 */
public class StudentFormActivity extends AppCompatActivity {
    private DatabaseHelper databaseHelper;
    private ArrayList<Major> majorList;
    private EditText firstNameEditText;
    private EditText lastNameEditText;
    private EditText usernameEditText;
    private EditText emailEditText;
    private EditText ageEditText;
    private EditText gpaEditText;
    private Spinner majorSpinner;
    private TextView studentFormTitleTextView;
    private Button saveStudentButton;
    private boolean isEditing;
    private String originalUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_form);

        databaseHelper = new DatabaseHelper(this);
        firstNameEditText = findViewById(R.id.firstNameEditText);
        lastNameEditText = findViewById(R.id.lastNameEditText);
        usernameEditText = findViewById(R.id.usernameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        ageEditText = findViewById(R.id.ageEditText);
        gpaEditText = findViewById(R.id.gpaEditText);
        majorSpinner = findViewById(R.id.majorSpinner);
        studentFormTitleTextView = findViewById(R.id.studentFormTitleTextView);
        saveStudentButton = findViewById(R.id.saveStudentButton);
        Button addMajorFromFormButton = findViewById(R.id.add_major_from_form_button);
        Button cancelFormButton = findViewById(R.id.cancelFormButton);

        loadMajorSpinner();
        originalUsername = getIntent().getStringExtra("username");
        if (originalUsername != null) {
            isEditing = true;
            studentFormTitleTextView.setText("Update Student");
            saveStudentButton.setText("Update Student");
            usernameEditText.setEnabled(false);
            loadStudentForEditing();
        }

        saveStudentButton.setOnClickListener(view -> saveStudent());
        addMajorFromFormButton.setOnClickListener(view -> {
            Intent intent = new Intent(StudentFormActivity.this, ManageMajorsActivity.class);
            startActivity(intent);
        });
        cancelFormButton.setOnClickListener(view -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (databaseHelper != null && majorSpinner != null) {
            loadMajorSpinner();
        }
    }

    private void loadMajorSpinner() {
        String selectedMajorName = "";
        int selectedPosition = majorSpinner.getSelectedItemPosition();
        if (majorList != null && selectedPosition >= 0 && selectedPosition < majorList.size()) {
            selectedMajorName = majorList.get(selectedPosition).majorName;
        }

        majorList = databaseHelper.getAllMajors();
        ArrayList<String> majorNames = new ArrayList<>();
        for (Major major : majorList) {
            majorNames.add(major.toString());
        }

        if (majorNames.isEmpty()) {
            majorNames.add("No majors yet. Tap Add Major.");
        }

        ArrayAdapter<String> majorAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, majorNames);
        majorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        majorSpinner.setAdapter(majorAdapter);

        for (int index = 0; index < majorList.size(); index++) {
            if (majorList.get(index).majorName.equalsIgnoreCase(selectedMajorName)) {
                majorSpinner.setSelection(index);
                break;
            }
        }
    }

    private void loadStudentForEditing() {
        Student student = databaseHelper.getStudent(originalUsername);
        if (student == null) {
            Toast.makeText(this, "Student was not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        firstNameEditText.setText(student.firstName);
        lastNameEditText.setText(student.lastName);
        usernameEditText.setText(student.username);
        emailEditText.setText(student.email);
        ageEditText.setText(String.valueOf(student.age));
        gpaEditText.setText(String.valueOf(student.gpa));
        for (int index = 0; index < majorList.size(); index++) {
            if (majorList.get(index).majorName.equalsIgnoreCase(student.major)) {
                majorSpinner.setSelection(index);
            }
        }
    }

    private void saveStudent() {
        if (majorList.isEmpty()) {
            Toast.makeText(this, "Add a major before saving a student.", Toast.LENGTH_LONG).show();
            return;
        }

        String firstName = firstNameEditText.getText().toString().trim();
        String lastName = lastNameEditText.getText().toString().trim();
        String username = usernameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String ageText = ageEditText.getText().toString().trim();
        String gpaText = gpaEditText.getText().toString().trim();

        if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() || email.isEmpty() || ageText.isEmpty() || gpaText.isEmpty()) {
            Toast.makeText(this, "Please fill in every box.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int age = Integer.parseInt(ageText);
            double gpa = Double.parseDouble(gpaText);
            boolean hasInvalidStudentNumbers = age < 1 || Double.isNaN(gpa)
                    || Double.isInfinite(gpa) || gpa < 0.0 || gpa > 4.0;

            if (hasInvalidStudentNumbers) {
                Toast.makeText(this, "Enter a valid age and a GPA from 0 to 4.", Toast.LENGTH_SHORT).show();
                return;
            }

            String majorName = majorList.get(majorSpinner.getSelectedItemPosition()).majorName;
            Student student = new Student(firstName, lastName, username, email, age, gpa, majorName);
            if (isEditing) {
                boolean wasUpdated = databaseHelper.updateStudent(student);
                if (wasUpdated) {
                    Toast.makeText(this, "Student information updated.", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "The update did not work.", Toast.LENGTH_SHORT).show();
                }
            } else {
                boolean wasAdded = databaseHelper.addStudent(student);
                if (wasAdded) {
                    Toast.makeText(this, "Student added.", Toast.LENGTH_SHORT).show();
                    clearFields();
                } else {
                    Toast.makeText(this, "That username is already being used.", Toast.LENGTH_LONG).show();
                }
            }
        } catch (NumberFormatException exception) {
            Toast.makeText(this, "Age and GPA must be numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        firstNameEditText.setText("");
        lastNameEditText.setText("");
        usernameEditText.setText("");
        emailEditText.setText("");
        ageEditText.setText("");
        gpaEditText.setText("");
        majorSpinner.setSelection(0);
    }
}
