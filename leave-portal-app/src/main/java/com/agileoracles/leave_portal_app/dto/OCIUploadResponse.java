package com.agileoracles.leave_portal_app.dto;

public class OCIUploadResponse {

    private String objectName;
    private String objectId;
    private String fileUrl;
    private String bucketName;

    public OCIUploadResponse(
            String objectName,
            String objectId,
            String fileUrl,
            String bucketName) {

        this.objectName = objectName;
        this.objectId = objectId;
        this.fileUrl = fileUrl;
        this.bucketName = bucketName;
    }

    public String getObjectName() {
        return objectName;
    }

    public void setObjectName(String objectName) {
        this.objectName = objectName;
    }

    public String getObjectId() {
        return objectId;
    }

    public void setObjectId(String objectId) {
        this.objectId = objectId;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }
}