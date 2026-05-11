package com.example.hrms.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hrms.dto.AttendanceDTO;
import com.example.hrms.entity.Attendance;
import com.example.hrms.entity.AttendanceStatus;
import com.example.hrms.entity.Employee;
import com.example.hrms.exception.ResourceNotFoundException;
import com.example.hrms.repository.AttendanceRepository;
import com.example.hrms.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AttendanceService {
    
    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    
    public AttendanceDTO markAttendance(AttendanceDTO attendanceDTO) {
        log.info("Marking attendance for employee: {} on date: {}", attendanceDTO.getEmployeeId(), attendanceDTO.getDate());
        
        Employee employee = employeeRepository.findById(attendanceDTO.getEmployeeId())
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        
        Attendance attendance = attendanceRepository.findByEmployeeIdAndDate(
            employee.getId(), attendanceDTO.getDate())
            .orElse(new Attendance());
        
        attendance.setEmployee(employee);
        attendance.setDate(attendanceDTO.getDate());
        attendance.setCheckInTime(attendanceDTO.getCheckInTime());
        attendance.setCheckOutTime(attendanceDTO.getCheckOutTime());
        
        if (attendanceDTO.getStatus() != null) {
            attendance.setStatus(AttendanceStatus.valueOf(attendanceDTO.getStatus()));
        }
        attendance.setRemarks(attendanceDTO.getRemarks());
        
        Attendance savedAttendance = attendanceRepository.save(attendance);
        log.info("Attendance marked successfully with id: {}", savedAttendance.getId());
        
        return convertToDTO(savedAttendance);
    }
    
    @Transactional(readOnly = true)
    public List<AttendanceDTO> getAttendanceByEmployeeAndMonth(Long employeeId, Integer month, Integer year) {
        List<Attendance> attendances = attendanceRepository.findByEmployeeIdAndMonth(employeeId, month, year);
        return attendances.stream().map(this::convertToDTO).toList();
    }
    
    private AttendanceDTO convertToDTO(Attendance attendance) {
        AttendanceDTO dto = new AttendanceDTO();
        dto.setId(attendance.getId());
        dto.setEmployeeId(attendance.getEmployee().getId());
        dto.setDate(attendance.getDate());
        dto.setCheckInTime(attendance.getCheckInTime());
        dto.setCheckOutTime(attendance.getCheckOutTime());
        dto.setStatus(attendance.getStatus().name());
        dto.setRemarks(attendance.getRemarks());
        return dto;
    }
}