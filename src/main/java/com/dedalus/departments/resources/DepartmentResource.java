package com.dedalus.departments.resources;

import com.dedalus.departments.dto.CreateDepartmentRequest;
import com.dedalus.departments.dto.DepartmentDTO;
import com.dedalus.departments.services.DepartmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@CrossOrigin(origins = "*")
public class DepartmentResource {

    private final DepartmentService departmentService;

    public DepartmentResource(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public ResponseEntity<List<DepartmentDTO>> getAllDepartments() {
        List<DepartmentDTO> departments = departmentService.getAllDepartmentsWithEmployeeCounts();
        return ResponseEntity.ok(departments);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentDTO> getDepartmentById(@PathVariable(required = false) String id) {
        Long departmentId = "null".equalsIgnoreCase(id) ? null : Long.parseLong(id);
        DepartmentDTO department = departmentService.getDepartmentWithEmployeeCount(departmentId);
        return ResponseEntity.ok(department);
    }

    @PostMapping
    public ResponseEntity<DepartmentDTO> createDepartment(@RequestBody CreateDepartmentRequest request) {
        DepartmentDTO department = departmentService.createDepartment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(department);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DepartmentDTO> updateDepartment(
            @PathVariable Long id,
            @RequestBody CreateDepartmentRequest request) {
        DepartmentDTO department = departmentService.updateDepartment(id, request);
        return ResponseEntity.ok(department);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/check/exists")
    public ResponseEntity<Boolean> departmentNameExists(@RequestParam String name) {
        boolean exists = departmentService.departmentNameExists(name);
        return ResponseEntity.ok(exists);
    }
}
