package com.example.hrms.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hrms.dto.LeaveActionDTO;
import com.example.hrms.dto.LeaveRequestDTO;
import com.example.hrms.entity.Employee;
import com.example.hrms.entity.Leave;
import com.example.hrms.entity.LeaveStatus;
import com.example.hrms.entity.LeaveType;
import com.example.hrms.exception.ResourceNotFoundException;
import com.example.hrms.exception.UnauthorizedActionException;
import com.example.hrms.repository.EmployeeRepository;
import com.example.hrms.repository.LeaveRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class LeaveService {
    
    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;
    
    private static final Map<String, Integer> LEAVE_QUOTAS = Map.of(
        "CASUAL", 12,
        "SICK", 10,
        "ANNUAL", 15,
        "EMERGENCY", 3
    );
    
    public LeaveRequestDTO applyForLeave(LeaveRequestDTO leaveDTO) {
        log.info("Processing leave application for employee: {}", leaveDTO.getEmployeeId());
        
        Employee employee = employeeRepository.findById(leaveDTO.getEmployeeId())
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        
        if (leaveDTO.getStartDate().isAfter(leaveDTO.getEndDate())) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
        
        long leaveDays = ChronoUnit.DAYS.between(leaveDTO.getStartDate(), leaveDTO.getEndDate()) + 1;
        
        int currentYear = LocalDate.now().getYear();
        
        // FIXED: Pass the leaveType as String directly
        Long usedLeaves = leaveRepository.countApprovedLeavesByTypeAndYear(
            employee.getId(), leaveDTO.getLeaveType(), currentYear);
        
        int quota = LEAVE_QUOTAS.getOrDefault(leaveDTO.getLeaveType(), 5);
        if (usedLeaves + leaveDays > quota) {
            throw new IllegalArgumentException(
                String.format("Insufficient leave balance. Available: %d, Requested: %d", 
                    quota - usedLeaves, leaveDays));
        }
        
        List<Leave> overlappingLeaves = leaveRepository.findApprovedLeavesInDateRange(
            employee.getId(), leaveDTO.getStartDate(), leaveDTO.getEndDate());
        if (!overlappingLeaves.isEmpty()) {
            throw new IllegalArgumentException("Leave dates overlap with existing approved leaves");
        }
        
        Leave leave = new Leave();
        leave.setEmployee(employee);
        // Convert String to Enum for saving
        leave.setLeaveType(LeaveType.valueOf(leaveDTO.getLeaveType()));
        leave.setStartDate(leaveDTO.getStartDate());
        leave.setEndDate(leaveDTO.getEndDate());
        leave.setReason(leaveDTO.getReason());
        leave.setStatus(LeaveStatus.PENDING);
        
        Leave savedLeave = leaveRepository.save(leave);
        log.info("Leave application submitted with id: {}", savedLeave.getId());
        
        return convertToDTO(savedLeave);
    }
    
    @Transactional(readOnly = true)
    public List<LeaveRequestDTO> getPendingLeaves() {
        return leaveRepository.findByStatus(LeaveStatus.PENDING).stream()
            .map(this::convertToDTO)
            .toList();
    }
    
    public LeaveRequestDTO approveLeave(LeaveActionDTO actionDTO) {
        Leave leave = leaveRepository.findById(actionDTO.getLeaveId())
            .orElseThrow(() -> new ResourceNotFoundException("Leave not found"));
        
        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new UnauthorizedActionException("Leave request already " + leave.getStatus());
        }
        
        if ("APPROVE".equalsIgnoreCase(actionDTO.getAction())) {
            leave.setStatus(LeaveStatus.APPROVED);
        } else if ("REJECT".equalsIgnoreCase(actionDTO.getAction())) {
            leave.setStatus(LeaveStatus.REJECTED);
        } else {
            throw new IllegalArgumentException("Invalid action: " + actionDTO.getAction());
        }
        
        leave.setApprovedDate(LocalDateTime.now());
        
        Leave updatedLeave = leaveRepository.save(leave);
        return convertToDTO(updatedLeave);
    }
    
    @Transactional(readOnly = true)
    public Map<String, Object> getLeaveBalance(Long employeeId) {
        employeeRepository.findById(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        
        int currentYear = LocalDate.now().getYear();
        Map<String, Object> balance = new HashMap<>();
        
        for (Map.Entry<String, Integer> entry : LEAVE_QUOTAS.entrySet()) {
            Long used = leaveRepository.countApprovedLeavesByTypeAndYear(
                employeeId, entry.getKey(), currentYear);
            balance.put(entry.getKey() + "_QUOTA", entry.getValue());
            balance.put(entry.getKey() + "_USED", used);
            balance.put(entry.getKey() + "_AVAILABLE", entry.getValue() - used);
        }
        
        return balance;
    }
    
    private LeaveRequestDTO convertToDTO(Leave leave) {
        LeaveRequestDTO dto = new LeaveRequestDTO();
        dto.setId(leave.getId());
        dto.setEmployeeId(leave.getEmployee().getId());
        dto.setLeaveType(leave.getLeaveType().name());
        dto.setStartDate(leave.getStartDate());
        dto.setEndDate(leave.getEndDate());
        dto.setReason(leave.getReason());
        return dto;
    }
}