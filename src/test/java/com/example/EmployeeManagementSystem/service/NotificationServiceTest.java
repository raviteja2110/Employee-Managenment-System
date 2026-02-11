package com.example.EmployeeManagementSystem.service;

import com.example.EmployeeManagementSystem.config.RabbitMQConfig;
import com.example.EmployeeManagementSystem.entity.Department;
import com.example.EmployeeManagementSystem.entity.Employee;
import com.example.EmployeeManagementSystem.entity.Leave;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService(rabbitTemplate);
    }

    @Test
    void sendNewEmployeeNotification_includesDepartmentName_whenPresent() {
        Department department = new Department();
        department.setDepartmentName("IT");

        Employee employee = new Employee();
        employee.setId(10L);
        employee.setFullName("John Doe");
        employee.setEmail("john@example.com");
        employee.setDepartment(department);

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        notificationService.sendNewEmployeeNotification(employee);

        verify(rabbitTemplate, times(1)).convertAndSend(eq(RabbitMQConfig.NEW_EMPLOYEE_QUEUE), messageCaptor.capture());

        String message = messageCaptor.getValue();
        assertTrue(message.contains("John Doe"));
        assertTrue(message.contains("Department: IT"));
        assertTrue(message.contains("john@example.com"));
        assertTrue(message.contains("Employee ID: 10"));
    }

    @Test
    void sendNewEmployeeNotification_usesNA_whenDepartmentMissing() {
        Employee employee = new Employee();
        employee.setId(11L);
        employee.setFullName("Jane Doe");
        employee.setEmail("jane@example.com");

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        notificationService.sendNewEmployeeNotification(employee);

        verify(rabbitTemplate, times(1)).convertAndSend(eq(RabbitMQConfig.NEW_EMPLOYEE_QUEUE), messageCaptor.capture());
        assertTrue(messageCaptor.getValue().contains("Department: N/A"));
    }

    @Test
    void sendLeaveStatusNotification_includesEmployeeAndDatesAndStatus() {
        Employee employee = new Employee();
        employee.setFullName("John Doe");

        Leave leave = new Leave();
        leave.setId(20L);
        leave.setEmployee(employee);
        leave.setStartDate(LocalDate.of(2026, 1, 1));
        leave.setEndDate(LocalDate.of(2026, 1, 5));
        leave.setStatus(Leave.LeaveStatus.APPROVED);

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        notificationService.sendLeaveStatusNotification(leave);

        verify(rabbitTemplate, times(1)).convertAndSend(eq(RabbitMQConfig.LEAVE_STATUS_QUEUE), messageCaptor.capture());

        String message = messageCaptor.getValue();
        assertTrue(message.contains("Employee: John Doe"));
        assertTrue(message.contains("2026-01-01"));
        assertTrue(message.contains("2026-01-05"));
        assertTrue(message.contains("Status: APPROVED"));
        assertTrue(message.contains("Request ID: 20"));
    }
}
