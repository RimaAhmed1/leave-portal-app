package com.agileoracles.leave_portal_app.dto;

public class FileListResponse {

    private Long leaveRequestId;

    private String fileName;

    private String employeeName;

    private String employeeEmail;

    private String category;

    private String reason;

    private String createdAt;

    private String objectName;

    private String objectId;

    private String bucketName;

    private Long size;

    private String etag;

    private String ociTimeCreated;


    public FileListResponse(
            Long leaveRequestId,
            String fileName,
            String employeeName,
            String employeeEmail,
            String category,
            String reason,
            String createdAt,
            String objectName,
            String objectId,
            String bucketName,
            Long size,
            String etag,
            String ociTimeCreated) {

        this.leaveRequestId = leaveRequestId;

        this.fileName = fileName;

        this.employeeName = employeeName;

        this.employeeEmail = employeeEmail;

        this.category = category;

        this.reason = reason;

        this.createdAt = createdAt;

        this.objectName = objectName;

        this.objectId = objectId;

        this.bucketName = bucketName;

        this.size = size;

        this.etag = etag;

        this.ociTimeCreated = ociTimeCreated;
    }


    public Long getLeaveRequestId() {
        return leaveRequestId;
    }

    public String getFileName() {
        return fileName;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getEmployeeEmail() {
        return employeeEmail;
    }

    public String getCategory() {
        return category;
    }

    public String getReason() {
        return reason;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getObjectName() {
        return objectName;
    }

    public String getObjectId() {
        return objectId;
    }

    public String getBucketName() {
        return bucketName;
    }

    public Long getSize() {
        return size;
    }

    public String getEtag() {
        return etag;
    }

    public String getOciTimeCreated() {
        return ociTimeCreated;
    }
}