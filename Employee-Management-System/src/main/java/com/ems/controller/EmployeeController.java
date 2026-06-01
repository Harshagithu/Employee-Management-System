package com.ems.controller;

import com.ems.repository.DepartmentRepository;
import com.ems.repository.UserRepository;
import com.ems.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("employees",   employeeService.getAllEmployees());
        model.addAttribute("users",       userRepository.findAll());
        model.addAttribute("departments", departmentRepository.findAll());
        return "employee/list";
    }

    @PostMapping
    public String create(@RequestParam Long userId,
                         @RequestParam(required = false) Long departmentId,
                         @RequestParam String designation,
                         @RequestParam Double salary,
                         @RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOfJoining,
                         RedirectAttributes ra) {
        try {
            employeeService.create(userId, departmentId, designation, salary, dateOfJoining);
            ra.addFlashAttribute("success", "Employee added successfully.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/employees";
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id,
                         @RequestParam(required = false) Long departmentId,
                         @RequestParam String designation,
                         @RequestParam Double salary,
                         @RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOfJoining,
                         RedirectAttributes ra) {
        try {
            employeeService.update(id, departmentId, designation, salary, dateOfJoining);
            ra.addFlashAttribute("success", "Employee updated.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/employees";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            employeeService.delete(id);
            ra.addFlashAttribute("success", "Employee removed.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/employees";
    }
}