package com.example.EmployeeManagementSystem.controller;

import com.example.EmployeeManagementSystem.entity.Employee;
import com.example.EmployeeManagementSystem.entity.Leave;
import com.example.EmployeeManagementSystem.service.LeaveService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveControllerTest {

    @Mock
    private LeaveService leaveService;

    @InjectMocks
    private LeaveController leaveController;

    private Leave leave;
    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setId(1L);
        employee.setFullName("John Doe");

        leave = new Leave();
        leave.setId(1L);
        leave.setEmployee(employee);
        leave.setStartDate(LocalDate.of(2026, 3, 1));
        leave.setEndDate(LocalDate.of(2026, 3, 5));
        leave.setStatus(Leave.LeaveStatus.PENDING);
        leave.setReason("Vacation");
    }

    @Test
    void getAllLeaves_returnsList() {
        when(leaveService.getAllLeaves()).thenReturn(List.of(leave));

        List<Leave> result = leaveController.getAllLeaves();

        assertEquals(1, result.size());
        verify(leaveService).getAllLeaves();
    }

    @Test
    void getLeaveById_returnsOk_whenFound() {
        when(leaveService.getLeaveById(1L)).thenReturn(Optional.of(leave));

        ResponseEntity<Leave> result = leaveController.getLeaveById(1L);

        assertEquals(200, result.getStatusCode().value());
        assertEquals("Vacation", result.getBody().getReason());
    }

    @Test
    void getLeaveById_returnsNotFound_whenMissing() {
        when(leaveService.getLeaveById(1L)).thenReturn(Optional.empty());

        ResponseEntity<Leave> result = leaveController.getLeaveById(1L);

        assertEquals(404, result.getStatusCode().value());
    }

    @Test
    void createLeave_savesAndReturns() {
        when(leaveService.saveLeave(any(Leave.class))).thenReturn(leave);

        Leave result = leaveController.createLeave(leave);

        assertNotNull(result);
        assertEquals(Leave.LeaveStatus.PENDING, result.getStatus());
        verify(leaveService).saveLeave(leave);
    }

    @Test
    void updateLeave_returnsOk_whenFound() {
        Leave updated = new Leave();
        updated.setReason("Sick");
        when(leaveService.updateLeave(eq(1L), any(Leave.class))).thenReturn(updated);

        ResponseEntity<Leave> result = leaveController.updateLeave(1L, updated);

        assertEquals(200, result.getStatusCode().value());
        assertEquals("Sick", result.getBody().getReason());
    }

    @Test
    void updateLeave_returnsNotFound_whenMissing() {
        when(leaveService.updateLeave(eq(1L), any(Leave.class)))
                .thenThrow(new RuntimeException("not found"));

        ResponseEntity<Leave> result = leaveController.updateLeave(1L, leave);

        assertEquals(404, result.getStatusCode().value());
    }

    @Test
    void updateLeaveStatus_returnsOk_whenValid() {
        Leave approved = new Leave();
        approved.setStatus(Leave.LeaveStatus.APPROVED);
        when(leaveService.updateLeaveStatus(1L, Leave.LeaveStatus.APPROVED)).thenReturn(approved);

        ResponseEntity<Leave> result = leaveController.updateLeaveStatus(1L, "APPROVED");

        assertEquals(200, result.getStatusCode().value());
        assertEquals(Leave.LeaveStatus.APPROVED, result.getBody().getStatus());
    }

    @Test
    void updateLeaveStatus_returnsBadRequest_whenInvalidStatus() {
        ResponseEntity<Leave> result = leaveController.updateLeaveStatus(1L, "INVALID_STATUS");

        assertEquals(400, result.getStatusCode().value());
    }

    @Test
    void deleteLeave_returnsNoContent() {
        ResponseEntity<Void> result = leaveController.deleteLeave(1L);

        assertEquals(204, result.getStatusCode().value());
        verify(leaveService).deleteLeave(1L);
    }

    @Test
    void getLeavesByEmployee_returnsList() {
        when(leaveService.getLeavesByEmployee(1L)).thenReturn(List.of(leave));

        List<Leave> result = leaveController.getLeavesByEmployee(1L);

        assertEquals(1, result.size());
        verify(leaveService).getLeavesByEmployee(1L);
    }
}
