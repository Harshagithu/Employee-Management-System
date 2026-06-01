package com.ems.controller;

import com.ems.entity.Employee;
import com.ems.entity.LeaveRequest;
import com.ems.entity.Payroll;
import com.ems.entity.User;
import com.ems.repository.LeaveRequestRepository;
import com.ems.repository.PayrollRepository;
import com.ems.service.EmployeeService;
import com.ems.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;
    private final EmployeeService employeeService;
    private final LeaveRequestRepository leaveRepository;
    private final PayrollRepository payrollRepository;

    public ProfileController(UserService userService,
                             EmployeeService employeeService,
                             LeaveRequestRepository leaveRepository,
                             PayrollRepository payrollRepository) {
        this.userService      = userService;
        this.employeeService  = employeeService;
        this.leaveRepository  = leaveRepository;
        this.payrollRepository = payrollRepository;
    }

    /* ── My Profile ─────────────────────────── */
    @GetMapping("/me")
    public String myProfile(Model model, Principal principal) {
        User user = userService.findByEmail(principal.getName());
        model.addAttribute("user", user);

        try {
            Employee emp = employeeService.findByEmail(principal.getName());
            model.addAttribute("employee", emp);

            // recent 5 leaves
            List<LeaveRequest> leaves = leaveRepository
                .findByEmployeeId(emp.getId());
            model.addAttribute("recentLeaves",
                leaves.size() > 5 ? leaves.subList(leaves.size() - 5, leaves.size()) : leaves);

            // recent 3 payslips
            List<Payroll> payrolls = payrollRepository
                .findByEmployeeId(emp.getId());
            model.addAttribute("recentPayrolls",
                payrolls.size() > 3 ? payrolls.subList(payrolls.size() - 3, payrolls.size()) : payrolls);

            // leave balance percentage (out of 18)
            int balance = emp.getLeaveBalance();
            int pct     = (int) Math.round((balance / 18.0) * 100);
            model.addAttribute("balancePct", pct);

        } catch (Exception e) {
            // user has no employee profile yet
            model.addAttribute("employee",      null);
            model.addAttribute("recentLeaves",  List.of());
            model.addAttribute("recentPayrolls", List.of());
            model.addAttribute("balancePct",    100);
        }

        model.addAttribute("activePage", "profile");
        return "profile/my-profile";
    }

}