package com.example.modifying;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "departments")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(precision = 12, scale = 2)
    private BigDecimal salaryBudget;

    protected Department() {
    }

    public Department(String name, BigDecimal salaryBudget) {
        this.name = name;
        this.salaryBudget = salaryBudget;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getSalaryBudget() {
        return salaryBudget;
    }

    public void setSalaryBudget(BigDecimal salaryBudget) {
        this.salaryBudget = salaryBudget;
    }
}
