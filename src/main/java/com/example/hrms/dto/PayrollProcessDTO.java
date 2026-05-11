package com.example.hrms.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PayrollProcessDTO {
    
    @NotNull(message = "Month is required")
    @Min(1)
    @Max(12)
    private Integer month;
    
    @NotNull(message = "Year is required")
    @Min(2020)
    private Integer year;
    
    private Long departmentId;
}