package com.example.EmployeeManagementSystem.service;

import com.example.EmployeeManagementSystem.entity.Employee;
import com.example.EmployeeManagementSystem.entity.Leave;
import com.example.EmployeeManagementSystem.exception.LeaveNotFoundException;
import com.example.EmployeeManagementSystem.repository.LeaveRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveServiceTest {

    @Mock
    private LeaveRepository leaveRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private LeaveService leaveService;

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
        leave.setStartDate(LocalDate.now());
        leave.setEndDate(LocalDate.now().plusDays(5));
        leave.setStatus(Leave.LeaveStatus.PENDING);
        leave.setReason("Vacation");
    }

    @Test
    void testSaveLeave_setsTimestampAndPendingStatus() {
        when(leaveRepository.save(any(Leave.class))).thenReturn(leave);

        Leave saved = leaveService.saveLeave(leave);

        assertNotNull(saved);
        assertNotNull(leave.getCreationTimestamp());
        assertEquals(Leave.LeaveStatus.PENDING, leave.getStatus());
        verify(leaveRepository).save(leave);
    }

    @Test
    void testGetAllLeaves() {
        when(leaveRepository.findAll()).thenReturn(List.of(leave));

        List<Leave> result = leaveService.getAllLeaves();

        assertEquals(1, result.size());
        verify(leaveRepository).findAll();
    }

    @Test
    void testGetLeaveById_found() {
        when(leaveRepository.findById(1L)).thenReturn(Optional.of(leave));

        Optional<Leave> result = leaveService.getLeaveById(1L);

        assertTrue(result.isPresent());
        assertEquals("Vacation", result.get().getReason());
    }

    @Test
    void testGetLeaveById_notFound() {
        when(leaveRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Leave> result = leaveService.getLeaveById(99L);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetLeavesByEmployee() {
        when(leaveRepository.findByEmployeeId(1L)).thenReturn(List.of(leave));

        List<Leave> result = leaveService.getLeavesByEmployee(1L);

        assertEquals(1, result.size());
        verify(leaveRepository).findByEmployeeId(1L);
    }

    @Test
    void testUpdateLeave_success() {
        Employee newEmployee = new Employee();
        newEmployee.setId(2L);
        Leave details = new Leave();
        details.setEmployee(newEmployee);
        details.setStartDate(LocalDate.of(2026, 4, 1));
        details.setEndDate(LocalDate.of(2026, 4, 10));
        details.setReason("Sick");

        when(leaveRepository.findById(1L)).thenReturn(Optional.of(leave));
        when(leaveRepository.save(any(Leave.class))).thenReturn(leave);

        Leave result = leaveService.updateLeave(1L, details);

        assertEquals(newEmployee, result.getEmployee());
        assertEquals(LocalDate.of(2026, 4, 1), result.getStartDate());
        assertEquals(LocalDate.of(2026, 4, 10), result.getEndDate());
        assertEquals("Sick", result.getReason());
        verify(leaveRepository).save(leave);
    }

    @Test
    void testUpdateLeave_notFound_throwsException() {
        when(leaveRepository.findById(1L)).thenReturn(Optional.empty());

        LeaveNotFoundException ex = assertThrows(LeaveNotFoundException.class,
                () -> leaveService.updateLeave(1L, leave));

        assertEquals("Leave not found with id: 1", ex.getMessage());
    }

    @Test
    void testUpdateLeaveStatus_success() {
        when(leaveRepository.findById(1L)).thenReturn(Optional.of(leave));
        when(leaveRepository.save(any(Leave.class))).thenReturn(leave);

        Leave result = leaveService.updateLeaveStatus(1L, Leave.LeaveStatus.APPROVED);

        assertEquals(Leave.LeaveStatus.APPROVED, result.getStatus());
        verify(leaveRepository).save(leave);
        verify(notificationService).sendLeaveStatusNotification(leave);
    }

    @Test
    void testUpdateLeaveStatus_notFound_throwsException() {
        when(leaveRepository.findById(1L)).thenReturn(Optional.empty());

        LeaveNotFoundException ex = assertThrows(LeaveNotFoundException.class,
                () -> leaveService.updateLeaveStatus(1L, Leave.LeaveStatus.APPROVED));

        assertEquals("Leave not found with id: 1", ex.getMessage());
    }

    @Test
    void testUpdateLeaveStatus_rejected() {
        when(leaveRepository.findById(1L)).thenReturn(Optional.of(leave));
        when(leaveRepository.save(any(Leave.class))).thenReturn(leave);

        Leave result = leaveService.updateLeaveStatus(1L, Leave.LeaveStatus.REJECTED);

        assertEquals(Leave.LeaveStatus.REJECTED, result.getStatus());
        verify(notificationService).sendLeaveStatusNotification(leave);
    }

    @Test
    void testDeleteLeave() {
        leaveService.deleteLeave(1L);

        verify(leaveRepository).deleteById(1L);
    }
}
