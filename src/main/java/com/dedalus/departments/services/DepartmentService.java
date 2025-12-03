package com.dedalus.departments.services;

import com.dedalus.departments.dto.CreateDepartmentRequest;
import com.dedalus.departments.dto.DepartmentDTO;
import com.dedalus.departments.entities.Department;
import com.dedalus.departments.entities.Employee;
import com.dedalus.departments.repositories.DepartmentRepository;
import com.dedalus.departments.repositories.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private static final String UNASSIGNED_KEYWORD = "Unassigned";

    public List<DepartmentDTO> getAllDepartmentsWithEmployeeCounts() {
        List<Department> departments = departmentRepository.findAll();
        List<DepartmentDTO> result = departments.stream()
                .map(dept -> DepartmentDTO.builder()
                        .id(dept.getId())
                        .name(dept.getName())
                        .employeeCount(dept.getEmployees() != null ? dept.getEmployees().size() : 0)
                        .build())
                .collect(Collectors.toList());
        
        long unassignedCount = employeeRepository.countByDepartmentIsNull();
        result.add(0, DepartmentDTO.builder()
                .id(null)
                .name(UNASSIGNED_KEYWORD)
                .employeeCount((int) unassignedCount)
                .build());
        
        return result;
    }

    public DepartmentDTO getDepartmentWithEmployeeCount(Long id) {
        if (id == null) {
            long unassignedCount = employeeRepository.countByDepartmentIsNull();
            return DepartmentDTO.builder()
                    .id(null)
                    .name(UNASSIGNED_KEYWORD)
                    .employeeCount((int) unassignedCount)
                    .build();
        }
        
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found with id: " + id));
        return DepartmentDTO.builder()
                .id(department.getId())
                .name(department.getName())
                .employeeCount(department.getEmployees() != null ? department.getEmployees().size() : 0)
                .build();
    }

    public DepartmentDTO createDepartment(CreateDepartmentRequest request) {
        if (UNASSIGNED_KEYWORD.equals(request.getName())) {
            throw new RuntimeException("Department name '" + UNASSIGNED_KEYWORD + "' is reserved and cannot be used");
        }
        
        if (departmentRepository.findByName(request.getName()).isPresent()) {
            throw new RuntimeException("Department with name '" + request.getName() + "' already exists");
        }
        
        Department department = Department.builder()
                .name(request.getName())
                .build();
        
        Department savedDepartment = departmentRepository.save(department);
        return DepartmentDTO.builder()
                .id(savedDepartment.getId())
                .name(savedDepartment.getName())
                .employeeCount(0)
                .build();
    }

    public DepartmentDTO updateDepartment(Long id, CreateDepartmentRequest request) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found with id: " + id));
        
        if (UNASSIGNED_KEYWORD.equals(request.getName())) {
            throw new RuntimeException("Department name '" + UNASSIGNED_KEYWORD + "' is reserved and cannot be used");
        }
        
        if (!department.getName().equals(request.getName()) && 
            departmentRepository.findByName(request.getName()).isPresent()) {
            throw new RuntimeException("Department with name '" + request.getName() + "' already exists");
        }
        
        department.setName(request.getName());
        Department updatedDepartment = departmentRepository.save(department);
        return DepartmentDTO.builder()
                .id(updatedDepartment.getId())
                .name(updatedDepartment.getName())
                .employeeCount(updatedDepartment.getEmployees() != null ? updatedDepartment.getEmployees().size() : 0)
                .build();
    }

    @Transactional
    public void deleteDepartment(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found with id: " + id));
        
        List<Employee> employees = employeeRepository.findByDepartmentId(id);
        for (Employee employee : employees) {
            employee.setDepartment(null);
        }
        employeeRepository.saveAll(employees);
        
        departmentRepository.delete(department);
    }

    public boolean departmentNameExists(String name) {
        return departmentRepository.findByName(name).isPresent();
    }
}
