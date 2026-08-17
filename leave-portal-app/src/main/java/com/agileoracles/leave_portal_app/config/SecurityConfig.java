package com.agileoracles.leave_portal_app.config;

import com.agileoracles.leave_portal_app.model.User;

import com.agileoracles.leave_portal_app.repository.UserRepository;

import com.agileoracles.leave_portal_app.service.CustomOidcUserService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.security.web.SecurityFilterChain;


@Configuration
public class SecurityConfig {


    private final CustomOidcUserService
            customOidcUserService;


    private final UserRepository
            userRepository;


    public SecurityConfig(

            CustomOidcUserService
                    customOidcUserService,

            UserRepository
                    userRepository) {


        this.customOidcUserService =
                customOidcUserService;


        this.userRepository =
                userRepository;
    }


    @Bean
    public SecurityFilterChain
    securityFilterChain(

            HttpSecurity http)

            throws Exception {


        http


                // ==========================================
                // AUTHORIZATION
                // ==========================================

                .authorizeHttpRequests(

                        auth -> auth


                                // ==========================================
                                // PUBLIC
                                // ==========================================

                                .requestMatchers(

                                        "/",

                                        "/login",

                                        "/css/**",

                                        "/js/**",

                                        "/images/**",

                                        "/favicon.ico",

                                        "/error",

                                        "/oauth2/authorization/**",

                                        "/login/oauth2/code/**"

                                )

                                .permitAll()


                                // ==========================================
                                // AUTH USER API
                                // ==========================================

                                .requestMatchers(

                                        "/api/auth/**",
                                        "/api/files/**"

                                )

                                .authenticated()


                                // ==========================================
                                // EMPLOYEE
                                // ==========================================

                                .requestMatchers(

                                        "/employee",

                                        "/employee/**",

                                        "/api/employee/**"

                                )

                                .hasAnyRole(

                                        "EMPLOYEE",

                                        "HR",

                                        "ADMIN"

                                )


                                // ==========================================
                                // UPLOAD
                                // ==========================================

                                .requestMatchers(

                                        "/api/leaves/upload"

                                )

                                .hasAnyRole(

                                        "EMPLOYEE",

                                        "HR",

                                        "ADMIN"

                                )


                                // ==========================================
                                // HR
                                // ==========================================

                                .requestMatchers(

                                        "/hr",

                                        "/hr/**"

                                )

                                .hasAnyRole(

                                        "HR",

                                        "ADMIN"

                                )


                                // ==========================================
                                // LEAVE MANAGEMENT
                                // ==========================================

                                .requestMatchers(

                                        "/api/leaves/**"

                                )

                                .hasAnyRole(

                                        "HR",

                                        "ADMIN"

                                )


                                // ==========================================
                                // ADMIN
                                // ==========================================

                                .requestMatchers(

                                        "/admin",

                                        "/admin/**",

                                        "/api/admin/**"

                                )

                                .hasRole(

                                        "ADMIN"

                                )


                                // ==========================================
                                // EVERYTHING ELSE
                                // ==========================================

                                .anyRequest()

                                .authenticated()

                )


                // ==========================================
                // GOOGLE OAUTH2 / OIDC LOGIN
                // ==========================================

                .oauth2Login(

                        oauth -> oauth


                                .loginPage(

                                        "/login"

                                )


                                /*
                                 * IMPORTANT:
                                 *
                                 * Google uses OpenID Connect
                                 * because we request "openid".
                                 *
                                 * Therefore use oidcUserService,
                                 * NOT userService.
                                 */

                                .userInfoEndpoint(

                                        userInfo ->

                                                userInfo
                                                        .oidcUserService(
                                                                customOidcUserService
                                                        )

                                )


                                // ==========================================
                                // SUCCESS
                                // ==========================================

                                .successHandler(

                                        (
                                                request,

                                                response,

                                                authentication

                                        ) -> {


                                            OidcUser oidcUser =
                                                    (OidcUser)
                                                            authentication
                                                                    .getPrincipal();


                                            String email =
                                                    oidcUser
                                                            .getEmail();


                                            if (email == null
                                                    || email.isBlank()) {


                                                response
                                                        .sendRedirect(

                                                                "/login?error"

                                                        );


                                                return;
                                            }


                                            /*
                                             * Find our application user.
                                             */
                                            User user =
                                                    userRepository

                                                            .findByEmail(
                                                                    email
                                                            )

                                                            .orElseThrow(
                                                                    () ->
                                                                            new RuntimeException(

                                                                                    "Authenticated user not found: "
                                                                                            + email

                                                                            )
                                                            );


                                            /*
                                             * Redirect based on database role.
                                             */
                                            switch (
                                                    user.getRole()
                                            ) {


                                                case ADMIN ->

                                                        response
                                                                .sendRedirect(

                                                                        "/admin"

                                                                );


                                                case HR ->

                                                        response
                                                                .sendRedirect(

                                                                        "/hr"

                                                                );


                                                case EMPLOYEE ->

                                                        response
                                                                .sendRedirect(

                                                                        "/employee"

                                                                );
                                            }

                                        }

                                )


                                // ==========================================
                                // FAILURE
                                // ==========================================

                                .failureHandler(

                                        (
                                                request,

                                                response,

                                                exception

                                        ) -> {


                                            exception
                                                    .printStackTrace();


                                            response
                                                    .sendRedirect(

                                                            "/login?error"

                                                    );
                                        }

                                )

                )


                // ==========================================
                // LOGOUT
                // ==========================================

                .logout(

                        logout -> logout


                                .logoutUrl(

                                        "/logout"

                                )


                                .logoutSuccessUrl(

                                        "/login?logout"

                                )


                                .invalidateHttpSession(

                                        true

                                )


                                .clearAuthentication(

                                        true

                                )


                                .deleteCookies(

                                        "JSESSIONID"

                                )


                                .permitAll()

                );


        return http.build();
    }
}