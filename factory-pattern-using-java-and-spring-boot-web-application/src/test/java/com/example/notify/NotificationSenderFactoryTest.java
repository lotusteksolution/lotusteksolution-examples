package com.example.notify;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.stereotype.Component;

class NotificationSenderFactoryTest {

    private final EmailSender email = new EmailSender("noreply@example.com");
    private final SmsSender sms = new SmsSender();
    private final PushSender push = new PushSender();

    @Test
    void returnsTheSenderForEachChannel() {
        var factory = new NotificationSenderFactory(List.of(email, sms, push));

        assertThat(factory.get(Channel.EMAIL)).isSameAs(email);
        assertThat(factory.get(Channel.SMS)).isSameAs(sms);
        assertThat(factory.get(Channel.PUSH)).isSameAs(push);
    }

    @Test
    void rejectsTwoSendersForOneChannel() {
        assertThatThrownBy(() -> new NotificationSenderFactory(List.of(email, sms, push, new SmsSender())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageStartingWith("Two senders for SMS");
    }

    @Test
    void rejectsAChannelWithoutASender() {
        assertThatThrownBy(() -> new NotificationSenderFactory(List.of(email, sms)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("No sender for [PUSH]");
    }

    @Test
    void appDoesNotStartWhenASenderIsMissing() {
        new ApplicationContextRunner()
                .withPropertyValues("notify.email.from=noreply@example.com")
                .withUserConfiguration(EmailSender.class, SmsSender.class, NotificationSenderFactory.class)
                .run(context -> assertThat(context).getFailure()
                        .rootCause().hasMessage("No sender for [PUSH]"));
    }

    @Test
    void channelMethodSurvivesAProxyButAnnotationsOnGetClassDoNot() {
        var proxyFactory = new ProxyFactory(sms);
        proxyFactory.setProxyTargetClass(true); // what @Async, @Transactional and friends do in Boot
        var proxy = (NotificationSender) proxyFactory.getProxy();

        assertThat(proxy.channel()).isEqualTo(Channel.SMS);
        assertThat(sms.getClass().getDeclaredAnnotation(Component.class)).isNotNull();
        assertThat(proxy.getClass().getDeclaredAnnotation(Component.class)).isNull();
    }

    @Test
    void parsingIgnoresTheServerLocale() {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertThat("email".toUpperCase()).isNotEqualTo("EMAIL");
            assertThat(Channel.from("email")).isEqualTo(Channel.EMAIL);
        } finally {
            Locale.setDefault(original);
        }
    }
}
