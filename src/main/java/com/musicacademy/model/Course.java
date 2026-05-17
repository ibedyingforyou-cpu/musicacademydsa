package com.musicacademy.model;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;

public class Course implements Serializable {
    private int courseId;
    private String courseName;
    private String courseCode;
    private String description;
    private String instructorName;
    private int durationWeeks;
    private String level;
    private int capacity;
    private double courseFee;
    private Date startDate;
    private Date endDate;
    private byte[] image;
    private boolean isActive;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Course() {}

    public Course(int courseId, String courseName, String courseCode, String description, 
                  String instructorName, int durationWeeks, String level, int capacity, double courseFee) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.description = description;
        this.instructorName = instructorName;
        this.durationWeeks = durationWeeks;
        this.level = level;
        this.capacity = capacity;
        this.courseFee = courseFee;
    }

    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getInstructorName() { return instructorName; }
    public void setInstructorName(String instructorName) { this.instructorName = instructorName; }

    public int getDurationWeeks() { return durationWeeks; }
    public void setDurationWeeks(int durationWeeks) { this.durationWeeks = durationWeeks; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public double getCourseFee() { return courseFee; }
    public void setCourseFee(double courseFee) { this.courseFee = courseFee; }

    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }

    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }

    public byte[] getImage() { return image; }
    public void setImage(byte[] image) { this.image = image; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
