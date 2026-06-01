package com.ems.controller;

import java.security.Principal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ems.service.LeaveService;

@Controller
@RequestMapping("/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @GetMapping
    public String list(Model model, Principal principal) {
        model.addAttribute("myLeaves",         leaveService.getMyLeaves(principal.getName()));
        model.addAttribute("pendingLeaveList", leaveService.getPendingLeaves());
        model.addAttribute("pendingCount",     leaveService.getPendingLeaves().size());
        model.addAttribute("allLeaves",        leaveService.getAllLeaves());

        // leave balance — safely get, show 0 if no employee profile
        int balance = leaveService.getLeaveBalance(principal.getName());
        model.addAttribute("leaveBalance", balance);

        return "leave/list";
    }

    @PostMapping("/apply")
    public String apply(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam String reason,
            Principal principal,
            RedirectAttributes ra) {
        try {
            leaveService.apply(principal.getName(), fromDate, toDate, reason);
            ra.addFlashAttribute("success", "Leave request submitted successfully.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/leaves";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes ra) {
        try {
            leaveService.approve(id);
            ra.addFlashAttribute("success", "Leave approved successfully.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/leaves";
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes ra) {
        try {
            leaveService.reject(id);
            ra.addFlashAttribute("success", "Leave rejected.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/leaves";
    }
    
    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id,
                         Principal principal,
                         RedirectAttributes ra) {
        try {
            leaveService.cancel(id, principal.getName());
            ra.addFlashAttribute("success", "Leave request cancelled successfully.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/leaves";
    }
    
}