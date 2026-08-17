package com.agileoracles.leave_portal_app.dto;

import java.time.LocalDateTime;

public class LeaveUploadResponse {

    private String authenticatedUser;

    private String uploadedFileName;

    private String leaveCategory;

    private String matchedKeyword;

    private String reason;

    private LocalDateTime uploadTimestamp;

    private String objectName;

    private String objectId;

    public LeaveUploadResponse(
            String authenticatedUser,
            String uploadedFileName,
            String leaveCategory,
            String matchedKeyword,
            String reason,
            LocalDateTime uploadTimestamp,
            String objectName,
            String objectId) {

        this.authenticatedUser =
                authenticatedUser;

        this.uploadedFileName =
                uploadedFileName;

        this.leaveCategory =
                leaveCategory;

        this.matchedKeyword =
                matchedKeyword;

        this.reason =
                reason;

        this.uploadTimestamp =
                uploadTimestamp;

        this.objectName =
                objectName;

        this.objectId =
                objectId;
    }

    public String getAuthenticatedUser() {
        return authenticatedUser;
    }

    public String getUploadedFileName() {
        return uploadedFileName;
    }

    public String getLeaveCategory() {
        return leaveCategory;
    }

    public String getMatchedKeyword() {
        return matchedKeyword;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getUploadTimestamp() {
        return uploadTimestamp;
    }

    public String getObjectName() {
        return objectName;
    }

    public String getObjectId() {
        return objectId;
    }
}