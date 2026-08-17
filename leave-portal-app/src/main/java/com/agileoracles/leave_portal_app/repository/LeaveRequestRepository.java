package com.agileoracles.leave_portal_app.repository;

import com.agileoracles.leave_portal_app.model.LeaveRequest;
import com.agileoracles.leave_portal_app.model.LeaveStatus;
import com.agileoracles.leave_portal_app.model.User;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeaveRequestRepository
        extends JpaRepository<LeaveRequest, Long> {


    // ==========================================
    // EMPLOYEE REQUESTS
    // ==========================================

    @EntityGraph(attributePaths = "employee")
    List<LeaveRequest>
    findByEmployeeOrderByCreatedAtDesc(
            User employee
    );


    // ==========================================
    // ALL REQUESTS - HR / ADMIN
    // ==========================================

    @EntityGraph(attributePaths = "employee")
    List<LeaveRequest>
    findAllByOrderByCreatedAtDesc();


    // ==========================================
    // PENDING REQUESTS
    // ==========================================

    @EntityGraph(attributePaths = "employee")
    List<LeaveRequest>
    findByStatusOrderByCreatedAtDesc(
            LeaveStatus status
    );


    // ==========================================
    // GET ONE REQUEST
    // ==========================================

    @Override
    @EntityGraph(attributePaths = "employee")
    Optional<LeaveRequest> findById(Long id);

    @EntityGraph(attributePaths = "employee")
    Optional<LeaveRequest> findByObjectName(String objectName);


    // ==========================================
    // STATISTICS
    // ==========================================

    long countByStatus(
            LeaveStatus status
    );
}