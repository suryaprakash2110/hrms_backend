package com.example.hrms.dto;


import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AttendanceDTO {
    private Long id;
    
    @NotNull(message = "Employee ID is required")
    private Long employeeId;
    
    @NotNull(message = "Date is required")
    private LocalDate date;
    
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private String status;
    private String remarks;
}

