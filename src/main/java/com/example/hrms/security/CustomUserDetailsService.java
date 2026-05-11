package com.example.hrms.security;

import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.hrms.entity.Employee;
import com.example.hrms.entity.Role;
import com.example.hrms.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;

@Service
@Primary  // Add this annotation
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    
    private final EmployeeRepository employeeRepository;
    
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Employee employee = employeeRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
        
        String[] roles = employee.getRoles().stream()
            .map(Role::getName)
            .map(role -> "ROLE_" + role)
            .toArray(String[]::new);
        
        return User.builder()
            .username(employee.getEmail())
            .password("") // In production, store encoded password
            .authorities(roles)
            .build();
    }
}