package com.example.payments;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class PaymentApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentApplication.class, args);
    }

    @Bean
    CommandLineRunner demo(CheckoutService checkout, SubscriptionService subscriptions,
            DepositService deposits, InvoiceService invoices, PaymentRouter router) {
        return args -> {
            System.out.println("checkout:     " + checkout.checkout(new BigDecimal("100.00")));
            System.out.println("subscription: " + subscriptions.renew(new BigDecimal("200.00")));
            System.out.println("deposit:      " + deposits.holdDeposit(new BigDecimal("300.00")));
            System.out.println("invoice:      " + invoices.payInvoice(new BigDecimal("400.00")));
            System.out.println("router:       " + router.pay("payPal", new BigDecimal("500.00")));
        };
    }
}
