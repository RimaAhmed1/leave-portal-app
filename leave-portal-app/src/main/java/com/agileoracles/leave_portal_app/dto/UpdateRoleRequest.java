package com.agileoracles.leave_portal_app.dto;

import com.agileoracles.leave_portal_app.model.Role;

import jakarta.validation.constraints.NotNull;

public class UpdateRoleRequest {

    @NotNull
    private Role role;

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}