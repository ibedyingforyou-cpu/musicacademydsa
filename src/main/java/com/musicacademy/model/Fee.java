package com.musicacademy.model;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;

public class Fee implements Serializable {
    private int feeId;
    private int enrollmentId;
    private int courseId;
    private double amount;
    private Date dueDate;
    private Date paymentDate;
    private String paymentMethod;
    private String status;
    private String transactionId;
    private String notes;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Fee() {}

    public Fee(int feeId, int enrollmentId, int courseId, double amount, String status) {
        this.feeId = feeId;
        this.enrollmentId = enrollmentId;
        this.courseId = courseId;
        this.amount = amount;
        this.status = status;
    }

    public int getFeeId() { return feeId; }
    public void setFeeId(int feeId) { this.feeId = feeId; }

    public int getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(int enrollmentId) { this.enrollmentId = enrollmentId; }

    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public Date getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Date paymentDate) { this.paymentDate = paymentDate; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
