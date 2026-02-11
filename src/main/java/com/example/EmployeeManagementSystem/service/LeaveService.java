package com.example.EmployeeManagementSystem.service;

import com.example.EmployeeManagementSystem.entity.Leave;
import com.example.EmployeeManagementSystem.exception.LeaveNotFoundException;
import com.example.EmployeeManagementSystem.repository.LeaveRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final NotificationService notificationService;

    public LeaveService(LeaveRepository leaveRepository, NotificationService notificationService) {
        this.leaveRepository = leaveRepository;
        this.notificationService = notificationService;
    }

    public List<Leave> getAllLeaves() {
        return leaveRepository.findAll();
    }

    public Optional<Leave> getLeaveById(Long id) {
        return leaveRepository.findById(id);
    }

    public List<Leave> getLeavesByEmployee(Long employeeId) {
        return leaveRepository.findByEmployeeId(employeeId);
    }

    public Leave saveLeave(Leave leave) {
        leave.setCreationTimestamp(LocalDateTime.now());
        leave.setStatus(Leave.LeaveStatus.PENDING); // default to PENDING
        return leaveRepository.save(leave);
    }

    public Leave updateLeave(Long id, Leave leaveDetails) {
        Optional<Leave> optionalLeave = leaveRepository.findById(id);
        if (optionalLeave.isPresent()) {
            Leave leave = optionalLeave.get();
            leave.setEmployee(leaveDetails.getEmployee());
            leave.setStartDate(leaveDetails.getStartDate());
            leave.setEndDate(leaveDetails.getEndDate());
            leave.setReason(leaveDetails.getReason());
            // Status update separately
            return leaveRepository.save(leave);
        } else {
            throw new LeaveNotFoundException("Leave not found with id: " + id);
        }
    }

    public Leave updateLeaveStatus(Long id, Leave.LeaveStatus status) {
        Optional<Leave> optionalLeave = leaveRepository.findById(id);
        if (optionalLeave.isPresent()) {
            Leave leave = optionalLeave.get();
            leave.setStatus(status);
            Leave updatedLeave = leaveRepository.save(leave);
            notificationService.sendLeaveStatusNotification(updatedLeave);
            return updatedLeave;
        } else {
            throw new LeaveNotFoundException("Leave not found with id: " + id);
        }
    }

    public void deleteLeave(Long id) {
        leaveRepository.deleteById(id);
    }
}
