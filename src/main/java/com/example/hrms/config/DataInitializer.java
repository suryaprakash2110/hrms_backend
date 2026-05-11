package com.example.hrms.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.hrms.entity.Department;
import com.example.hrms.entity.Role;
import com.example.hrms.repository.DepartmentRepository;
import com.example.hrms.repository.RoleRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    
    @Override
    public void run(String... args) throws Exception {
        initializeRoles();
        initializeDepartments();
    }
    
    private void initializeRoles() {
        if (roleRepository.count() == 0) {
            Role adminRole = new Role();
            adminRole.setName("ADMIN");
            adminRole.setDescription("Full system access");
            roleRepository.save(adminRole);
            
            Role hrRole = new Role();
            hrRole.setName("HR");
            hrRole.setDescription("HR management access");
            roleRepository.save(hrRole);
            
            Role managerRole = new Role();
            managerRole.setName("MANAGER");
            managerRole.setDescription("Department management access");
            roleRepository.save(managerRole);
            
            Role userRole = new Role();
            userRole.setName("USER");
            userRole.setDescription("Basic user access");
            roleRepository.save(userRole);
            
            log.info("Initialized {} roles", roleRepository.count());
        }
    }
    
    private void initializeDepartments() {
        if (departmentRepository.count() == 0) {
            Department engineering = new Department();
            engineering.setName("Engineering");
            engineering.setDescription("Software Development Department");
            departmentRepository.save(engineering);
            
            Department hr = new Department();
            hr.setName("Human Resources");
            hr.setDescription("HR Department");
            departmentRepository.save(hr);
            
            Department sales = new Department();
            sales.setName("Sales");
            sales.setDescription("Sales Department");
            departmentRepository.save(sales);
            
            log.info("Initialized {} departments", departmentRepository.count());
        }
    }
}