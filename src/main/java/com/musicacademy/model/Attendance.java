package com.musicacademy.model;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;

public class Attendance implements Serializable {
    private int attendanceId;
    private int enrollmentId;
    private int classId;
    private Date attendanceDate;
    private boolean isPresent;
    private String remarks;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Attendance() {}

    public Attendance(int attendanceId, int enrollmentId, int classId, Date attendanceDate, boolean isPresent) {
        this.attendanceId = attendanceId;
        this.enrollmentId = enrollmentId;
        this.classId = classId;
        this.attendanceDate = attendanceDate;
        this.isPresent = isPresent;
    }

    public int getAttendanceId() { return attendanceId; }
    public void setAttendanceId(int attendanceId) { this.attendanceId = attendanceId; }

    public int getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(int enrollmentId) { this.enrollmentId = enrollmentId; }

    public int getClassId() { return classId; }
    public void setClassId(int classId) { this.classId = classId; }

    public Date getAttendanceDate() { return attendanceDate; }
    public void setAttendanceDate(Date attendanceDate) { this.attendanceDate = attendanceDate; }

    public boolean isPresent() { return isPresent; }
    public void setPresent(boolean present) { isPresent = present; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
