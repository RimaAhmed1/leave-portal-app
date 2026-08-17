package com.agileoracles.leave_portal_app.exception;

public class OCIUploadException
        extends RuntimeException {

    public OCIUploadException(
            String message) {

        super(message);
    }

    public OCIUploadException(
            String message,
            Throwable cause) {

        super(message, cause);
    }
}