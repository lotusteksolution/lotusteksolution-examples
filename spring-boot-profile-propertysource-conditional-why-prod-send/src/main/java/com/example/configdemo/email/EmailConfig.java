package com.example.configdemo.email;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

@Configuration(proxyBeanMethods = false)
public class EmailConfig {

    @Bean
    @ConditionalOnProperty(name = "email.sender", havingValue = "smtp")
    EmailSender smtpEmailSender(JavaMailSender mailSender, EmailProperties properties) {
        return new SmtpEmailSender(mailSender, properties);
    }

    // No matchIfMissing here: a missing setting must stop the app, not pick the fake sender.
    @Bean
    @ConditionalOnProperty(name = "email.sender", havingValue = "log")
    EmailSender logEmailSender(EmailProperties properties) {
        return new LogEmailSender(properties);
    }
}
