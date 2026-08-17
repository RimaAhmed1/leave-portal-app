package com.agileoracles.leave_portal_app.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String home() {
        return "login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/employee")
    public String employeePage() {
        return "employee";
    }

    @GetMapping("/hr")
    public String hrPage() {
        return "hr";
    }

    @GetMapping("/admin")
    public String adminPage() {
        return "admin";
    }
}