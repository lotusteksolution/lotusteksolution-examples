package com.example.notify;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.notify.Notification.Email;
import com.example.notify.Notification.Push;
import com.example.notify.Notification.Sms;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class NotificationRouterTest {

    private final NotificationRouter router = new NotificationRouter();
    private final Notification email = new Email("billing@example.com", "Invoice", "Hello");
    private final Notification sms = new Sms("+15550100", "Your code is 1234");
    private final Notification push = new Push("device-7", "Sale", "Today only", Map.of("ttl", 60));

    @Test
    void allThreeVersionsGiveTheSameResult() {
        for (Notification n : List.of(email, sms, push)) {
            assertEquals(router.describeVerbose(n), router.describe(n));
            assertEquals(router.describeOnJava21(n), router.describe(n));
        }
        assertEquals("Push to device-7", router.describe(push));
    }

    @Test
    void twoTypesShareOneBranch() {
        assertEquals("bulk", router.queueFor(email));
        assertEquals("realtime", router.queueFor(sms));
        assertEquals("realtime", router.queueFor(push));
    }

    @Test
    void guardAppliesToEveryPatternInTheLabel() {
        assertEquals("delayed", router.queueFor(sms, true));
        assertEquals("delayed", router.queueFor(push, true));
        assertEquals("realtime", router.queueFor(sms, false));
        assertEquals("bulk", router.queueFor(email, true));
    }
}
