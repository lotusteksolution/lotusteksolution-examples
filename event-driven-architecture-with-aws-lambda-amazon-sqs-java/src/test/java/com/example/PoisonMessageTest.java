package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;

import org.junit.jupiter.api.Test;

class PoisonMessageTest {

    private final InMemoryOrderStore store = new InMemoryOrderStore();

    @Test
    void naiveHandlerSendsNineGoodMessagesToTheDeadLetterQueue() {
        FakeSqsTrigger trigger = triggerWithThirdMessageBroken(true);

        trigger.runUntilEmpty(new NaiveSqsEventHandler(store));

        assertEquals(10, trigger.deadLetterQueue.size());
        assertEquals(2, store.savedIds.size());                              // 7 good orders never saved
        assertEquals(5, Collections.frequency(store.attempts, "order-1"));   // and this one ran 5 times
    }

    @Test
    void withoutTheTriggerSettingTheBadMessageVanishes() {
        FakeSqsTrigger trigger = triggerWithThirdMessageBroken(false);

        trigger.runUntilEmpty(new SqsEventHandler(store));

        assertEquals(9, store.savedIds.size());
        assertTrue(trigger.deadLetterQueue.isEmpty());   // no retry, no dead letter: it is gone
    }

    @Test
    void partialBatchResponseIsolatesTheBadMessage() {
        FakeSqsTrigger trigger = triggerWithThirdMessageBroken(true);

        trigger.runUntilEmpty(new SqsEventHandler(store));

        assertEquals(9, store.savedIds.size());
        assertEquals(9, store.attempts.size());          // every good order ran exactly once
        assertEquals(1, trigger.deadLetterQueue.size());
        assertEquals("message-3", trigger.deadLetterQueue.get(0).getMessageId());
    }

    private static FakeSqsTrigger triggerWithThirdMessageBroken(boolean reportBatchItemFailures) {
        FakeSqsTrigger trigger = new FakeSqsTrigger(5, reportBatchItemFailures);
        for (int i = 1; i <= 10; i++) {
            trigger.send("message-" + i, i == 3
                    ? "{not json"
                    : "{\"orderId\":\"order-" + i + "\",\"customer\":\"Ana\",\"amountCents\":1999}");
        }
        return trigger;
    }
}
