package com.example.shop.notification;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.verify;

import java.util.UUID;

import com.example.shop.order.OrderPlaced;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@ApplicationModuleTest
class NotificationModuleTests {

    @MockitoBean EmailSender email;

    @Test
    void sendsAConfirmationWhenAnOrderIsPlaced(Scenario scenario) {
        UUID id = UUID.randomUUID();

        scenario.publish(new OrderPlaced(id, "ann@example.com"))
                .andWaitForStateChange(() -> mockingDetails(email).getInvocations(), calls -> !calls.isEmpty())
                .andVerify(calls -> verify(email).send(eq("ann@example.com"), contains(id.toString())));
    }
}
