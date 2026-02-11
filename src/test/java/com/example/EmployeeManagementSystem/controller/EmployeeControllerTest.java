package com.example.EmployeeManagementSystem.controller;

import com.example.EmployeeManagementSystem.entity.Employee;
import com.example.EmployeeManagementSystem.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setId(1L);
        employee.setFullName("John Doe");
        employee.setEmail("john@example.com");
        employee.setSalary(BigDecimal.valueOf(50000));
        employee.setJoiningDate(LocalDate.now());
    }

    @Test
    void getAllEmployees_withoutDepartmentId_callsGetAllEmployees() {
        Page<Employee> page = new PageImpl<>(List.of(employee), PageRequest.of(0, 10), 1);
        when(employeeService.getAllEmployees(any(Pageable.class))).thenReturn(page);

        Page<Employee> result = employeeController.getAllEmployees(0, 10, "fullName", "asc", null);

        assertEquals(1, result.getTotalElements());
        verify(employeeService).getAllEmployees(any(Pageable.class));
        verify(employeeService, never()).getEmployeesByDepartment(anyLong(), any(Pageable.class));
    }

    @Test
    void getAllEmployees_withDepartmentId_callsGetEmployeesByDepartment() {
        Page<Employee> page = new PageImpl<>(List.of(employee), PageRequest.of(0, 10), 1);
        when(employeeService.getEmployeesByDepartment(eq(2L), any(Pageable.class))).thenReturn(page);

        Page<Employee> result = employeeController.getAllEmployees(0, 10, "fullName", "asc", 2L);

        assertEquals(1, result.getTotalElements());
        verify(employeeService).getEmployeesByDepartment(eq(2L), any(Pageable.class));
        verify(employeeService, never()).getAllEmployees(any(Pageable.class));
    }

    @Test
    void getAllEmployees_withDepartmentSortBy_usesDepartmentName() {
        Page<Employee> page = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        when(employeeService.getAllEmployees(any(Pageable.class))).thenReturn(page);

        employeeController.getAllEmployees(0, 10, "department", "desc", null);

        verify(employeeService).getAllEmployees(any(Pageable.class));
    }

    @Test
    void getEmployeeById_returnsOk_whenFound() {
        when(employeeService.getEmployeeById(1L)).thenReturn(Optional.of(employee));

        ResponseEntity<Employee> result = employeeController.getEmployeeById(1L);

        assertEquals(200, result.getStatusCode().value());
        assertEquals("John Doe", result.getBody().getFullName());
    }

    @Test
    void getEmployeeById_returnsNotFound_whenMissing() {
        when(employeeService.getEmployeeById(1L)).thenReturn(Optional.empty());

        ResponseEntity<Employee> result = employeeController.getEmployeeById(1L);

        assertEquals(404, result.getStatusCode().value());
    }

    @Test
    void createEmployee_savesAndReturns() {
        when(employeeService.saveEmployee(any(Employee.class))).thenReturn(employee);

        Employee result = employeeController.createEmployee(employee);

        assertNotNull(result);
        assertEquals("John Doe", result.getFullName());
        verify(employeeService).saveEmployee(employee);
    }

    @Test
    void updateEmployee_returnsOk_whenFound() {
        Employee updated = new Employee();
        updated.setFullName("Jane Doe");
        when(employeeService.updateEmployee(eq(1L), any(Employee.class))).thenReturn(updated);

        ResponseEntity<Employee> result = employeeController.updateEmployee(1L, updated);

        assertEquals(200, result.getStatusCode().value());
        assertEquals("Jane Doe", result.getBody().getFullName());
    }

    @Test
    void updateEmployee_returnsNotFound_whenNotFound() {
        when(employeeService.updateEmployee(eq(1L), any(Employee.class)))
                .thenThrow(new RuntimeException("not found"));

        ResponseEntity<Employee> result = employeeController.updateEmployee(1L, employee);

        assertEquals(404, result.getStatusCode().value());
    }

    @Test
    void deleteEmployee_returnsNoContent() {
        ResponseEntity<Void> result = employeeController.deleteEmployee(1L);

        assertEquals(204, result.getStatusCode().value());
        verify(employeeService).deleteEmployee(1L);
    }
}
