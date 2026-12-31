package com.example.userservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import com.example.userservice.broken.LeakyWelcomeService;
import com.example.userservice.model.User;
import com.example.userservice.repository.NotificationRepository;
import com.example.userservice.repository.UserRepository;
import com.example.userservice.service.WelcomeService;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.LongFunction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class SharedFieldTest {

    @Autowired LeakyWelcomeService leaky;
    @Autowired WelcomeService fixed;
    @MockitoBean UserRepository users;
    @MockitoBean NotificationRepository notifications;

    @Test
    void fieldInServiceShowsAnaTheNameOfBen() throws Exception {
        assertThat(anaWhileBenIsServed(leaky::welcome)).isEqualTo("Hi Ben, unread messages: 3");
    }

    @Test
    void localVariableKeepsEachRequestApart() throws Exception {
        assertThat(anaWhileBenIsServed(fixed::welcome)).isEqualTo("Hi Ana, unread messages: 3");
    }

    /** Ana's request waits in its second query until Ben's request has finished. */
    private String anaWhileBenIsServed(LongFunction<String> welcome) throws Exception {
        var anaIsWaiting = new CountDownLatch(1);
        var benIsDone = new CountDownLatch(1);
        given(users.findById(1)).willReturn(Optional.of(new User(1, "Ana", "ana@example.com")));
        given(users.findById(2)).willReturn(Optional.of(new User(2, "Ben", "ben@example.com")));
        given(notifications.countFor(2)).willReturn(0);
        given(notifications.countFor(1)).willAnswer(call -> {
            anaIsWaiting.countDown();
            assertThat(benIsDone.await(5, TimeUnit.SECONDS)).isTrue();
            return 3;
        });

        var ana = CompletableFuture.supplyAsync(() -> welcome.apply(1));
        assertThat(anaIsWaiting.await(5, TimeUnit.SECONDS)).isTrue();
        assertThat(welcome.apply(2)).isEqualTo("Hi Ben, unread messages: 0");
        benIsDone.countDown();
        return ana.get(5, TimeUnit.SECONDS);
    }
}
