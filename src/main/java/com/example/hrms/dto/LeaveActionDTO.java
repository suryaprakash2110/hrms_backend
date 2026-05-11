package com.example.hrms.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LeaveActionDTO {
    
    @NotNull(message = "Leave ID is required")
    private Long leaveId;
    
    @NotNull(message = "Action is required")
    private String action; // APPROVE or REJECT
    
    private String remarks;
}