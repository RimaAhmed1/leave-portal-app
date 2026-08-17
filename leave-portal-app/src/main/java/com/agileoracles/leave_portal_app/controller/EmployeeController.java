package com.agileoracles.leave_portal_app.controller;

import com.agileoracles.leave_portal_app.dto.LeaveRequestRequest;
import com.agileoracles.leave_portal_app.dto.LeaveRequestResponse;

import com.agileoracles.leave_portal_app.service.LeaveRequestService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.security.oauth2.core.user.OAuth2User;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    private final LeaveRequestService
            leaveRequestService;

    public EmployeeController(
            LeaveRequestService leaveRequestService) {

        this.leaveRequestService =
                leaveRequestService;
    }

    @PostMapping("/requests")
    public ResponseEntity<LeaveRequestResponse>
    createRequest(

            @AuthenticationPrincipal
            OAuth2User user,

            @Valid
            @RequestBody
            LeaveRequestRequest request) {

        String email =
                user.getAttribute(
                        "email"
                );

        var created =
                leaveRequestService
                        .createRequest(
                                email,
                                request.getType(),
                                request.getStartDate(),
                                request.getEndDate(),
                                request.getReason()
                        );

        return ResponseEntity.ok(
                new LeaveRequestResponse(
                        created
                )
        );
    }

    @GetMapping("/requests")
    public ResponseEntity<
            List<LeaveRequestResponse>>
    getMyRequests(

            @AuthenticationPrincipal
            OAuth2User user) {

        String email =
                user.getAttribute(
                        "email"
                );

        List<LeaveRequestResponse>
                response =

                leaveRequestService
                        .getEmployeeRequests(
                                email
                        )
                        .stream()
                        .map(
                                LeaveRequestResponse::new
                        )
                        .toList();

        return ResponseEntity.ok(
                response
        );
    }
}