package com.agileoracles.leave_portal_app.controller;

import com.agileoracles.leave_portal_app.model.User;

import com.agileoracles.leave_portal_app.repository.UserRepository;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.security.oauth2.core.user.OAuth2User;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository
            userRepository;

    public AuthController(
            UserRepository userRepository) {

        this.userRepository =
                userRepository;
    }

    @GetMapping("/me")
    public Map<String, Object>
    currentUser(

            @AuthenticationPrincipal
            OAuth2User oauthUser) {

        if (oauthUser == null) {

            throw new IllegalArgumentException(
                    "User is not authenticated"
            );
        }

        String email =
                oauthUser
                        .getAttribute(
                                "email"
                        );

        User user =
                userRepository
                        .findByEmail(
                                email
                        )
                        .orElseThrow(
                                () ->
                                        new RuntimeException(
                                                "User not found"
                                        )
                        );

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "id",
                user.getId()
        );

        response.put(
                "name",
                user.getName()
        );

        response.put(
                "email",
                user.getEmail()
        );

        response.put(
                "department",
                user.getDepartment()
        );

        response.put(
                "role",
                user.getRole().name()
        );

        return response;
    }
}