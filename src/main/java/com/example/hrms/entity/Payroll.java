package com.example.hrms.entity;

import java.math.BigDecimal;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "payrolls")
@Data
public class Payroll extends BaseEntity {
    
    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;
    
    @Column(name = "salary_month")
    private Integer month;
    
    @Column(name = "salary_year")  // Changed from 'year' to 'salary_year'
    private Integer year;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal basicSalary;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal hra = BigDecimal.ZERO;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal da = BigDecimal.ZERO;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal ta = BigDecimal.ZERO;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal otherAllowances = BigDecimal.ZERO;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal totalEarnings;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal pfDeduction = BigDecimal.ZERO;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal professionalTax = BigDecimal.ZERO;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal leaveDeduction = BigDecimal.ZERO;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal totalDeductions;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal netSalary;
    
    private Integer attendanceDays;
    private Integer leaveTaken;
    
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;
}