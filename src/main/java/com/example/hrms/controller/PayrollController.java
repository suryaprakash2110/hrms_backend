package com.example.hrms.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.hrms.dto.PayrollDTO;
import com.example.hrms.dto.PayrollProcessDTO;
import com.example.hrms.service.PayrollService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
public class PayrollController {
    
    private final PayrollService payrollService;
    
    @PostMapping("/process")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    public ResponseEntity<String> processPayroll(@Valid @RequestBody PayrollProcessDTO processDTO) {
        payrollService.processPayroll(processDTO);
        return new ResponseEntity<>("Payroll processing initiated", HttpStatus.ACCEPTED);
    }
    
    @GetMapping("/monthly")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public ResponseEntity<List<PayrollDTO>> getMonthlyPayroll(@RequestParam Integer month,
                                                               @RequestParam Integer year) {
        return ResponseEntity.ok(payrollService.getPayrollByMonth(month, year));
    }
    
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER') or @securityService.isEmployeeOwner(#employeeId)")
    public ResponseEntity<PayrollDTO> getEmployeePayroll(@PathVariable Long employeeId,
                                                          @RequestParam Integer month,
                                                          @RequestParam Integer year) {
        return ResponseEntity.ok(payrollService.getEmployeePayroll(employeeId, month, year));
    }
    
    @PutMapping("/{payrollId}/payment-status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    public ResponseEntity<String> updatePaymentStatus(@PathVariable Long payrollId,
                                                       @RequestParam String status) {
        payrollService.updatePaymentStatus(payrollId, status);
        return ResponseEntity.ok("Payment status updated");
    }
}