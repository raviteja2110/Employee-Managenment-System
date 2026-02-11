package com.example.EmployeeManagementSystem.config;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Queue;

import static org.junit.jupiter.api.Assertions.*;

class RabbitMQConfigTest {

    private final RabbitMQConfig config = new RabbitMQConfig();

    @Test
    void constants_haveExpectedValues() {
        assertEquals("newEmployeeQueue", RabbitMQConfig.NEW_EMPLOYEE_QUEUE);
        assertEquals("leaveStatusQueue", RabbitMQConfig.LEAVE_STATUS_QUEUE);
    }

    @Test
    void newEmployeeQueue_createsNonDurableQueue() {
        Queue queue = config.newEmployeeQueue();

        assertNotNull(queue);
        assertEquals("newEmployeeQueue", queue.getName());
        assertFalse(queue.isDurable());
    }

    @Test
    void leaveStatusQueue_createsNonDurableQueue() {
        Queue queue = config.leaveStatusQueue();

        assertNotNull(queue);
        assertEquals("leaveStatusQueue", queue.getName());
        assertFalse(queue.isDurable());
    }
}
