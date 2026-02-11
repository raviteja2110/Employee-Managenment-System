package com.example.EmployeeManagementSystem.service;

import com.example.EmployeeManagementSystem.entity.Department;
import com.example.EmployeeManagementSystem.entity.Employee;
import com.example.EmployeeManagementSystem.exception.EmployeeNotFoundException;
import com.example.EmployeeManagementSystem.repository.EmployeeRepository;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private EmployeeService employeeService;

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
    void testSaveEmployee_setsTimestampsAndNotifies() {
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        Employee saved = employeeService.saveEmployee(employee);

        assertNotNull(saved);
        assertNotNull(employee.getCreationTimestamp());
        assertNotNull(employee.getLastUpdateTimestamp());
        assertEquals("John Doe", saved.getFullName());
        verify(employeeRepository).save(employee);
        verify(notificationService).sendNewEmployeeNotification(employee);
    }

    @Test
    void testGetAllEmployees_returnsPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> page = new PageImpl<>(List.of(employee), pageable, 1);
        when(employeeRepository.findAll(pageable)).thenReturn(page);

        Page<Employee> result = employeeService.getAllEmployees(pageable);

        assertEquals(1, result.getTotalElements());
        verify(employeeRepository).findAll(pageable);
    }

    @Test
    void testGetEmployeeById_found() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        Optional<Employee> result = employeeService.getEmployeeById(1L);

        assertTrue(result.isPresent());
        assertEquals("John Doe", result.get().getFullName());
    }

    @Test
    void testGetEmployeeById_notFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Employee> result = employeeService.getEmployeeById(99L);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetEmployeesByDepartment_list() {
        when(employeeRepository.findByDepartmentId(1L)).thenReturn(List.of(employee));

        List<Employee> result = employeeService.getEmployeesByDepartment(1L);

        assertEquals(1, result.size());
        verify(employeeRepository).findByDepartmentId(1L);
    }

    @Test
    void testGetEmployeesByDepartment_page() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> page = new PageImpl<>(List.of(employee), pageable, 1);
        when(employeeRepository.findByDepartmentId(1L, pageable)).thenReturn(page);

        Page<Employee> result = employeeService.getEmployeesByDepartment(1L, pageable);

        assertEquals(1, result.getTotalElements());
        verify(employeeRepository).findByDepartmentId(1L, pageable);
    }

    @Test
    void testUpdateEmployee_success() {
        Employee details = new Employee();
        details.setFullName("Jane Doe");
        details.setEmail("jane@example.com");
        details.setSalary(BigDecimal.valueOf(60000));
        details.setJoiningDate(LocalDate.of(2025, 1, 1));
        Department dept = new Department();
        dept.setDepartmentName("HR");
        details.setDepartment(dept);

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        Employee result = employeeService.updateEmployee(1L, details);

        assertEquals("Jane Doe", result.getFullName());
        assertEquals("jane@example.com", result.getEmail());
        assertEquals(dept, result.getDepartment());
        assertNotNull(result.getLastUpdateTimestamp());
        verify(employeeRepository).save(employee);
    }

    @Test
    void testUpdateEmployee_notFound_throwsException() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        EmployeeNotFoundException ex = assertThrows(EmployeeNotFoundException.class,
                () -> employeeService.updateEmployee(1L, employee));

        assertEquals("Employee not found with id: 1", ex.getMessage());
    }

    @Test
    void testDeleteEmployee() {
        employeeService.deleteEmployee(1L);

        verify(employeeRepository).deleteById(1L);
    }
}
