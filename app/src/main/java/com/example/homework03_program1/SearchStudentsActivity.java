package com.example.homework03_program1;

/*
 * Name: Madison McKinney
 * Date: November 27, 2026
 * Description: Lets the admin find students by name, username, major, and GPA.
 */

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class SearchStudentsActivity extends AppCompatActivity {
    private EditText nameEditText;
    private EditText usernameEditText;
    private EditText majorEditText;
    private EditText minimumGpaEditText;
    private EditText maximumGpaEditText;
    private ListView resultsListView;
    private TextView noResultsTextView;
    private SearchStudentAdapter searchStudentAdapter;
    private ArrayList<Student> searchResults;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_students);

        databaseHelper = new DatabaseHelper(this);

        nameEditText = findViewById(R.id.searchNameEditText);
        usernameEditText = findViewById(R.id.searchUsernameEditText);
        majorEditText = findViewById(R.id.searchMajorEditText);
        minimumGpaEditText = findViewById(R.id.minimumGpaEditText);
        maximumGpaEditText = findViewById(R.id.maximumGpaEditText);
        resultsListView = findViewById(R.id.searchResultsListView);
        noResultsTextView = findViewById(R.id.noSearchResultsTextView);

        searchResults = new ArrayList<>();
        searchStudentAdapter = new SearchStudentAdapter(this, searchResults);
        resultsListView.setAdapter(searchStudentAdapter);
        resultsListView.setEmptyView(noResultsTextView);

        Button searchButton = findViewById(R.id.searchButton);
        Button clearButton = findViewById(R.id.clearSearchButton);
        Button backButton = findViewById(R.id.backFromSearchButton);

        searchButton.setOnClickListener(view -> searchStudents());
        clearButton.setOnClickListener(view -> clearSearch());
        backButton.setOnClickListener(view -> finish());

        resultsListView.setOnItemClickListener((parent, view, position, id) -> {
            Student selectedStudent = searchResults.get(position);
            Intent detailsIntent = new Intent(this, StudentDetailsActivity.class);
            detailsIntent.putExtra("username", selectedStudent.username);
            startActivity(detailsIntent);
        });
    }

    // Reads the filters and asks the database for matching students.
    private void searchStudents() {
        String name = nameEditText.getText().toString().trim();
        String username = usernameEditText.getText().toString().trim();
        String major = majorEditText.getText().toString().trim();
        String minimumText = minimumGpaEditText.getText().toString().trim();
        String maximumText = maximumGpaEditText.getText().toString().trim();

        double minimumGpa = 0.0;
        double maximumGpa = 4.0;

        try {
            if (!minimumText.isEmpty()) {
                minimumGpa = Double.parseDouble(minimumText);
            }

            if (!maximumText.isEmpty()) {
                maximumGpa = Double.parseDouble(maximumText);
            }
        } catch (NumberFormatException error) {
            Toast.makeText(this, "Enter a valid GPA number.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean hasInvalidGpaRange = Double.isNaN(minimumGpa)
                || Double.isInfinite(minimumGpa)
                || Double.isNaN(maximumGpa)
                || Double.isInfinite(maximumGpa)
                || minimumGpa < 0 || maximumGpa > 4 || minimumGpa > maximumGpa;

        if (hasInvalidGpaRange) {
            Toast.makeText(this, "Use a GPA range from 0 to 4.", Toast.LENGTH_SHORT).show();
            return;
        }

        searchResults.clear();
        searchResults.addAll(databaseHelper.searchStudents(
                name, username, major, minimumGpa, maximumGpa));
        searchStudentAdapter.notifyDataSetChanged();

        if (searchResults.isEmpty()) {
            noResultsTextView.setText("No students matched those filters.");
        }
    }

    // Erases the search boxes and clears the old results.
    private void clearSearch() {
        nameEditText.setText("");
        usernameEditText.setText("");
        majorEditText.setText("");
        minimumGpaEditText.setText("");
        maximumGpaEditText.setText("");
        searchResults.clear();
        searchStudentAdapter.notifyDataSetChanged();
        noResultsTextView.setText("Enter one or more filters, then tap Search.");
    }
}
