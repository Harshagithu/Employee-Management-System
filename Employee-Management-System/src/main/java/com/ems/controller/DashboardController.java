package com.ems.controller;

import com.ems.entity.Employee;
import com.ems.entity.LeaveStatus;
import com.ems.repository.*;
import com.ems.service.EmployeeService;
import com.ems.service.LeaveService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final LeaveRequestRepository leaveRepository;
    private final PayrollRepository payrollRepository;
    private final LeaveService leaveService;
    private final EmployeeService employeeService;

    public DashboardController(EmployeeRepository employeeRepository,
                               DepartmentRepository departmentRepository,
                               LeaveRequestRepository leaveRepository,
                               PayrollRepository payrollRepository,
                               LeaveService leaveService,
                               EmployeeService employeeService) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.leaveRepository = leaveRepository;
        this.payrollRepository = payrollRepository;
        this.leaveService = leaveService;
        this.employeeService = employeeService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {

        // ── Stat cards ──────────────────────────────
        model.addAttribute("totalEmployees",   employeeRepository.count());
        model.addAttribute("totalDepartments", departmentRepository.count());
        model.addAttribute("pendingLeaves",    leaveRepository.findByStatus(LeaveStatus.PENDING).size());
        model.addAttribute("totalPayrolls",    payrollRepository.count());

        // ── Recent employees ─────────────────────────
        List<Employee> all = employeeService.getAllEmployees();
        model.addAttribute("recentEmployees",
            all.size() > 5 ? all.subList(all.size() - 5, all.size()) : all);

        // ── Pending leave list ────────────────────────
        model.addAttribute("pendingLeaveList", leaveService.getPendingLeaves());

        // ── Chart 1: Employees per Department ────────
        Map<String, Long> empPerDept = new LinkedHashMap<>();
        departmentRepository.findAll().forEach(dept -> {
            long count = employeeRepository.findAll().stream()
                .filter(e -> e.getDepartment() != null
                          && e.getDepartment().getId().equals(dept.getId()))
                .count();
            empPerDept.put(dept.getName(), count);
        });
        // employees with no department
        long noDept = employeeRepository.findAll().stream()
            .filter(e -> e.getDepartment() == null).count();
        if (noDept > 0) empPerDept.put("Unassigned", noDept);

        model.addAttribute("deptLabels", empPerDept.keySet());
        model.addAttribute("deptCounts", empPerDept.values());

        // ── Chart 2: Leave Status Breakdown ──────────
        long pending  = leaveRepository.findByStatus(LeaveStatus.PENDING).size();
        long approved = leaveRepository.findByStatus(LeaveStatus.APPROVED).size();
        long rejected = leaveRepository.findByStatus(LeaveStatus.REJECTED).size();

        model.addAttribute("leavePending",  pending);
        model.addAttribute("leaveApproved", approved);
        model.addAttribute("leaveRejected", rejected);

        return "dashboard/index";
    }
}