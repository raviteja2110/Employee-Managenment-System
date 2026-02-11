package com.example.EmployeeManagementSystem.consumer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class NotificationConsumerTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream out;

    @BeforeEach
    void setUp() {
        out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    void consumeNewEmployee_printsMessage() {
        NotificationConsumer consumer = new NotificationConsumer();
        consumer.consumeNewEmployee("hello");

        String printed = out.toString();
        assertTrue(printed.contains("Received new employee notification"));
        assertTrue(printed.contains("hello"));
    }

    @Test
    void consumeLeaveStatus_printsMessage() {
        NotificationConsumer consumer = new NotificationConsumer();
        consumer.consumeLeaveStatus("status");

        String printed = out.toString();
        assertTrue(printed.contains("Received leave status notification"));
        assertTrue(printed.contains("status"));
    }
}
