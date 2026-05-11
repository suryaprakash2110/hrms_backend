package com.example.hrms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.hrms.entity.Payroll;
import com.example.hrms.entity.PaymentStatus;

@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Long> {
    
    @Query("SELECT p FROM Payroll p WHERE p.employee.id = :employeeId AND p.month = :month AND p.year = :year")
    Optional<Payroll> findByEmployeeIdAndMonthAndYear(@Param("employeeId") Long employeeId, 
                                                       @Param("month") Integer month, 
                                                       @Param("year") Integer year);
    
    @Query("SELECT p FROM Payroll p WHERE p.month = :month AND p.year = :year")
    List<Payroll> findByMonthAndYear(@Param("month") Integer month, @Param("year") Integer year);
    
    List<Payroll> findByEmployeeIdAndPaymentStatus(Long employeeId, PaymentStatus status);
}