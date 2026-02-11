package com.example.EmployeeManagementSystem.controller;

import com.example.EmployeeManagementSystem.exception.DepartmentNotFoundException;
import com.example.EmployeeManagementSystem.exception.EmployeeNotFoundException;
import com.example.EmployeeManagementSystem.exception.LeaveNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private WebRequest webRequest;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        webRequest = mock(WebRequest.class);
        when(webRequest.getDescription(false)).thenReturn("uri=/api/test");
    }

    @Test
    void handleEmployeeNotFoundException_returnsNotFound() {
        EmployeeNotFoundException ex = new EmployeeNotFoundException("emp not found");

        ResponseEntity<Map<String, Object>> result = handler.handleEmployeeNotFoundException(ex, webRequest);

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertEquals("emp not found", result.getBody().get("message"));
        assertEquals("/api/test", result.getBody().get("path"));
        assertNotNull(result.getBody().get("timestamp"));
    }

    @Test
    void handleDepartmentNotFoundException_returnsNotFound() {
        DepartmentNotFoundException ex = new DepartmentNotFoundException("dept not found");

        ResponseEntity<Map<String, Object>> result = handler.handleDepartmentNotFoundException(ex, webRequest);

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertEquals("dept not found", result.getBody().get("message"));
        assertEquals("/api/test", result.getBody().get("path"));
    }

    @Test
    void handleLeaveNotFoundException_returnsNotFound() {
        LeaveNotFoundException ex = new LeaveNotFoundException("leave not found");

        ResponseEntity<Map<String, Object>> result = handler.handleLeaveNotFoundException(ex, webRequest);

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertEquals("leave not found", result.getBody().get("message"));
    }

    @Test
    void handleRuntimeException_returnsNotFound() {
        RuntimeException ex = new RuntimeException("runtime error");

        ResponseEntity<Map<String, Object>> result = handler.handleRuntimeException(ex, webRequest);

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertEquals("runtime error", result.getBody().get("message"));
    }

    @Test
    void handleIllegalArgumentException_returnsBadRequest() {
        IllegalArgumentException ex = new IllegalArgumentException("bad arg");

        ResponseEntity<Map<String, Object>> result = handler.handleIllegalArgumentException(ex, webRequest);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertEquals("bad arg", result.getBody().get("message"));
    }

    @Test
    void handleGlobalException_returnsInternalServerError() {
        Exception ex = new Exception("unexpected");

        ResponseEntity<Map<String, Object>> result = handler.handleGlobalException(ex, webRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        assertEquals("An unexpected error occurred", result.getBody().get("message"));
    }
}
