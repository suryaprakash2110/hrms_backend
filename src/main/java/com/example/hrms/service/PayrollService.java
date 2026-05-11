package com.example.hrms.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hrms.dto.PayrollDTO;
import com.example.hrms.dto.PayrollProcessDTO;
import com.example.hrms.entity.Attendance;
import com.example.hrms.entity.Employee;
import com.example.hrms.entity.Payroll;
import com.example.hrms.entity.PaymentStatus;
import com.example.hrms.exception.ResourceNotFoundException;
import com.example.hrms.repository.AttendanceRepository;
import com.example.hrms.repository.EmployeeRepository;
import com.example.hrms.repository.PayrollRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PayrollService {
    
    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    
    private static final BigDecimal PF_RATE = new BigDecimal("0.12");
    private static final BigDecimal PROFESSIONAL_TAX_LIMIT = new BigDecimal("15000");
    private static final BigDecimal PROFESSIONAL_TAX = new BigDecimal("200");
    
    public void processPayroll(PayrollProcessDTO processDTO) {
        log.info("Processing payroll for month: {}/{}", processDTO.getMonth(), processDTO.getYear());
        
        List<Employee> employees;
        if (processDTO.getDepartmentId() != null) {
            employees = employeeRepository.findByDepartmentId(processDTO.getDepartmentId());
        } else {
            employees = employeeRepository.findAll();
        }
        
        for (Employee employee : employees) {
            processEmployeePayroll(employee, processDTO.getMonth(), processDTO.getYear());
        }
        
        log.info("Payroll processing completed for {} employees", employees.size());
    }
    
    private void processEmployeePayroll(Employee employee, Integer month, Integer year) {
        if (payrollRepository.findByEmployeeIdAndMonthAndYear(employee.getId(), month, year).isPresent()) {
            log.warn("Payroll already exists for employee: {}, month: {}/{}", employee.getEmployeeCode(), month, year);
            return;
        }
        
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        
        List<Attendance> attendances = attendanceRepository.findByEmployeeIdAndDateBetween(
            employee.getId(), startDate, endDate);
        
        long presentDays = attendances.stream()
            .filter(a -> "PRESENT".equals(a.getStatus().name()))
            .count();
        
        long absentDays = attendances.stream()
            .filter(a -> "ABSENT".equals(a.getStatus().name()))
            .count();
        
        long totalWorkingDays = yearMonth.lengthOfMonth() - 4;
        
        Payroll payroll = new Payroll();
        payroll.setEmployee(employee);
        payroll.setMonth(month);
        payroll.setYear(year);
        payroll.setBasicSalary(employee.getSalary());
        payroll.setAttendanceDays((int) presentDays);
        payroll.setLeaveTaken((int) absentDays);
        
        BigDecimal basic = employee.getSalary();
        BigDecimal hra = basic.multiply(new BigDecimal("0.30"));
        BigDecimal da = basic.multiply(new BigDecimal("0.10"));
        BigDecimal ta = new BigDecimal("1000");
        
        payroll.setHra(hra);
        payroll.setDa(da);
        payroll.setTa(ta);
        payroll.setOtherAllowances(BigDecimal.ZERO);
        
        BigDecimal totalEarnings = basic.add(hra).add(da).add(ta);
        payroll.setTotalEarnings(totalEarnings);
        
        BigDecimal pfDeduction = basic.multiply(PF_RATE).setScale(2, RoundingMode.HALF_UP);
        payroll.setPfDeduction(pfDeduction);
        
        BigDecimal professionalTax = totalEarnings.compareTo(PROFESSIONAL_TAX_LIMIT) > 0 ? PROFESSIONAL_TAX : BigDecimal.ZERO;
        payroll.setProfessionalTax(professionalTax);
        
        BigDecimal perDaySalary = basic.divide(BigDecimal.valueOf(totalWorkingDays), 2, RoundingMode.HALF_UP);
        BigDecimal leaveDeduction = perDaySalary.multiply(BigDecimal.valueOf(Math.max(0, absentDays - 2)));
        payroll.setLeaveDeduction(leaveDeduction);
        
        BigDecimal totalDeductions = pfDeduction.add(professionalTax).add(leaveDeduction);
        payroll.setTotalDeductions(totalDeductions);
        
        BigDecimal netSalary = totalEarnings.subtract(totalDeductions);
        payroll.setNetSalary(netSalary);
        payroll.setPaymentStatus(PaymentStatus.PROCESSED);
        
        payrollRepository.save(payroll);
        log.info("Payroll processed for employee: {}", employee.getEmployeeCode());
    }
    
    @Transactional(readOnly = true)
    public List<PayrollDTO> getPayrollByMonth(Integer month, Integer year) {
        return payrollRepository.findByMonthAndYear(month, year).stream()
            .map(this::convertToDTO)
            .toList();
    }
    
    @Transactional(readOnly = true)
    public PayrollDTO getEmployeePayroll(Long employeeId, Integer month, Integer year) {
        Payroll payroll = payrollRepository.findByEmployeeIdAndMonthAndYear(employeeId, month, year)
            .orElseThrow(() -> new ResourceNotFoundException("Payroll not found"));
        return convertToDTO(payroll);
    }
    
    public void updatePaymentStatus(Long payrollId, String status) {
        Payroll payroll = payrollRepository.findById(payrollId)
            .orElseThrow(() -> new ResourceNotFoundException("Payroll not found"));
        payroll.setPaymentStatus(PaymentStatus.valueOf(status));
        payrollRepository.save(payroll);
        log.info("Payment status updated for payroll: {} to {}", payrollId, status);
    }
    
    private PayrollDTO convertToDTO(Payroll payroll) {
        PayrollDTO dto = new PayrollDTO();
        dto.setId(payroll.getId());
        dto.setEmployeeId(payroll.getEmployee().getId());
        dto.setMonth(payroll.getMonth());
        dto.setYear(payroll.getYear());
        dto.setBasicSalary(payroll.getBasicSalary());
        dto.setHra(payroll.getHra());
        dto.setDa(payroll.getDa());
        dto.setTa(payroll.getTa());
        dto.setOtherAllowances(payroll.getOtherAllowances());
        dto.setTotalEarnings(payroll.getTotalEarnings());
        dto.setPfDeduction(payroll.getPfDeduction());
        dto.setProfessionalTax(payroll.getProfessionalTax());
        dto.setLeaveDeduction(payroll.getLeaveDeduction());
        dto.setTotalDeductions(payroll.getTotalDeductions());
        dto.setNetSalary(payroll.getNetSalary());
        dto.setAttendanceDays(payroll.getAttendanceDays());
        dto.setLeaveTaken(payroll.getLeaveTaken());
        dto.setPaymentStatus(payroll.getPaymentStatus().name());
        return dto;
    }
}