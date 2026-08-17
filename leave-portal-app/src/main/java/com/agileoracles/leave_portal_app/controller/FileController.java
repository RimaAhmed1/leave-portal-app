package com.agileoracles.leave_portal_app.controller;

import com.agileoracles.leave_portal_app.dto.FileListResponse;
import com.agileoracles.leave_portal_app.exception.ResourceNotFoundException;
import com.agileoracles.leave_portal_app.model.LeaveRequest;
import com.agileoracles.leave_portal_app.model.Role;
import com.agileoracles.leave_portal_app.model.User;
import com.agileoracles.leave_portal_app.repository.LeaveRequestRepository;
import com.agileoracles.leave_portal_app.repository.UserRepository;
import com.agileoracles.leave_portal_app.service.OCIStorageService;

import com.oracle.bmc.objectstorage.model.ObjectSummary;
import com.oracle.bmc.objectstorage.responses.GetObjectResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final OCIStorageService ociStorageService;

    private final LeaveRequestRepository leaveRequestRepository;

    private final UserRepository userRepository;


    public FileController(
            OCIStorageService ociStorageService,
            LeaveRequestRepository leaveRequestRepository,
            UserRepository userRepository) {

        this.ociStorageService =
                ociStorageService;

        this.leaveRequestRepository =
                leaveRequestRepository;

        this.userRepository =
                userRepository;
    }


    // ==========================================
    // LIST FILES
    //
    // EMPLOYEE:
    // only their own files
    //
    // HR / ADMIN:
    // all files for this deployment/prefix
    // ==========================================

    @GetMapping
    public ResponseEntity<List<FileListResponse>>
    listFiles(
            @AuthenticationPrincipal
            OAuth2User oauthUser) {

        User currentUser =
                getAuthenticatedUser(
                        oauthUser
                );


        List<ObjectSummary> objects =
                ociStorageService
                        .listObjects();


        List<FileListResponse> response =
                new ArrayList<>();


        for (ObjectSummary object : objects) {

            Optional<LeaveRequest> requestOptional =
                    leaveRequestRepository
                            .findByObjectName(
                                    object.getName()
                            );


            /*
             * Object exists in OCI,
             * but no matching metadata exists in APP1.
             *
             * Do not expose it in the application.
             */
            if (requestOptional.isEmpty()) {

                continue;
            }


            LeaveRequest request =
                    requestOptional.get();


            // ==================================
            // EMPLOYEE VISIBILITY CHECK
            // ==================================

            if (currentUser.getRole()
                    == Role.EMPLOYEE
                    && !isOwner(
                    currentUser,
                    request
            )) {

                /*
                 * Employee is not the owner
                 * of this leave request.
                 *
                 * Skip the file.
                 */
                continue;
            }


            String employeeName =
                    null;

            String employeeEmail =
                    null;


            if (request.getEmployee()
                    != null) {

                employeeName =
                        request
                                .getEmployee()
                                .getName();

                employeeEmail =
                        request
                                .getEmployee()
                                .getEmail();
            }


            FileListResponse item =
                    new FileListResponse(

                            request.getId(),

                            request.getFileName(),

                            employeeName,

                            employeeEmail,

                            request.getCategory(),

                            request.getReason(),

                            request.getCreatedAt()
                                    != null
                                    ? request
                                      .getCreatedAt()
                                      .toString()
                                    : null,

                            request.getObjectName(),

                            request.getObjectId(),

                            request.getBucketName(),

                            object.getSize(),

                            object.getEtag(),

                            object.getTimeCreated()
                                    != null
                                    ? object
                                      .getTimeCreated()
                                      .toString()
                                    : null
                    );


            response.add(
                    item
            );
        }


        return ResponseEntity.ok(
                response
        );
    }


    // ==========================================
    // DOWNLOAD FILE
    //
    // EMPLOYEE:
    // only their own file
    //
    // HR / ADMIN:
    // allowed
    // ==========================================

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]>
    downloadFile(

            @PathVariable Long id,

            @AuthenticationPrincipal
            OAuth2User oauthUser) {

        try {

            // ==================================
            // 1. CURRENT USER
            // ==================================

            User currentUser =
                    getAuthenticatedUser(
                            oauthUser
                    );


            // ==================================
            // 2. FIND REQUEST IN ORACLE DB
            // ==================================

            LeaveRequest leaveRequest =
                    leaveRequestRepository
                            .findById(
                                    id
                            )
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Leave request not found: "
                                                    + id
                                    )
                            );


            // ==================================
            // 3. AUTHORIZATION
            // ==================================

            if (currentUser.getRole()
                    == Role.EMPLOYEE
                    && !isOwner(
                    currentUser,
                    leaveRequest
            )) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You are not allowed to download this file"
                );
            }


            /*
             * HR and ADMIN reach this point
             * without the ownership restriction.
             */


            // ==================================
            // 4. GET OCI OBJECT NAME
            // ==================================

            String objectName =
                    leaveRequest
                            .getObjectName();


            if (objectName == null
                    || objectName.isBlank()) {

                throw new ResourceNotFoundException(
                        "OCI object is not available for leave request: "
                                + id
                );
            }


            // ==================================
            // 5. DOWNLOAD FROM OCI
            // ==================================

            GetObjectResponse ociResponse =
                    ociStorageService
                            .downloadFile(
                                    objectName
                            );


            // ==================================
            // 6. READ FILE CONTENT
            // ==================================

            byte[] fileBytes;


            try (InputStream inputStream =
                         ociResponse
                                 .getInputStream()) {

                fileBytes =
                        inputStream
                                .readAllBytes();
            }


            // ==================================
            // 7. ORIGINAL FILE NAME
            // ==================================

            String fileName =
                    leaveRequest
                            .getFileName();


            if (fileName == null
                    || fileName.isBlank()) {

                fileName =
                        "downloaded-file";
            }


            /*
             * Remove characters that could
             * break the response header.
             */
            String safeFileName =
                    fileName
                            .replace(
                                    "\"",
                                    ""
                            )
                            .replace(
                                    "\r",
                                    ""
                            )
                            .replace(
                                    "\n",
                                    ""
                            );


            // ==================================
            // 8. CONTENT TYPE
            // ==================================

            MediaType mediaType =
                    determineMediaType(

                            safeFileName,

                            ociResponse
                                    .getContentType()
                    );


            // ==================================
            // 9. RETURN AS DOWNLOAD
            // ==================================

            return ResponseEntity
                    .ok()

                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,

                            "attachment; filename=\""
                                    + safeFileName
                                    + "\""
                    )

                    .contentType(
                            mediaType
                    )

                    .contentLength(
                            fileBytes.length
                    )

                    .body(
                            fileBytes
                    );


        } catch (ResourceNotFoundException e) {

            throw e;

        } catch (ResponseStatusException e) {

            throw e;

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to download file: "
                            + e.getMessage(),
                    e
            );
        }
    }


    // ==========================================
    // GET AUTHENTICATED USER FROM DATABASE
    // ==========================================

    private User getAuthenticatedUser(
            OAuth2User oauthUser) {

        if (oauthUser == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User is not authenticated"
            );
        }


        String email =
                oauthUser
                        .getAttribute(
                                "email"
                        );


        if (email == null
                || email.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authenticated user email is missing"
            );
        }


        return userRepository
                .findByEmail(
                        email
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found: "
                                        + email
                        )
                );
    }


    // ==========================================
    // CHECK FILE OWNERSHIP
    // ==========================================

    private boolean isOwner(
            User currentUser,
            LeaveRequest leaveRequest) {

        if (currentUser == null
                || leaveRequest == null) {

            return false;
        }


        if (leaveRequest.getEmployee()
                == null) {

            return false;
        }


        String currentUserEmail =
                currentUser
                        .getEmail();


        String requestEmployeeEmail =
                leaveRequest
                        .getEmployee()
                        .getEmail();


        if (currentUserEmail == null
                || requestEmployeeEmail
                == null) {

            return false;
        }


        return currentUserEmail
                .equalsIgnoreCase(
                        requestEmployeeEmail
                );
    }


    // ==========================================
    // DETERMINE CONTENT TYPE
    // ==========================================

    private MediaType determineMediaType(
            String fileName,
            String ociContentType) {


        /*
         * Use OCI Content-Type first
         * if it is valid.
         */
        if (ociContentType != null
                && !ociContentType.isBlank()) {

            try {

                return MediaType
                        .parseMediaType(
                                ociContentType
                        );

            } catch (Exception ignored) {

                /*
                 * Fall back to file extension.
                 */
            }
        }


        String lowerCaseFileName =
                fileName
                        .toLowerCase();


        // PDF
        if (lowerCaseFileName
                .endsWith(".pdf")) {

            return MediaType
                    .APPLICATION_PDF;
        }


        // TXT
        if (lowerCaseFileName
                .endsWith(".txt")) {

            return new MediaType(
                    "text",
                    "plain",
                    StandardCharsets.UTF_8
            );
        }


        // Unknown file
        return MediaType
                .APPLICATION_OCTET_STREAM;
    }
}