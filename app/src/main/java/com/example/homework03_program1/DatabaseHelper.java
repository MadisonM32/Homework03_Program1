package com.example.homework03_program1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

/*
 * Name: Madison McKinney
 * Date: November 26, 2026
 * Description: Creates the student and major tables and saves their information.
 */
public class DatabaseHelper extends SQLiteOpenHelper
{
    private static final String DATABASE_NAME = "student_database.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_STUDENTS = "students";
    private static final String TABLE_MAJORS = "majors";

    public DatabaseHelper(Context context)
    {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database)
    {
        String createStudentsTable = "CREATE TABLE " + TABLE_STUDENTS + " (" +
                "username TEXT PRIMARY KEY COLLATE NOCASE, " +
                "first_name TEXT NOT NULL, " +
                "last_name TEXT NOT NULL, " +
                "email TEXT, " +
                "age INTEGER, " +
                "gpa REAL, " +
                "major TEXT)";
        database.execSQL(createStudentsTable);

        String createMajorsTable = "CREATE TABLE " + TABLE_MAJORS + " (" +
                "major_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "major_name TEXT NOT NULL COLLATE NOCASE UNIQUE, " +
                "major_prefix TEXT NOT NULL)";
        database.execSQL(createMajorsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion)
    {
        // Keep saved data until a real table change needs a migration.
    }

    public boolean addStudent(Student student)
    {
        SQLiteDatabase database = getWritableDatabase();
        Cursor usernameCursor = database.rawQuery(
        "SELECT username FROM " + TABLE_STUDENTS + " WHERE username = ? COLLATE NOCASE", new String[]{student.username});
        boolean usernameAlreadyExists = usernameCursor.moveToFirst();
        usernameCursor.close();
        if (usernameAlreadyExists)
        {
            database.close();
            return false;
        }

        ContentValues values = new ContentValues();
        values.put("first_name", student.firstName);
        values.put("last_name", student.lastName);
        values.put("username", student.username);
        values.put("email", student.email);
        values.put("age", student.age);
        values.put("gpa", student.gpa);
        values.put("major", student.major);
        long result = database.insert(TABLE_STUDENTS, null, values);
        database.close();
        return result != -1;
    }

    public boolean addMajor(Major major)
    {
        SQLiteDatabase database = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("major_name", major.majorName);
        values.put("major_prefix", major.majorPrefix);
        long result = database.insert(TABLE_MAJORS, null, values);
        database.close();
        return result != -1;
    }

    public ArrayList<Student> getAllStudents()
    {
        ArrayList<Student> studentList = new ArrayList<>();
        SQLiteDatabase database = getReadableDatabase();
        Cursor cursor = database.rawQuery("SELECT * FROM " + TABLE_STUDENTS + " ORDER BY last_name, first_name", null);
        while (cursor.moveToNext())
        {
            studentList.add(makeStudent(cursor));
        }
        cursor.close();
        database.close();
        return studentList;
    }

    public ArrayList<Major> getAllMajors()
    {
        ArrayList<Major> majorList = new ArrayList<>();
        SQLiteDatabase database = getReadableDatabase();
        Cursor cursor = database.rawQuery("SELECT * FROM " + TABLE_MAJORS + " ORDER BY major_name", null);
        while (cursor.moveToNext())
        {
            majorList.add(makeMajor(cursor));
        }
        cursor.close();
        database.close();
        return majorList;
    }

    public Student getStudent(String username)
    {
        SQLiteDatabase database = getReadableDatabase();
        Cursor cursor = database.query(TABLE_STUDENTS, null, "username = ?", new String[]{username}, null, null, null);
        Student student = null;
        if (cursor.moveToFirst())
        {
            student = makeStudent(cursor);
        }
        cursor.close();
        database.close();
        return student;
    }

    public boolean updateStudent(Student student)
    {
        SQLiteDatabase database = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("first_name", student.firstName);
        values.put("last_name", student.lastName);
        values.put("email", student.email);
        values.put("age", student.age);
        values.put("gpa", student.gpa);
        values.put("major", student.major);
        int rowsChanged = database.update(TABLE_STUDENTS, values, "username = ?", new String[]{student.username});
        database.close();
        return rowsChanged > 0;
    }

    public boolean deleteStudent(String username)
    {
        SQLiteDatabase database = getWritableDatabase();
        int rowsDeleted = database.delete(TABLE_STUDENTS, "username = ?", new String[]{username});
        database.close();
        return rowsDeleted > 0;
    }

    public ArrayList<Student> searchStudents(String name, String username, String major, double minimumGpa, double maximumGpa)
    {
        ArrayList<Student> studentList = new ArrayList<>();
        SQLiteDatabase database = getReadableDatabase();
        String sql = "SELECT * FROM " + TABLE_STUDENTS +
                " WHERE (first_name LIKE ? OR last_name LIKE ?)" +
                " AND username LIKE ? AND major LIKE ? AND gpa >= ? AND gpa <= ?" +
                " ORDER BY last_name, first_name";
        String[] searchValues =
                {
                "%" + name + "%", "%" + name + "%", "%" + username + "%", "%" + major + "%", String.valueOf(minimumGpa), String.valueOf(maximumGpa)
                };
        Cursor cursor = database.rawQuery(sql, searchValues);
        while (cursor.moveToNext())
        {
            studentList.add(makeStudent(cursor));
        }
        cursor.close();
        database.close();
        return studentList;
    }

    private Student makeStudent(Cursor cursor)
    {
        String firstName = cursor.getString(cursor.getColumnIndexOrThrow("first_name"));
        String lastName = cursor.getString(cursor.getColumnIndexOrThrow("last_name"));
        String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));
        String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
        int age = cursor.getInt(cursor.getColumnIndexOrThrow("age"));
        double gpa = cursor.getDouble(cursor.getColumnIndexOrThrow("gpa"));
        String major = cursor.getString(cursor.getColumnIndexOrThrow("major"));
        return new Student(firstName, lastName, username, email, age, gpa, major);
    }

    private Major makeMajor(Cursor cursor)
    {
        long majorId = cursor.getLong(cursor.getColumnIndexOrThrow("major_id"));
        String majorName = cursor.getString(cursor.getColumnIndexOrThrow("major_name"));
        String majorPrefix = cursor.getString(cursor.getColumnIndexOrThrow("major_prefix"));
        return new Major(majorId, majorName, majorPrefix);
    }
}
