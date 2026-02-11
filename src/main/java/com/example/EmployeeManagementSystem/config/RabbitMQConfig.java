package com.example.EmployeeManagementSystem.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String NEW_EMPLOYEE_QUEUE = "newEmployeeQueue";
    public static final String LEAVE_STATUS_QUEUE = "leaveStatusQueue";

    @Bean
    public Queue newEmployeeQueue() {
        return new Queue(NEW_EMPLOYEE_QUEUE, false);
    }

    @Bean
    public Queue leaveStatusQueue() {
        return new Queue(LEAVE_STATUS_QUEUE, false);
    }
}
