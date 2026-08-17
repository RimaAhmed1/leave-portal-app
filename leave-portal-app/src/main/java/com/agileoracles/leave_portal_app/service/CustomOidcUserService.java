package com.agileoracles.leave_portal_app.service;

import com.agileoracles.leave_portal_app.model.Role;
import com.agileoracles.leave_portal_app.model.User;
import com.agileoracles.leave_portal_app.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;

import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomOidcUserService
        extends OidcUserService {

    private final UserRepository userRepository;

    private final String adminEmail;


    public CustomOidcUserService(

            UserRepository userRepository,

            @Value("${app.admin-email:}")
            String adminEmail) {

        this.userRepository =
                userRepository;

        this.adminEmail =
                adminEmail;
    }


    @Override
    public OidcUser loadUser(
            OidcUserRequest userRequest)
            throws OAuth2AuthenticationException {

        /*
         * Get user information
         * from Google.
         */
        OidcUser oidcUser =
                super.loadUser(
                        userRequest
                );


        String email =
                oidcUser.getEmail();


        String name =
                oidcUser.getFullName();


        if (email == null
                || email.isBlank()) {

            throw new OAuth2AuthenticationException(
                    "Google account did not provide an email address"
            );
        }


        /*
         * Find existing application user
         * or create a new one.
         */
        User user =
                userRepository
                        .findByEmail(
                                email
                        )
                        .orElseGet(() -> {

                            User newUser =
                                    new User();

                            newUser.setEmail(
                                    email
                            );

                            newUser.setName(
                                    name != null
                                            && !name.isBlank()
                                            ? name
                                            : email
                            );


                            /*
                             * Configured admin account.
                             */
                            if (isAdminEmail(
                                    email
                            )) {

                                newUser.setRole(
                                        Role.ADMIN
                                );

                            } else {

                                newUser.setRole(
                                        Role.EMPLOYEE
                                );
                            }


                            return userRepository
                                    .save(
                                            newUser
                                    );
                        });


        /*
         * Make sure configured admin
         * always has ADMIN role.
         */
        if (isAdminEmail(
                email
        )
                && user.getRole()
                != Role.ADMIN) {

            user.setRole(
                    Role.ADMIN
            );

            user =
                    userRepository
                            .save(
                                    user
                            );
        }


        /*
         * Update name from Google.
         */
        if (name != null
                && !name.isBlank()
                && !name.equals(
                user.getName()
        )) {

            user.setName(
                    name
            );

            user =
                    userRepository
                            .save(
                                    user
                            );
        }


        /*
         * Copy Google's authorities.
         */
        List<GrantedAuthority> authorities =
                new ArrayList<>(
                        oidcUser
                                .getAuthorities()
                );


        /*
         * Add our application role.
         *
         * ADMIN -> ROLE_ADMIN
         * HR -> ROLE_HR
         * EMPLOYEE -> ROLE_EMPLOYEE
         */
        authorities.add(
                new SimpleGrantedAuthority(
                        "ROLE_"
                                + user
                                .getRole()
                                .name()
                )
        );


        /*
         * Return an OIDC user with
         * Google information + our role.
         */
        return new DefaultOidcUser(

                authorities,

                oidcUser.getIdToken(),

                oidcUser.getUserInfo(),

                "email"
        );
    }


    private boolean isAdminEmail(
            String email) {

        return adminEmail != null
                && !adminEmail.isBlank()
                && adminEmail
                .equalsIgnoreCase(
                        email
                );
    }
}