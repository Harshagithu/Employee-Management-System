package com.ems.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ems.entity.Payroll;
import com.ems.service.EmployeeService;
import com.ems.service.PayrollService;

import lombok.RequiredArgsConstructor;
@Controller
@RequestMapping("/payroll")
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService payrollService;
    private final EmployeeService employeeService;
    
    @GetMapping
    public String list(Model model, Authentication auth) {
        boolean isAdminOrHr = auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")
                       || a.getAuthority().equals("ROLE_HR"));

        var payrolls = isAdminOrHr
            ? payrollService.getAll()
            : payrollService.getMyPayroll(auth.getName());

        double totalNet        = payrolls.stream().mapToDouble(p -> p.getNetPay()).sum();
        double totalDeductions = payrolls.stream().mapToDouble(p -> p.getDeductions()).sum();

        model.addAttribute("payrolls",        payrolls);
        model.addAttribute("totalNetPay",     totalNet);
        model.addAttribute("totalDeductions", totalDeductions);
        model.addAttribute("employees",       employeeService.getAllEmployees());
        return "payroll/list";
    }

    @PostMapping("/generate")
    public String generate(@RequestParam Long employeeId, RedirectAttributes ra) {
        try {
            payrollService.generate(employeeId);
            ra.addFlashAttribute("success", "Payroll generated.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/payroll";
    }
    
    @GetMapping("/slip/{id}")
    public String viewSlip(@PathVariable Long id, Model model) {
        Payroll payroll = payrollService.getById(id);
        model.addAttribute("payroll", payroll);
        return "payroll/slip";
    }
    
    @GetMapping("/my-payslips")
    public String myPayslips(Model model, Authentication auth) {
        List<Payroll> payrolls = payrollService.getMyPayroll(auth.getName());

        double totalEarned     = payrolls.stream().mapToDouble(Payroll::getNetPay).sum();
        double totalDeductions = payrolls.stream().mapToDouble(Payroll::getDeductions).sum();

        model.addAttribute("payrolls",        payrolls);
        model.addAttribute("totalEarned",     totalEarned);
        model.addAttribute("totalDeductions", totalDeductions);
        model.addAttribute("activePage",      "mypayslips");
        return "payroll/my-payslips";
    }
    
    
}