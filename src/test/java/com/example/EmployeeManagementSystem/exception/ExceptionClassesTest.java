package com.example.EmployeeManagementSystem.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExceptionClassesTest {

    @Test
    void departmentNotFoundException_hasMessage() {
        DepartmentNotFoundException ex = new DepartmentNotFoundException("dept missing");
        assertEquals("dept missing", ex.getMessage());
    }

    @Test
    void employeeNotFoundException_hasMessage() {
        EmployeeNotFoundException ex = new EmployeeNotFoundException("emp missing");
        assertEquals("emp missing", ex.getMessage());
    }

    @Test
    void leaveNotFoundException_hasMessage() {
        LeaveNotFoundException ex = new LeaveNotFoundException("leave missing");
        assertEquals("leave missing", ex.getMessage());
    }
}
