package com.example.EmployeeManagementSystem.controller;

import com.example.EmployeeManagementSystem.entity.Department;
import com.example.EmployeeManagementSystem.entity.Employee;
import com.example.EmployeeManagementSystem.service.DepartmentService;
import com.example.EmployeeManagementSystem.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentControllerTest {

    @Mock
    private DepartmentService departmentService;

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private DepartmentController departmentController;

    private Department department;

    @BeforeEach
    void setUp() {
        department = new Department();
        department.setId(1L);
        department.setDepartmentName("IT");
        department.setLocation("HQ");
    }

    @Test
    void getAllDepartments_returnsList() {
        when(departmentService.getAllDepartments()).thenReturn(List.of(department));

        List<Department> result = departmentController.getAllDepartments();

        assertEquals(1, result.size());
        assertEquals("IT", result.get(0).getDepartmentName());
        verify(departmentService).getAllDepartments();
    }

    @Test
    void getDepartmentById_returnsOk_whenFound() {
        when(departmentService.getDepartmentById(1L)).thenReturn(Optional.of(department));

        ResponseEntity<Department> result = departmentController.getDepartmentById(1L);

        assertEquals(200, result.getStatusCode().value());
        assertEquals("IT", result.getBody().getDepartmentName());
    }

    @Test
    void getDepartmentById_returnsNotFound_whenMissing() {
        when(departmentService.getDepartmentById(1L)).thenReturn(Optional.empty());

        ResponseEntity<Department> result = departmentController.getDepartmentById(1L);

        assertEquals(404, result.getStatusCode().value());
    }

    @Test
    void createDepartment_savesAndReturns() {
        when(departmentService.saveDepartment(any(Department.class))).thenReturn(department);

        Department result = departmentController.createDepartment(department);

        assertNotNull(result);
        assertEquals("IT", result.getDepartmentName());
        verify(departmentService).saveDepartment(department);
    }

    @Test
    void updateDepartment_returnsOk_whenFound() {
        Department updated = new Department();
        updated.setDepartmentName("HR");
        when(departmentService.updateDepartment(eq(1L), any(Department.class))).thenReturn(updated);

        ResponseEntity<Department> result = departmentController.updateDepartment(1L, updated);

        assertEquals(200, result.getStatusCode().value());
        assertEquals("HR", result.getBody().getDepartmentName());
    }

    @Test
    void updateDepartment_returnsNotFound_whenMissing() {
        when(departmentService.updateDepartment(eq(1L), any(Department.class)))
                .thenThrow(new RuntimeException("not found"));

        ResponseEntity<Department> result = departmentController.updateDepartment(1L, department);

        assertEquals(404, result.getStatusCode().value());
    }

    @Test
    void deleteDepartment_returnsNoContent() {
        ResponseEntity<Void> result = departmentController.deleteDepartment(1L);

        assertEquals(204, result.getStatusCode().value());
        verify(departmentService).deleteDepartment(1L);
    }

    @Test
    void getEmployeesByDepartment_returnsOk_whenDepartmentExists() {
        Employee emp = new Employee();
        emp.setFullName("John");
        when(departmentService.getDepartmentById(1L)).thenReturn(Optional.of(department));
        when(employeeService.getEmployeesByDepartment(1L)).thenReturn(List.of(emp));

        ResponseEntity<List<Employee>> result = departmentController.getEmployeesByDepartment(1L);

        assertEquals(200, result.getStatusCode().value());
        assertEquals(1, result.getBody().size());
    }

    @Test
    void getEmployeesByDepartment_returnsNotFound_whenDepartmentMissing() {
        when(departmentService.getDepartmentById(1L)).thenReturn(Optional.empty());

        ResponseEntity<List<Employee>> result = departmentController.getEmployeesByDepartment(1L);

        assertEquals(404, result.getStatusCode().value());
        verify(employeeService, never()).getEmployeesByDepartment(anyLong());
    }
}
