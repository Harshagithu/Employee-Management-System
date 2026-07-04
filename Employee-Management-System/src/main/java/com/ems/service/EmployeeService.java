package com.ems.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.ems.entity.Department;
import com.ems.entity.Employee;
import com.ems.entity.LeaveRequest;
import com.ems.entity.Payroll;
import com.ems.entity.User;
import com.ems.repository.DepartmentRepository;
import com.ems.repository.EmployeeRepository;
import com.ems.repository.LeaveRequestRepository;
import com.ems.repository.PayrollRepository;
import com.ems.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final PayrollRepository payrollRepository;
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Employee getById(Long id) {
        return employeeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Employee not found: " + id));
    }

    public Employee findByEmail(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));
        return employeeRepository.findByUserId(user.getId())
            .orElseThrow(() -> new RuntimeException("Employee profile not found"));
    }

    public Employee create(Long userId, Long deptId, String designation,
                           Double salary, LocalDate doj) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        Department dept = null;
        if (deptId != null) {
            dept = departmentRepository.findById(deptId).orElse(null);
        }
        Employee emp = Employee.builder()
            .user(user).department(dept).designation(designation)
            .salary(salary).dateOfJoining(doj).build();
        return employeeRepository.save(emp);
    }

    public Employee update(Long id, Long deptId, String designation,
                           Double salary, LocalDate doj) {
        Employee emp = getById(id);
        if (deptId != null) {
            departmentRepository.findById(deptId).ifPresent(emp::setDepartment);
        }
        emp.setDesignation(designation);
        emp.setSalary(salary);
        if (doj != null) emp.setDateOfJoining(doj);
        return employeeRepository.save(emp);
    }

    @Transactional
    public void delete(Long id) {
        Employee employee = getById(id);

        // Step 1 — delete all leave requests for this employee
        List<LeaveRequest> leaves = leaveRequestRepository
            .findByEmployeeId(employee.getId());
        leaveRequestRepository.deleteAll(leaves);

        // Step 2 — delete all payroll records for this employee
        List<Payroll> payrolls = payrollRepository
            .findByEmployeeId(employee.getId());
        payrollRepository.deleteAll(payrolls);

        // Step 3 — delete the employee record
        employeeRepository.delete(employee);

        // Step 4 — delete the linked user account
        userRepository.delete(employee.getUser());
    }
}