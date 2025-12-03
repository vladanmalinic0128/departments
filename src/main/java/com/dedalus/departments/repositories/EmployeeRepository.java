package com.dedalus.departments.repositories;

import com.dedalus.departments.entities.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByDepartmentId(Long departmentId);
    List<Employee> findByFullNameContainingIgnoreCase(String fullName);
    List<Employee> findByDepartmentIsNull();
    long countByDepartmentIsNull();
}
