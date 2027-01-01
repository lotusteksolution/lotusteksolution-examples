package com.example.employees;

import java.math.BigDecimal;

public record EmployeeRank(String name, String department, BigDecimal salary, long position) {
}
