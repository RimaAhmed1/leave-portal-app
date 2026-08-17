package com.agileoracles.leave_portal_app.controller;

import com.agileoracles.leave_portal_app.dto.LeaveUploadResponse;
import com.agileoracles.leave_portal_app.dto.OCIUploadResponse;

import com.agileoracles.leave_portal_app.model.LeaveRequest;
import com.agileoracles.leave_portal_app.model.LeaveStatus;
import com.agileoracles.leave_portal_app.model.LeaveType;
import com.agileoracles.leave_portal_app.model.User;

import com.agileoracles.leave_portal_app.repository.LeaveRequestRepository;
import com.agileoracles.leave_portal_app.repository.UserRepository;

import com.agileoracles.leave_portal_app.service.FileTextExtractionService;
import com.agileoracles.leave_portal_app.service.GeminiService;
import com.agileoracles.leave_portal_app.service.LeaveCategorizationService;
import com.agileoracles.leave_portal_app.service.OCIStorageService;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.security.oauth2.core.user.OAuth2User;

import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/leaves")
public class LeaveUploadController {

    private final FileTextExtractionService
            fileTextExtractionService;

    private final GeminiService
            geminiService;

    private final LeaveCategorizationService
            categorizationService;

    private final OCIStorageService
            ociStorageService;

    private final LeaveRequestRepository
            repository;

    private final UserRepository
            userRepository;

    public LeaveUploadController(
            FileTextExtractionService fileTextExtractionService,
            GeminiService geminiService,
            LeaveCategorizationService categorizationService,
            OCIStorageService ociStorageService,
            LeaveRequestRepository repository,
            UserRepository userRepository) {

        this.fileTextExtractionService =
                fileTextExtractionService;

        this.geminiService =
                geminiService;

        this.categorizationService =
                categorizationService;

        this.ociStorageService =
                ociStorageService;

        this.repository =
                repository;

        this.userRepository =
                userRepository;
    }

    private boolean isValidFile(
            MultipartFile file) {

        if (file == null
                || file.isEmpty()) {

            return false;
        }

        String name =
                file.getOriginalFilename();

        if (name == null) {
            return false;
        }

        String lowerCaseName =
                name.toLowerCase();

        return lowerCaseName.endsWith(
                ".txt"
        )
                || lowerCaseName.endsWith(
                ".pdf"
        );
    }

    private LeaveType convertLeaveType(
            String value) {

        if (value == null) {
            return LeaveType.OTHER;
        }

        return switch (
                value
                        .toLowerCase()
                        .trim()) {

            case "annual leave",
                 "annual" ->
                    LeaveType.ANNUAL;

            case "sick leave",
                 "sick" ->
                    LeaveType.SICK;

            case "emergency leave",
                 "emergency" ->
                    LeaveType.EMERGENCY;

            case "maternity leave",
                 "maternity" ->
                    LeaveType.MATERNITY;

            case "unpaid leave",
                 "unpaid" ->
                    LeaveType.UNPAID;

            default ->
                    LeaveType.OTHER;
        };
    }

    private LocalDate parseDate(
            String value) {

        if (value == null
                || value.isBlank()
                || value.equalsIgnoreCase(
                "Not available"
        )) {

            return null;
        }

        try {

            return LocalDate.parse(
                    value.trim()
            );

        } catch (Exception e) {

            return null;
        }
    }

    @PostMapping("/upload")
    public ResponseEntity<LeaveUploadResponse>
    uploadLeave(

            @RequestParam("file")
            MultipartFile file,

            Authentication authentication)
            throws Exception {

        /*
         * 1. Validate
         */
        if (!isValidFile(file)) {

            throw new IllegalArgumentException(
                    "Unsupported file type. Only .txt and .pdf files are allowed."
            );
        }

        /*
         * 2. Authenticated user
         */
        if (authentication == null
                || authentication.getPrincipal()
                == null) {

            throw new IllegalArgumentException(
                    "User is not authenticated"
            );
        }

        OAuth2User oauthUser =
                (OAuth2User)
                        authentication
                                .getPrincipal();

        String email =
                oauthUser.getAttribute(
                        "email"
                );

        if (email == null
                || email.isBlank()) {

            throw new IllegalArgumentException(
                    "Authenticated user email not found"
            );
        }

        /*
         * 3. Find User
         */
        User employee =
                userRepository
                        .findByEmail(
                                email
                        )
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Authenticated user not found"
                                        )
                        );

        /*
         * 4. Extract text
         */
        String content =
                fileTextExtractionService
                        .extractText(
                                file
                        );

        if (content == null
                || content.isBlank()) {

            throw new IllegalArgumentException(
                    "Could not extract text from the uploaded document"
            );
        }

        String category;

        String leaveTypeString;

        String matchedKeyword;

        String reason;

        String employeeName;

        String startDateString;

        String endDateString;

        /*
         * 5. Try Gemini.
         * If Gemini fails, use keyword rules.
         */
        try {

            GeminiService.GeminiResult aiResult =
                    geminiService
                            .analyzeLeave(
                                    content
                            );

            category =
                    aiResult.category();

            leaveTypeString =
                    aiResult.leaveType();

            matchedKeyword =
                    aiResult.keyword();

            reason =
                    aiResult.reason();

            employeeName =
                    aiResult.employeeName();

            startDateString =
                    aiResult.startDate();

            endDateString =
                    aiResult.endDate();

        } catch (Exception e) {

            category =
                    categorizationService
                            .categorize(
                                    content
                            );

            leaveTypeString =
                    category;

            matchedKeyword =
                    categorizationService
                            .findKeyword(
                                    content
                            );

            reason =
                    "Categorized using keyword-based business rules";

            employeeName =
                    employee.getName();

            startDateString =
                    null;

            endDateString =
                    null;
        }

        /*
         * Avoid bad Gemini category values
         */
        if (category == null
                || category.isBlank()
                || category.equalsIgnoreCase(
                "Not available"
        )) {

            category =
                    categorizationService
                            .categorize(
                                    content
                            );
        }

        if (matchedKeyword == null
                || matchedKeyword.isBlank()
                || matchedKeyword.equalsIgnoreCase(
                "Not available"
        )) {

            matchedKeyword =
                    categorizationService
                            .findKeyword(
                                    content
                            );
        }

        /*
         * 6. LeaveType
         */
        LeaveType leaveType =
                convertLeaveType(
                        leaveTypeString
                );

        /*
         * 7. Dates
         */
        LocalDate startDate =
                parseDate(
                        startDateString
                );

        LocalDate endDate =
                parseDate(
                        endDateString
                );

        /*
         * 8. Upload original file to OCI
         */
        OCIUploadResponse uploadResponse =
                ociStorageService
                        .uploadFile(
                                file
                        );

        /*
         * 9. Create LeaveRequest
         */
        LeaveRequest request =
                new LeaveRequest();

        request.setEmployee(
                employee
        );

        request.setEmployeeName(
                employeeName != null
                        && !employeeName.isBlank()
                        && !employeeName
                        .equalsIgnoreCase(
                                "Not available"
                        )
                        ? employeeName
                        : employee.getName()
        );

        request.setType(
                leaveType
        );

        request.setStartDate(
                startDate
        );

        request.setEndDate(
                endDate
        );

        request.setReason(
                reason
        );

        request.setStatus(
                LeaveStatus.PENDING
        );

        request.setCategory(
                category
        );

        request.setKeyword(
                matchedKeyword
        );

        request.setFileName(
                file.getOriginalFilename()
        );

        request.setFileUrl(
                uploadResponse.getFileUrl()
        );
        request.setBucketName(
                uploadResponse.getBucketName()
        );

        request.setObjectName(
                uploadResponse.getObjectName()
        );

        request.setObjectId(
                uploadResponse.getObjectId()
        );

        request.setUploadTimestamp(
                LocalDateTime.now()
        );

        request.setCreatedAt(
                LocalDateTime.now()
        );

        repository.save(
                request
        );

        /*
         * 10. API response
         */
        LeaveUploadResponse response =
                new LeaveUploadResponse(
                        email,
                        file.getOriginalFilename(),
                        category,
                        matchedKeyword,
                        reason,
                        request.getUploadTimestamp(),
                        uploadResponse.getObjectName(),
                        uploadResponse.getObjectId()
                );

        return ResponseEntity.ok(
                response
        );
    }
}