package com.example.EmployeeManagementSystem.service;

import com.example.EmployeeManagementSystem.config.RabbitMQConfig;
import com.example.EmployeeManagementSystem.entity.Employee;
import com.example.EmployeeManagementSystem.entity.Leave;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final RabbitTemplate rabbitTemplate;

    public NotificationService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendNewEmployeeNotification(Employee employee) {
        String message = "Welcome! New Employee: " + employee.getFullName() +
                         ", Department: " + (employee.getDepartment() != null ? employee.getDepartment().getDepartmentName() : "N/A") +
                         ", Email: " + employee.getEmail() +
                         ", Employee ID: " + employee.getId();
        rabbitTemplate.convertAndSend(RabbitMQConfig.NEW_EMPLOYEE_QUEUE, message);
    }

    public void sendLeaveStatusNotification(Leave leave) {
        String message = "Leave Status Update: Employee: " + leave.getEmployee().getFullName() +
                         ", Leave Dates: " + leave.getStartDate() + " to " + leave.getEndDate() +
                         ", Status: " + leave.getStatus() +
                         ", Request ID: " + leave.getId();
        rabbitTemplate.convertAndSend(RabbitMQConfig.LEAVE_STATUS_QUEUE, message);
    }
}
