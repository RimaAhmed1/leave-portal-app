package com.agileoracles.leave_portal_app.controller;

import com.agileoracles.leave_portal_app.dto.LeaveRequestResponse;

import com.agileoracles.leave_portal_app.exception.ResourceNotFoundException;

import com.agileoracles.leave_portal_app.model.LeaveRequest;

import com.agileoracles.leave_portal_app.service.LeaveRequestService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveRequestController {


    private final LeaveRequestService
            leaveRequestService;


    public LeaveRequestController(
            LeaveRequestService leaveRequestService) {

        this.leaveRequestService =
                leaveRequestService;
    }


    // ==========================================
    // HR / ADMIN - GET ALL REQUESTS
    // ==========================================

    @GetMapping
    public List<LeaveRequestResponse>
    getAllLeaves() {


        return leaveRequestService
                .getAllRequests()
                .stream()

                .map(
                        LeaveRequestResponse::new
                )

                .toList();
    }


    // ==========================================
    // HR - GET PENDING
    // ==========================================

    @GetMapping("/pending")
    public List<LeaveRequestResponse>
    getPendingLeaves() {


        return leaveRequestService
                .getPendingRequests()
                .stream()

                .map(
                        LeaveRequestResponse::new
                )

                .toList();
    }


    // ==========================================
    // GET ONE
    // ==========================================

    @GetMapping("/{id}")
    public LeaveRequestResponse
    getLeave(
            @PathVariable Long id) {


        LeaveRequest request =
                leaveRequestService
                        .getRequestById(
                                id
                        )
                        .orElseThrow(
                                () ->
                                        new ResourceNotFoundException(

                                                "Leave request not found: "
                                                        + id
                                        )
                        );


        return new LeaveRequestResponse(
                request
        );
    }


    // ==========================================
    // APPROVE
    // ==========================================

    @PutMapping("/{id}/approve")
    public LeaveRequestResponse
    approveLeave(

            @PathVariable Long id,

            @AuthenticationPrincipal
            OidcUser user) {


        String reviewerName =
                user.getFullName();


        if (reviewerName == null
                || reviewerName.isBlank()) {

            reviewerName =
                    user.getEmail();
        }


        LeaveRequest request =
                leaveRequestService
                        .approveLeave(

                                id,

                                reviewerName
                        );


        return new LeaveRequestResponse(
                request
        );
    }


    // ==========================================
    // REJECT
    // ==========================================

    @PutMapping("/{id}/reject")
    public LeaveRequestResponse
    rejectLeave(

            @PathVariable Long id,

            @AuthenticationPrincipal
            OidcUser user) {


        String reviewerName =
                user.getFullName();


        if (reviewerName == null
                || reviewerName.isBlank()) {

            reviewerName =
                    user.getEmail();
        }


        LeaveRequest request =
                leaveRequestService
                        .rejectLeave(

                                id,

                                reviewerName
                        );


        return new LeaveRequestResponse(
                request
        );
    }


    // ==========================================
    // DELETE
    // ==========================================

    @DeleteMapping("/{id}")
    public String deleteLeave(
            @PathVariable Long id) {


        leaveRequestService
                .deleteLeave(
                        id
                );


        return "Leave request deleted successfully";
    }
}