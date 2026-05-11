package com.example.hrms.service;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.hrms.dto.EmployeeDTO;
import com.example.hrms.entity.Department;
import com.example.hrms.entity.Employee;
import com.example.hrms.entity.EmployeeLog;
import com.example.hrms.entity.EmployeeStatus;
import com.example.hrms.entity.Role;
import com.example.hrms.exception.DuplicateResourceException;
import com.example.hrms.exception.ResourceNotFoundException;
import com.example.hrms.repository.DepartmentRepository;
import com.example.hrms.repository.EmployeeLogRepository;
import com.example.hrms.repository.EmployeeRepository;
import com.example.hrms.repository.RoleRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmployeeService {
    
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final RoleRepository roleRepository;
    private final EmployeeLogRepository employeeLogRepository;
    private final ObjectMapper objectMapper;
    
    public EmployeeDTO createEmployee(EmployeeDTO employeeDTO) {
        log.info("Creating new employee with email: {}", employeeDTO.getEmail());
        
        // Check for duplicates
        if (employeeRepository.existsByEmail(employeeDTO.getEmail())) {
            throw new DuplicateResourceException("Employee already exists with email: " + employeeDTO.getEmail());
        }
        
        if (employeeRepository.existsByEmployeeCode(employeeDTO.getEmployeeCode())) {
            throw new DuplicateResourceException("Employee already exists with code: " + employeeDTO.getEmployeeCode());
        }
        
        Employee employee = new Employee();
        employee.setEmployeeCode(employeeDTO.getEmployeeCode());
        employee.setName(employeeDTO.getName());
        employee.setEmail(employeeDTO.getEmail());
        employee.setPhone(employeeDTO.getPhone());
        employee.setDesignation(employeeDTO.getDesignation());
        employee.setSalary(employeeDTO.getSalary());
        employee.setJoiningDate(employeeDTO.getJoiningDate() != null ? employeeDTO.getJoiningDate() : LocalDate.now());
        employee.setStatus(EmployeeStatus.ACTIVE);
        
        // Set department - FIXED: use findById() not findByid()
        if (employeeDTO.getDepartmentId() != null) {
            Department department = departmentRepository.findById(employeeDTO.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + employeeDTO.getDepartmentId()));
            employee.setDepartment(department);
        }
        
        // Set roles - FIXED: use findByName() not findByIdByName()
        if (employeeDTO.getRoles() != null) {
            Set<Role> roles = new HashSet<>();
            for (String roleName : employeeDTO.getRoles()) {
                Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));
                roles.add(role);
            }
            employee.setRoles(roles);
        } else {
            // Assign default USER role - FIXED: use findByName() not findByIdByName()
            Role defaultRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new ResourceNotFoundException("Default role not found"));
            employee.getRoles().add(defaultRole);
        }
        
        Employee savedEmployee = employeeRepository.save(employee);
        log.info("Employee created successfully with id: {}", savedEmployee.getId());
        
        // Create history log
        createEmployeeLog(savedEmployee, "CREATE", null, savedEmployee);
        
        return convertToDTO(savedEmployee);
    }
    
    @Transactional(readOnly = true)
    public EmployeeDTO getEmployeeById(Long id) {
        log.debug("Fetching employee with id: {}", id);
        Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        return convertToDTO(employee);
    }
    
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getAllEmployees() {
        log.debug("Fetching all employees");
        return employeeRepository.findAll().stream()
            .map(this::convertToDTO)
            .toList();
    }
    
    public EmployeeDTO updateEmployee(Long id, EmployeeDTO employeeDTO) {
        log.info("Updating employee with id: {}", id);
        
        Employee existingEmployee = employeeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        
        // Check email uniqueness
        if (!existingEmployee.getEmail().equals(employeeDTO.getEmail()) && 
            employeeRepository.existsByEmail(employeeDTO.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + employeeDTO.getEmail());
        }
        
        Employee oldSnapshot = copyEmployee(existingEmployee);
        
        existingEmployee.setName(employeeDTO.getName());
        existingEmployee.setEmail(employeeDTO.getEmail());
        existingEmployee.setPhone(employeeDTO.getPhone());
        existingEmployee.setDesignation(employeeDTO.getDesignation());
        existingEmployee.setSalary(employeeDTO.getSalary());
        
        // FIXED: use findById() not findByid()
        if (employeeDTO.getDepartmentId() != null) {
            Department department = departmentRepository.findById(employeeDTO.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
            existingEmployee.setDepartment(department);
        }
        
        if (employeeDTO.getStatus() != null) {
            existingEmployee.setStatus(EmployeeStatus.valueOf(employeeDTO.getStatus()));
        }
        
        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        
        // Create history log
        createEmployeeLog(updatedEmployee, "UPDATE", oldSnapshot, updatedEmployee);
        
        return convertToDTO(updatedEmployee);
    }
    
    private Employee copyEmployee(Employee employee) {
        Employee copy = new Employee();
        copy.setName(employee.getName());
        copy.setEmail(employee.getEmail());
        copy.setPhone(employee.getPhone());
        copy.setDesignation(employee.getDesignation());
        copy.setSalary(employee.getSalary());
        copy.setStatus(employee.getStatus());
        return copy;
    }
    
    private void createEmployeeLog(Employee employee, String actionType, Employee oldData, Employee newData) {
        try {
            EmployeeLog log = new EmployeeLog();
            log.setEmployee(employee);
            log.setActionType(actionType);
            log.setOldData(oldData != null ? objectMapper.writeValueAsString(oldData) : null);
            log.setNewData(newData != null ? objectMapper.writeValueAsString(newData) : null);
            log.setChangedBy(SecurityContextHolder.getContext().getAuthentication().getName());
            employeeLogRepository.save(log);
        } catch (Exception e) {
            log.error("Failed to create employee log: {}", e.getMessage());
        }
    }
    
    private EmployeeDTO convertToDTO(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(employee.getId());
        dto.setEmployeeCode(employee.getEmployeeCode());
        dto.setName(employee.getName());
        dto.setEmail(employee.getEmail());
        dto.setPhone(employee.getPhone());
        dto.setDesignation(employee.getDesignation());
        dto.setSalary(employee.getSalary());
        dto.setJoiningDate(employee.getJoiningDate());
        dto.setStatus(employee.getStatus().name());
        if (employee.getDepartment() != null) {
            dto.setDepartmentId(employee.getDepartment().getId());
        }
        if (employee.getRoles() != null) {
            dto.setRoles(employee.getRoles().stream().map(Role::getName).collect(java.util.stream.Collectors.toSet()));
        }
        return dto;
    }
}