package com.agileoracles.leave_portal_app.service;

import com.agileoracles.leave_portal_app.dto.OCIUploadResponse;
import com.agileoracles.leave_portal_app.exception.OCIUploadException;

import com.oracle.bmc.objectstorage.ObjectStorage;

import com.oracle.bmc.objectstorage.model.ObjectSummary;

import com.oracle.bmc.objectstorage.requests.GetObjectRequest;
import com.oracle.bmc.objectstorage.requests.ListObjectsRequest;
import com.oracle.bmc.objectstorage.requests.PutObjectRequest;

import com.oracle.bmc.objectstorage.responses.GetObjectResponse;
import com.oracle.bmc.objectstorage.responses.ListObjectsResponse;
import com.oracle.bmc.objectstorage.responses.PutObjectResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
public class OCIStorageService {

    private final ObjectStorage objectStorage;

    @Value("${oci.namespace}")
    private String namespace;

    @Value("${oci.bucket-name}")
    private String bucketName;

    @Value("${oci.region}")
    private String region;

    @Value("${oci.object-prefix}")
    private String objectPrefix;


    public OCIStorageService(
            ObjectStorage objectStorage) {

        this.objectStorage =
                objectStorage;
    }


    // ==========================================
    // UPLOAD FILE
    // ==========================================

    public OCIUploadResponse uploadFile(
            MultipartFile file) {

        try {

            String originalName =
                    file.getOriginalFilename();

            if (originalName == null
                    || originalName.isBlank()) {

                throw new OCIUploadException(
                        "File name is missing"
                );
            }


            String safeName =
                    originalName.replaceAll(
                            "[^a-zA-Z0-9._-]",
                            "_"
                    );


            String objectName =
                    objectPrefix
                            + UUID.randomUUID()
                            + "_"
                            + safeName;


            PutObjectRequest request =
                    PutObjectRequest
                            .builder()

                            .namespaceName(
                                    namespace
                            )

                            .bucketName(
                                    bucketName
                            )

                            .objectName(
                                    objectName
                            )

                            .contentLength(
                                    file.getSize()
                            )

                            .putObjectBody(
                                    file.getInputStream()
                            )

                            .build();


            PutObjectResponse response =
                    objectStorage
                            .putObject(
                                    request
                            );


            String objectId =
                    response.getETag();


            String fileUrl =
                    "oci://"
                            + bucketName
                            + "/"
                            + objectName;


            return new OCIUploadResponse(
                    objectName,
                    objectId,
                    fileUrl,
                    bucketName
            );


        } catch (OCIUploadException e) {

            throw e;

        } catch (Exception e) {

            throw new OCIUploadException(
                    "Failed to upload file to OCI Object Storage",
                    e
            );
        }
    }


    // ==========================================
    // LIST FILES
    // ==========================================

    public List<ObjectSummary> listObjects() {

        try {

            ListObjectsRequest request =
                    ListObjectsRequest
                            .builder()

                            .namespaceName(
                                    namespace
                            )

                            .bucketName(
                                    bucketName
                            )

                            .prefix(
                                    objectPrefix
                            )

                            .fields(
                                    "name,size,timeCreated,etag"
                            )

                            .build();


            ListObjectsResponse response =
                    objectStorage
                            .listObjects(
                                    request
                            );


            return response
                    .getListObjects()
                    .getObjects();


        } catch (Exception e) {

            throw new OCIUploadException(
                    "Failed to list files from OCI Object Storage",
                    e
            );
        }
    }


    // ==========================================
    // DOWNLOAD FILE
    // ==========================================

    public GetObjectResponse downloadFile(
            String objectName) {

        try {

            if (objectName == null
                    || objectName.isBlank()) {

                throw new OCIUploadException(
                        "OCI object name is missing"
                );
            }


            /*
             * Security / isolation check:
             * Rima's application should only download
             * objects that belong to Rima's prefix.
             */
            if (!objectName.startsWith(
                    objectPrefix)) {

                throw new OCIUploadException(
                        "Access to this object is not allowed"
                );
            }


            GetObjectRequest request =
                    GetObjectRequest
                            .builder()

                            .namespaceName(
                                    namespace
                            )

                            .bucketName(
                                    bucketName
                            )

                            .objectName(
                                    objectName
                            )

                            .build();


            return objectStorage
                    .getObject(
                            request
                    );


        } catch (OCIUploadException e) {

            throw e;

        } catch (Exception e) {

            throw new OCIUploadException(
                    "Failed to download file from OCI Object Storage",
                    e
            );
        }
    }
}