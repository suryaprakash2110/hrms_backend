package com.example.hrms.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PayrollDTO {
    private Long id;
    
    @NotNull(message = "Employee ID is required")
    private Long employeeId;
    
    @NotNull(message = "Month is required")
    @Min(1)
    @Max(12)
    private Integer month;
    
    @NotNull(message = "Year is required")
    @Min(2020)
    private Integer year;
    
    private BigDecimal basicSalary;
    private BigDecimal hra;
    private BigDecimal da;
    private BigDecimal ta;
    private BigDecimal otherAllowances;
    private BigDecimal totalEarnings;
    private BigDecimal pfDeduction;
    private BigDecimal professionalTax;
    private BigDecimal leaveDeduction;
    private BigDecimal totalDeductions;
    private BigDecimal netSalary;
    private Integer attendanceDays;
    private Integer leaveTaken;
    private String paymentStatus;
}