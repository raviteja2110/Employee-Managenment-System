package com.example.EmployeeManagementSystem.service;

import com.example.EmployeeManagementSystem.entity.Department;
import com.example.EmployeeManagementSystem.exception.DepartmentNotFoundException;
import com.example.EmployeeManagementSystem.repository.DepartmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private DepartmentService departmentService;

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
        when(departmentRepository.findAll()).thenReturn(List.of(department));

        List<Department> result = departmentService.getAllDepartments();

        assertEquals(1, result.size());
        assertEquals("IT", result.get(0).getDepartmentName());
        verify(departmentRepository, times(1)).findAll();
    }

    @Test
    void getDepartmentById_returnsOptional() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));

        Optional<Department> result = departmentService.getDepartmentById(1L);

        assertTrue(result.isPresent());
        assertEquals("IT", result.get().getDepartmentName());
    }

    @Test
    void saveDepartment_setsCreationTimestamp_andSaves() {
        when(departmentRepository.save(any(Department.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Department saved = departmentService.saveDepartment(department);

        assertNotNull(saved.getCreationTimestamp());
        verify(departmentRepository, times(1)).save(department);
    }

    @Test
    void updateDepartment_updatesFields_whenFound() {
        Department details = new Department();
        details.setDepartmentName("HR");
        details.setLocation("Remote");

        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(departmentRepository.save(any(Department.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Department updated = departmentService.updateDepartment(1L, details);

        assertEquals("HR", updated.getDepartmentName());
        assertEquals("Remote", updated.getLocation());
        verify(departmentRepository, times(1)).save(department);
    }

    @Test
    void updateDepartment_throws_whenNotFound() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.empty());

        DepartmentNotFoundException ex = assertThrows(DepartmentNotFoundException.class, () ->
                departmentService.updateDepartment(1L, new Department()));

        assertEquals("Department not found with id: 1", ex.getMessage());
    }

    @Test
    void deleteDepartment_deletesById() {
        departmentService.deleteDepartment(1L);

        verify(departmentRepository, times(1)).deleteById(1L);
    }
}
