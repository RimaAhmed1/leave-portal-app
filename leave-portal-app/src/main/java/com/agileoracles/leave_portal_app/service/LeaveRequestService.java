package com.agileoracles.leave_portal_app.service;

import com.agileoracles.leave_portal_app.exception.ResourceNotFoundException;

import com.agileoracles.leave_portal_app.model.LeaveRequest;
import com.agileoracles.leave_portal_app.model.LeaveStatus;
import com.agileoracles.leave_portal_app.model.LeaveType;
import com.agileoracles.leave_portal_app.model.User;

import com.agileoracles.leave_portal_app.repository.LeaveRequestRepository;
import com.agileoracles.leave_portal_app.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.List;
import java.util.Optional;

@Service
public class LeaveRequestService {


    private final LeaveRequestRepository
            leaveRequestRepository;


    private final UserRepository
            userRepository;


    public LeaveRequestService(

            LeaveRequestRepository
                    leaveRequestRepository,

            UserRepository
                    userRepository) {

        this.leaveRequestRepository =
                leaveRequestRepository;

        this.userRepository =
                userRepository;
    }


    // ==========================================
    // CREATE MANUAL REQUEST
    // ==========================================

    @Transactional
    public LeaveRequest createRequest(

            String email,

            LeaveType type,

            LocalDate startDate,

            LocalDate endDate,

            String reason) {


        User employee =
                getUserByEmail(
                        email
                );


        validateDates(
                startDate,
                endDate
        );


        if (type == null) {

            throw new IllegalArgumentException(
                    "Leave type is required"
            );
        }


        LeaveRequest request =
                new LeaveRequest();


        request.setEmployee(
                employee
        );


        request.setEmployeeName(
                employee.getName()
        );


        request.setType(
                type
        );


        request.setCategory(
                toDisplayCategory(
                        type
                )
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


        request.setCreatedAt(
                LocalDateTime.now()
        );


        return leaveRequestRepository
                .save(
                        request
                );
    }


    // ==========================================
    // EMPLOYEE REQUESTS
    // ==========================================

    @Transactional(readOnly = true)
    public List<LeaveRequest>
    getEmployeeRequests(
            String email) {


        User employee =
                getUserByEmail(
                        email
                );


        return leaveRequestRepository
                .findByEmployeeOrderByCreatedAtDesc(
                        employee
                );
    }


    // ==========================================
    // ALL REQUESTS
    // HR + ADMIN
    // ==========================================

    @Transactional(readOnly = true)
    public List<LeaveRequest>
    getAllRequests() {

        return leaveRequestRepository
                .findAllByOrderByCreatedAtDesc();
    }


    // ==========================================
    // PENDING REQUESTS
    // ==========================================

    @Transactional(readOnly = true)
    public List<LeaveRequest>
    getPendingRequests() {

        return leaveRequestRepository
                .findByStatusOrderByCreatedAtDesc(
                        LeaveStatus.PENDING
                );
    }


    // ==========================================
    // GET ONE
    // ==========================================

    @Transactional(readOnly = true)
    public Optional<LeaveRequest>
    getRequestById(
            Long id) {

        return leaveRequestRepository
                .findById(
                        id
                );
    }


    // ==========================================
    // UPDATE STATUS
    // ==========================================

    @Transactional
    public LeaveRequest updateStatus(

            Long requestId,

            LeaveStatus status,

            String reviewerName) {


        LeaveRequest request =
                leaveRequestRepository
                        .findById(
                                requestId
                        )
                        .orElseThrow(
                                () ->
                                        new ResourceNotFoundException(
                                                "Leave request not found: "
                                                        + requestId
                                        )
                        );


        request.setStatus(
                status
        );


        request.setReviewedBy(
                reviewerName
        );


        request.setReviewedAt(
                LocalDateTime.now()
        );


        return leaveRequestRepository
                .save(
                        request
                );
    }


    // ==========================================
    // APPROVE
    // ==========================================

    @Transactional
    public LeaveRequest approveLeave(

            Long requestId,

            String reviewerName) {


        return updateStatus(

                requestId,

                LeaveStatus.APPROVED,

                reviewerName
        );
    }


    // ==========================================
    // REJECT
    // ==========================================

    @Transactional
    public LeaveRequest rejectLeave(

            Long requestId,

            String reviewerName) {


        return updateStatus(

                requestId,

                LeaveStatus.REJECTED,

                reviewerName
        );
    }


    // ==========================================
    // DELETE
    // ==========================================

    @Transactional
    public void deleteLeave(Long id) {

        if (!leaveRequestRepository.existsById(id)) {
            throw new ResourceNotFoundException("Leave request not found: " + id);
        }

        leaveRequestRepository.deleteById(id);
    }


    // ==========================================
    // FIND USER
    // ==========================================

    private User getUserByEmail(
            String email) {


        if (email == null
                || email.isBlank()) {


            throw new IllegalArgumentException(

                    "Authenticated user email is missing"
            );
        }


        return userRepository
                .findByEmail(
                        email
                )
                .orElseThrow(
                        () ->
                                new ResourceNotFoundException(

                                        "User not found: "
                                                + email
                                )
                );
    }


    // ==========================================
    // DATE VALIDATION
    // ==========================================

    private void validateDates(

            LocalDate startDate,

            LocalDate endDate) {


        if (startDate == null
                || endDate == null) {


            throw new IllegalArgumentException(

                    "Start date and end date are required"
            );
        }


        if (startDate.isAfter(
                endDate
        )) {


            throw new IllegalArgumentException(

                    "Start date cannot be after end date"
            );
        }
    }


    // ==========================================
    // DISPLAY CATEGORY
    // ==========================================

    private String toDisplayCategory(
            LeaveType type) {


        return switch (type) {

            case SICK -> "Sick Leave";


            case ANNUAL -> "Annual Leave";


            case EMERGENCY -> "Emergency Leave";


            case MATERNITY -> "Maternity Leave";


            case UNPAID -> "Unpaid Leave";


            case OTHER -> "Other";
        };
    }
}