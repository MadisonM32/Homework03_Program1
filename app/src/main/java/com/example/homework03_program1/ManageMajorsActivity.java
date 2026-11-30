package com.example.homework03_program1;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/*
 * Name: Madison McKinney
 * Date: November 26, 2026
 * Description: Adds majors and shows the majors saved in the database.
 */
public class ManageMajorsActivity extends AppCompatActivity {
    private DatabaseHelper databaseHelper;
    private EditText majorNameEditText;
    private EditText majorPrefixEditText;
    private ListView majorsListView;
    private ArrayList<Major> majorList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_majors);

        databaseHelper = new DatabaseHelper(this);
        majorNameEditText = findViewById(R.id.majorNameEditText);
        majorPrefixEditText = findViewById(R.id.majorPrefixEditText);
        majorsListView = findViewById(R.id.majorsListView);
        majorsListView.setEmptyView(findViewById(R.id.noMajorsTextView));

        Button addMajorButton = findViewById(R.id.addMajorButton);
        Button backFromMajorsButton = findViewById(R.id.backFromMajorsButton);
        addMajorButton.setOnClickListener(view -> addMajor());
        backFromMajorsButton.setOnClickListener(view -> finish());
        loadMajors();
    }

    private void addMajor() {
        String majorName = majorNameEditText.getText().toString().trim();
        String majorPrefix = majorPrefixEditText.getText().toString().trim().toUpperCase();
        if (majorName.isEmpty() || majorPrefix.isEmpty()) {
            Toast.makeText(this, "Enter a major name and prefix.", Toast.LENGTH_SHORT).show();
            return;
        }

        Major major = new Major(0, majorName, majorPrefix);
        boolean wasAdded = databaseHelper.addMajor(major);
        if (wasAdded) {
            majorNameEditText.setText("");
            majorPrefixEditText.setText("");
            loadMajors();
            Toast.makeText(this, "Major added.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "That major is already in the list.", Toast.LENGTH_LONG).show();
        }
    }

    private void loadMajors() {
        majorList = databaseHelper.getAllMajors();
        ArrayAdapter<Major> majorAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, majorList);
        majorsListView.setAdapter(majorAdapter);
    }
}