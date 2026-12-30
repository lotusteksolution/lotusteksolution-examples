package com.example.configdemo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.configdemo.email.EmailSender;
import com.example.configdemo.email.LogEmailSender;
import com.example.configdemo.email.SmtpEmailSender;
import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetupTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

class EnvironmentTest {

    private static ConfigurableApplicationContext start(String... args) {
        return SpringApplication.run(ConfigDemoApplication.class, args);
    }

    @Test
    void devOnlyLogsTheEmail() {
        try (var context = start("--spring.profiles.active=dev")) {
            assertThat(context.getBean(EmailSender.class)).isInstanceOf(LogEmailSender.class);
        }
    }

    @Test
    void prodReallySendsTheEmail() throws Exception {
        GreenMail smtpServer = new GreenMail(ServerSetupTest.SMTP.dynamicPort());
        smtpServer.start();
        try (var context = start("--spring.profiles.active=prod",
                "--spring.mail.host=localhost",
                "--spring.mail.port=" + smtpServer.getSmtp().getPort())) {

            assertThat(context.getBean(EmailSender.class)).isInstanceOf(SmtpEmailSender.class);
            assertThat(smtpServer.getReceivedMessages()).hasSize(1);
            assertThat(smtpServer.getReceivedMessages()[0].getSubject()).isEqualTo("Welcome");
        } finally {
            smtpServer.stop();
        }
    }

    @Test
    void misspelledProfileStopsTheApp() {
        assertThatThrownBy(() -> start("--spring.profiles.active=production"))
                .hasRootCauseInstanceOf(NoSuchBeanDefinitionException.class)
                .hasMessageContaining("EmailSender");
    }

    @Test
    void misspelledSenderStopsTheApp() {
        assertThatThrownBy(() -> start("--spring.profiles.active=prod", "--email.sender=smpt"))
                .hasRootCauseInstanceOf(NoSuchBeanDefinitionException.class)
                .hasMessageContaining("EmailSender");
    }

    @Test
    void badFromAddressStopsTheApp() {
        assertThatThrownBy(() -> start("--spring.profiles.active=dev", "--email.from=nobody"))
                .rootCause()
                .hasMessageContaining("well-formed email address");
    }
}
