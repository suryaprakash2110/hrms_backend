package com.example.hrms.service;



import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.hrms.dto.EmployeeDTO;
import com.example.hrms.entity.Employee;
import com.example.hrms.repository.DepartmentRepository;
import com.example.hrms.repository.EmployeeLogRepository;
import com.example.hrms.repository.EmployeeRepository;
import com.example.hrms.repository.RoleRepository;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    
    @Mock
    private EmployeeRepository employeeRepository;
    
    @Mock
    private DepartmentRepository departmentRepository;
    
    @Mock
    private RoleRepository roleRepository;
    
    @Mock
    private EmployeeLogRepository employeeLogRepository;
    
    @InjectMocks
    private EmployeeService employeeService;
    
    private EmployeeDTO employeeDTO;
    private Employee employee;
    
    @BeforeEach
    void setUp() {
        employeeDTO = new EmployeeDTO();
        employeeDTO.setEmployeeCode("EMP001");
        employeeDTO.setName("John Doe");
        employeeDTO.setEmail("john@example.com");
        employeeDTO.setPhone("1234567890");
        employeeDTO.setDesignation("Software Engineer");
        employeeDTO.setSalary(new BigDecimal("50000"));
        
        employee = new Employee();
        employee.setId(1L);
        employee.setEmployeeCode("EMP001");
        employee.setName("John Doe");
        employee.setEmail("john@example.com");
    }
    
    @Test
    void createEmployee_Success() {
        when(employeeRepository.existsByEmail(anyString())).thenReturn(false);
        when(employeeRepository.existsByEmployeeCode(anyString())).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
        
        EmployeeDTO result = employeeService.createEmployee(employeeDTO);
        
        assertThat(result).isNotNull();
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }
    
    @Test
    void createEmployee_DuplicateEmail_ThrowsException() {
        when(employeeRepository.existsByEmail(anyString())).thenReturn(true);
        
        assertThatThrownBy(() -> employeeService.createEmployee(employeeDTO))
            .hasMessageContaining("already exists");
    }
    
    @Test
    void getEmployeeById_Success() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        
        EmployeeDTO result = employeeService.getEmployeeById(1L);
        
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("john@example.com");
    }
}