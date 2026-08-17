package com.agileoracles.leave_portal_app.dto;

public class FileObjectResponse {

    private String objectName;
    private Long size;
    private String etag;
    private String timeCreated;

    public FileObjectResponse(
            String objectName,
            Long size,
            String etag,
            String timeCreated) {

        this.objectName = objectName;
        this.size = size;
        this.etag = etag;
        this.timeCreated = timeCreated;
    }

    public String getObjectName() {
        return objectName;
    }

    public Long getSize() {
        return size;
    }

    public String getEtag() {
        return etag;
    }

    public String getTimeCreated() {
        return timeCreated;
    }
}