package com.ems.service;

import com.ems.entity.*;
import com.ems.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    private static final double DEDUCTION_RATE = 0.12;

    public Payroll generate(Long employeeId) {
        Employee emp = employeeRepository.findById(employeeId)
            .orElseThrow(() -> new RuntimeException("Employee not found"));
        String month = YearMonth.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        if (payrollRepository.existsByEmployeeIdAndMonth(employeeId, month)) {
            throw new RuntimeException(
                "Payroll for " + emp.getUser().getName() + " already generated for " + month + ".");
        }
        double basic = emp.getSalary();
        double deductions = basic * DEDUCTION_RATE;
        Payroll p = Payroll.builder()
            .employee(emp).month(month).basicPay(basic)
            .deductions(deductions).netPay(basic - deductions).build();
        return payrollRepository.save(p);
    }

    public List<Payroll> getMyPayroll(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

        // safely find employee — return empty list if no profile
        Employee emp = employeeRepository.findByUserId(user.getId())
            .orElse(null);

        if (emp == null) return List.of();

        return payrollRepository.findByEmployeeId(emp.getId())
            .stream()
            .filter(p -> p != null && p.getId() != null)
            .toList();
    }

    public List<Payroll> getAll() {
        return payrollRepository.findAll()
            .stream()
            .filter(p -> p != null && p.getId() != null)
            .toList();
    }

    
    public Payroll getById(Long id) {
        return payrollRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Payroll record not found: " + id));
    }
}