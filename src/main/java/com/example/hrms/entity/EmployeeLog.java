package com.example.hrms.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "employee_logs")
@Data
public class EmployeeLog extends BaseEntity {
    
    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;
    
    private String actionType; // CREATE, UPDATE, DELETE, STATUS_CHANGE
    
    @Column(columnDefinition = "TEXT")
    private String oldData;
    
    @Column(columnDefinition = "TEXT")
    private String newData;
    
    private String changedBy;
}