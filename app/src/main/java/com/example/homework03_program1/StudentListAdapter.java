package com.example.homework03_program1;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

/*
 * Name: Madison McKinney
 * Date: November 26, 2026
 * Description: Shows student names and usernames in the main list.
 */
public class StudentListAdapter extends BaseAdapter
{
    private Context context;
    private ArrayList<Student> studentList;

    public StudentListAdapter(Context context, ArrayList<Student> studentList)
    {
        this.context = context;
        this.studentList = studentList;
    }

    @Override
    public int getCount()
    {
        return studentList.size();
    }

    @Override
    public Student getItem(int position)
    {
        return studentList.get(position);
    }

    @Override
    public long getItemId(int position)
    {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent)
    {
        if (convertView == null)
        {
            convertView = LayoutInflater.from(context).inflate(R.layout.student_row, parent, false);
        }
        Student currentStudent = getItem(position);
        TextView nameTextView = convertView.findViewById(R.id.studentNameTextView);
        TextView usernameTextView = convertView.findViewById(R.id.studentUsernameTextView);
        nameTextView.setText(currentStudent.firstName + " " + currentStudent.lastName);
        usernameTextView.setText("Username: " + currentStudent.username);
        return convertView;
    }
}