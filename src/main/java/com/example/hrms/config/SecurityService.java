package com.example.hrms.config;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.hrms.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SecurityService {
    
    private final EmployeeRepository employeeRepository;
    
    public boolean isEmployeeOwner(Long employeeId) {
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        return employeeRepository.findByEmail(currentUserEmail)
            .map(employee -> employee.getId().equals(employeeId))
            .orElse(false);
    }
}