package com.agileoracles.leave_portal_app.controller;

import com.agileoracles.leave_portal_app.dto.UpdateRoleRequest;

import com.agileoracles.leave_portal_app.exception.ResourceNotFoundException;

import com.agileoracles.leave_portal_app.model.LeaveStatus;
import com.agileoracles.leave_portal_app.model.User;

import com.agileoracles.leave_portal_app.repository.LeaveRequestRepository;
import com.agileoracles.leave_portal_app.repository.UserRepository;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository
            userRepository;

    private final LeaveRequestRepository
            leaveRequestRepository;

    public AdminController(
            UserRepository userRepository,
            LeaveRequestRepository leaveRequestRepository) {

        this.userRepository =
                userRepository;

        this.leaveRequestRepository =
                leaveRequestRepository;
    }

    @GetMapping("/users")
    public List<User> getAllUsers() {

        return userRepository
                .findAll();
    }

    @GetMapping("/users/{id}")
    public User getUser(
            @PathVariable Long id) {

        return userRepository
                .findById(id)
                .orElseThrow(
                        () ->
                                new ResourceNotFoundException(
                                        "User not found: "
                                                + id
                                )
                );
    }

    @PutMapping("/users/{id}/role")
    public User updateRole(

            @PathVariable Long id,

            @Valid
            @RequestBody
            UpdateRoleRequest request) {

        User user =
                userRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new ResourceNotFoundException(
                                                "User not found: "
                                                        + id
                                        )
                        );

        user.setRole(
                request.getRole()
        );

        return userRepository
                .save(user);
    }

    @GetMapping("/statistics")
    public Map<String, Long>
    statistics() {

        Map<String, Long> response =
                new LinkedHashMap<>();

        response.put(
                "users",
                userRepository.count()
        );

        response.put(
                "leaveRequests",
                leaveRequestRepository
                        .count()
        );

        response.put(
                "pending",
                leaveRequestRepository
                        .countByStatus(
                                LeaveStatus.PENDING
                        )
        );

        response.put(
                "approved",
                leaveRequestRepository
                        .countByStatus(
                                LeaveStatus.APPROVED
                        )
        );

        response.put(
                "rejected",
                leaveRequestRepository
                        .countByStatus(
                                LeaveStatus.REJECTED
                        )
        );

        return response;
    }
}