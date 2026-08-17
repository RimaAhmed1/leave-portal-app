package com.agileoracles.leave_portal_app.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "leave_requests")
public class LeaveRequest {


    // ==========================================
    // ID
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String bucketName;
    // ==========================================
    // EMPLOYEE
    // ==========================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "employee_id",
            nullable = false
    )
    @JsonIgnoreProperties("leaveRequests")
    private User employee;


    private String employeeName;


    // ==========================================
    // LEAVE INFORMATION
    // ==========================================

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LeaveType type;


    private LocalDate startDate;


    private LocalDate endDate;


    @Column(length = 2000)
    private String reason;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LeaveStatus status =
            LeaveStatus.PENDING;


    private String category;


    /*
     * Kept in backend/database,
     * but it does not need to be shown in UI.
     */
    private String keyword;


    // ==========================================
    // FILE / OCI
    // ==========================================

    private String fileName;


    @Column(length = 2000)
    private String fileUrl;


    private String objectName;


    private String objectId;


    private LocalDateTime uploadTimestamp;


    // ==========================================
    // AUDIT
    // ==========================================

    private LocalDateTime createdAt;


    private String reviewedBy;


    private LocalDateTime reviewedAt;


    // ==========================================
    // AUTO VALUES
    // ==========================================

    @PrePersist
    public void prePersist() {

        if (createdAt == null) {

            createdAt =
                    LocalDateTime.now();
        }

        if (status == null) {

            status =
                    LeaveStatus.PENDING;
        }
    }


    // ==========================================
    // GETTERS / SETTERS
    // ==========================================

    public Long getId() {
        return id;
    }


    public User getEmployee() {
        return employee;
    }


    public void setEmployee(
            User employee) {

        this.employee =
                employee;
    }

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }
    public String getEmployeeName() {
        return employeeName;
    }


    public void setEmployeeName(
            String employeeName) {

        this.employeeName =
                employeeName;
    }


    public LeaveType getType() {
        return type;
    }


    public void setType(
            LeaveType type) {

        this.type =
                type;
    }


    public LocalDate getStartDate() {
        return startDate;
    }


    public void setStartDate(
            LocalDate startDate) {

        this.startDate =
                startDate;
    }


    public LocalDate getEndDate() {
        return endDate;
    }


    public void setEndDate(
            LocalDate endDate) {

        this.endDate =
                endDate;
    }


    public String getReason() {
        return reason;
    }


    public void setReason(
            String reason) {

        this.reason =
                reason;
    }


    public LeaveStatus getStatus() {
        return status;
    }


    public void setStatus(
            LeaveStatus status) {

        this.status =
                status;
    }


    public String getCategory() {
        return category;
    }


    public void setCategory(
            String category) {

        this.category =
                category;
    }


    public String getKeyword() {
        return keyword;
    }


    public void setKeyword(
            String keyword) {

        this.keyword =
                keyword;
    }


    public String getFileName() {
        return fileName;
    }


    public void setFileName(
            String fileName) {

        this.fileName =
                fileName;
    }


    public String getFileUrl() {
        return fileUrl;
    }


    public void setFileUrl(
            String fileUrl) {

        this.fileUrl =
                fileUrl;
    }


    public String getObjectName() {
        return objectName;
    }


    public void setObjectName(
            String objectName) {

        this.objectName =
                objectName;
    }


    public String getObjectId() {
        return objectId;
    }


    public void setObjectId(
            String objectId) {

        this.objectId =
                objectId;
    }


    public LocalDateTime
    getUploadTimestamp() {

        return uploadTimestamp;
    }


    public void setUploadTimestamp(
            LocalDateTime uploadTimestamp) {

        this.uploadTimestamp =
                uploadTimestamp;
    }


    public LocalDateTime
    getCreatedAt() {

        return createdAt;
    }


    public void setCreatedAt(
            LocalDateTime createdAt) {

        this.createdAt =
                createdAt;
    }


    public String getReviewedBy() {
        return reviewedBy;
    }


    public void setReviewedBy(
            String reviewedBy) {

        this.reviewedBy =
                reviewedBy;
    }


    public LocalDateTime
    getReviewedAt() {

        return reviewedAt;
    }


    public void setReviewedAt(
            LocalDateTime reviewedAt) {

        this.reviewedAt =
                reviewedAt;
    }
}