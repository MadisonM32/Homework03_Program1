package com.example.homework03_program1;

/*
 * Name: Madison McKinney
 * Date: November 26, 2026
 * Description: Keeps the name and short code for one major.
 */
public class Major
{
    public long majorId;
    public String majorName;
    public String majorPrefix;

    public Major(long majorId, String majorName, String majorPrefix)
    {
        this.majorId = majorId;
        this.majorName = majorName;
        this.majorPrefix = majorPrefix;
    }

    @Override
    public String toString()
    {
        return majorName + " (" + majorPrefix + ")";
    }
}