package com.ems.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ems.entity.Employee;
import com.ems.entity.LeaveRequest;
import com.ems.entity.LeaveStatus;
import com.ems.entity.User;
import com.ems.repository.EmployeeRepository;
import com.ems.repository.LeaveRequestRepository;
import com.ems.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class LeaveService {

    private final LeaveRequestRepository leaveRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    public LeaveService(LeaveRequestRepository leaveRepository,
                        EmployeeRepository employeeRepository,
                        UserRepository userRepository) {
        this.leaveRepository    = leaveRepository;
        this.employeeRepository = employeeRepository;
        this.userRepository     = userRepository;
    }

    public LeaveRequest apply(String email, LocalDate from, LocalDate to, String reason) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
        Employee employee = employeeRepository.findByUserId(user.getId())
            .orElseThrow(() -> new RuntimeException("Employee profile not found. "
                + "Please ask Admin to create your employee profile first."));

        if (to.isBefore(from)) {
            throw new RuntimeException("To date cannot be before From date.");
        }

        long daysRequested = ChronoUnit.DAYS.between(from, to) + 1;

        if (employee.getLeaveBalance() < daysRequested) {
            throw new RuntimeException("Insufficient leave balance. Available: "
                + employee.getLeaveBalance() + " days, Requested: " + daysRequested + " days.");
        }

        return leaveRepository.save(
            LeaveRequest.builder()
                .employee(employee)
                .fromDate(from)
                .toDate(to)
                .reason(reason)
                .status(LeaveStatus.PENDING)
                .build()
        );
    }

    public List<LeaveRequest> getMyLeaves(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
        Employee emp = employeeRepository.findByUserId(user.getId())
            .orElse(null);
        if (emp == null) return List.of();
        return leaveRepository.findByEmployeeId(emp.getId());
    }

    public List<LeaveRequest> getPendingLeaves() {
        return leaveRepository.findByStatus(LeaveStatus.PENDING);
    }

    public List<LeaveRequest> getAllLeaves() {
        return leaveRepository.findAll();
    }

    @Transactional
    public void approve(Long id) {
        LeaveRequest leave = leaveRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Leave request not found"));

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new RuntimeException("Only PENDING requests can be approved.");
        }

        long days = ChronoUnit.DAYS.between(leave.getFromDate(), leave.getToDate()) + 1;
        Employee emp = leave.getEmployee();

        if (emp.getLeaveBalance() < days) {
            throw new RuntimeException("Employee has insufficient leave balance ("
                + emp.getLeaveBalance() + " days left).");
        }

        emp.setLeaveBalance(emp.getLeaveBalance() - (int) days);
        employeeRepository.save(emp);

        leave.setStatus(LeaveStatus.APPROVED);
        leaveRepository.save(leave);
    }

    public void reject(Long id) {
        LeaveRequest leave = leaveRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Leave request not found"));

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new RuntimeException("Only PENDING requests can be rejected.");
        }

        leave.setStatus(LeaveStatus.REJECTED);
        leaveRepository.save(leave);
    }

    public int getLeaveBalance(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
        Employee emp = employeeRepository.findByUserId(user.getId())
            .orElse(null);
        if (emp == null) return 0;
        return emp.getLeaveBalance();
    }
    
    @Transactional
    public void cancel(Long id, String email) {
        LeaveRequest leave = leaveRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Leave request not found."));

        // make sure it belongs to this employee
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found."));
        Employee emp = employeeRepository.findByUserId(user.getId())
            .orElseThrow(() -> new RuntimeException("Employee not found."));

        if (!leave.getEmployee().getId().equals(emp.getId())) {
            throw new RuntimeException("You can only cancel your own leave requests.");
        }

        if (leave.getStatus() == LeaveStatus.REJECTED) {
            throw new RuntimeException("Rejected leaves cannot be cancelled.");
        }

        // if already approved — restore the balance
        if (leave.getStatus() == LeaveStatus.APPROVED) {
            long days = java.time.temporal.ChronoUnit.DAYS
                .between(leave.getFromDate(), leave.getToDate()) + 1;
            emp.setLeaveBalance(emp.getLeaveBalance() + (int) days);
            employeeRepository.save(emp);
        }

        leaveRepository.delete(leave);
    }
    
    @Transactional
    public void cancelByAdmin(Long id) {
        LeaveRequest leave = leaveRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Leave request not found."));

        // if APPROVED — restore the leave balance back to employee
        if (leave.getStatus() == LeaveStatus.APPROVED) {
            long days = java.time.temporal.ChronoUnit.DAYS
                .between(leave.getFromDate(), leave.getToDate()) + 1;
            Employee emp = leave.getEmployee();
            emp.setLeaveBalance(emp.getLeaveBalance() + (int) days);
            employeeRepository.save(emp);
        }

        leaveRepository.delete(leave);
    }

}