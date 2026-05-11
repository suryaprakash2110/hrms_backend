package com.example.hrms.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.hrms.entity.Leave;
import com.example.hrms.entity.LeaveStatus;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {
    
    List<Leave> findByEmployeeId(Long employeeId);
    
    List<Leave> findByEmployeeIdAndStatus(Long employeeId, LeaveStatus status);
    
    List<Leave> findByStatus(LeaveStatus status);
    
    @Query("SELECT l FROM Leave l WHERE l.employee.id = :employeeId " +
           "AND l.status = 'APPROVED' " +
           "AND l.startDate <= :endDate " +
           "AND l.endDate >= :startDate")
    List<Leave> findApprovedLeavesInDateRange(@Param("employeeId") Long employeeId,
                                               @Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate);
    
    @Query("SELECT COUNT(l) FROM Leave l WHERE l.employee.id = :employeeId " +
           "AND l.status = 'APPROVED' " +
           "AND l.leaveType = :leaveType " +
           "AND EXTRACT(YEAR FROM l.startDate) = :year")
    Long countApprovedLeavesByTypeAndYear(@Param("employeeId") Long employeeId,
                                           @Param("leaveType") String leaveType,
                                           @Param("year") Integer year);
}