package com.example.EmployeeManagementSystem.consumer;

import com.example.EmployeeManagementSystem.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {

    @RabbitListener(queues = RabbitMQConfig.NEW_EMPLOYEE_QUEUE)
    public void consumeNewEmployee(String message) {
        System.out.println("Received new employee notification: " + message);
        // Simulate email sending: In a real scenario, send email here
    }

    @RabbitListener(queues = RabbitMQConfig.LEAVE_STATUS_QUEUE)
    public void consumeLeaveStatus(String message) {
        System.out.println("Received leave status notification: " + message);
        // Simulate email sending: In a real scenario, send email here
    }
}
