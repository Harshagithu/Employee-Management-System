package com.ems.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "payroll")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Payroll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(nullable = false)
    private String month;

    @Column(name = "basic_pay", nullable = false)
    private Double basicPay;

    @Column(nullable = false)
    private Double deductions;

    @Column(name = "net_pay", nullable = false)
    private Double netPay;

    @Column(name = "generated_on")
    private LocalDate generatedOn;

    @PrePersist
    protected void onCreate() {
        generatedOn = LocalDate.now();
    }
}