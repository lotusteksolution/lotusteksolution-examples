package com.example.invoice;

import java.math.BigDecimal;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final ObjectProvider<AuditLog> auditLog;

    public InvoiceController(InvoiceService invoiceService, ObjectProvider<AuditLog> auditLog) {
        this.invoiceService = invoiceService;
        this.auditLog = auditLog;
    }

    @GetMapping("/invoices/total")
    public BigDecimal total(@RequestParam BigDecimal net, @RequestParam String country) {
        BigDecimal total = invoiceService.total(net, country);
        auditLog.ifAvailable(log -> log.record("total " + total));
        return total;
    }
}
