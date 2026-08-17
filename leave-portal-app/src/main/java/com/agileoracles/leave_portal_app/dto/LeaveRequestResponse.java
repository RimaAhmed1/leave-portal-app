package com.agileoracles.leave_portal_app.dto;

import com.agileoracles.leave_portal_app.model.LeaveRequest;

public class LeaveRequestResponse {

    private Long id;

    private Long employeeId;

    private String employeeName;

    private String employeeEmail;

    private String type;

    private String startDate;

    private String endDate;

    private String reason;

    private String status;

    private String reviewedBy;

    private String reviewedAt;

    private String createdAt;

    private String category;

    private String keyword;

    private String fileName;

    private String fileUrl;

    private String objectName;

    private String objectId;

    public LeaveRequestResponse(
            LeaveRequest request) {

        this.id = request.getId();

        if (request.getEmployee() != null) {

            this.employeeId =
                    request.getEmployee().getId();

            this.employeeName =
                    request.getEmployee().getName();

            this.employeeEmail =
                    request.getEmployee().getEmail();
        }

        this.type =
                request.getType() != null
                        ? request.getType().name()
                        : null;

        this.startDate =
                request.getStartDate() != null
                        ? request.getStartDate().toString()
                        : null;

        this.endDate =
                request.getEndDate() != null
                        ? request.getEndDate().toString()
                        : null;

        this.reason =
                request.getReason();

        this.status =
                request.getStatus() != null
                        ? request.getStatus().name()
                        : null;

        this.reviewedBy =
                request.getReviewedBy();

        this.reviewedAt =
                request.getReviewedAt() != null
                        ? request.getReviewedAt().toString()
                        : null;

        this.createdAt =
                request.getCreatedAt() != null
                        ? request.getCreatedAt().toString()
                        : null;

        this.category =
                request.getCategory();

        this.keyword =
                request.getKeyword();

        this.fileName =
                request.getFileName();

        this.fileUrl =
                request.getFileUrl();

        this.objectName =
                request.getObjectName();

        this.objectId =
                request.getObjectId();
    }

    public Long getId() {
        return id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getEmployeeEmail() {
        return employeeEmail;
    }

    public String getType() {
        return type;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public String getReason() {
        return reason;
    }

    public String getStatus() {
        return status;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public String getReviewedAt() {
        return reviewedAt;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getCategory() {
        return category;
    }

    public String getKeyword() {
        return keyword;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public String getObjectName() {
        return objectName;
    }

    public String getObjectId() {
        return objectId;
    }
}