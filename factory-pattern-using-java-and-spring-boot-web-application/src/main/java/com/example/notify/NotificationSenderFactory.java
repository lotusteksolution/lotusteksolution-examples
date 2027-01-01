package com.example.notify;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class NotificationSenderFactory {

    private final Map<Channel, NotificationSender> senders = new EnumMap<>(Channel.class);

    public NotificationSenderFactory(List<NotificationSender> beans) {
        for (NotificationSender bean : beans) {
            NotificationSender existing = senders.putIfAbsent(bean.channel(), bean);
            if (existing != null) {
                throw new IllegalStateException("Two senders for " + bean.channel() + ": "
                        + existing.getClass().getName() + " and " + bean.getClass().getName());
            }
        }

        Set<Channel> missing = EnumSet.allOf(Channel.class);
        missing.removeAll(senders.keySet());
        if (!missing.isEmpty()) {
            throw new IllegalStateException("No sender for " + missing);
        }
    }

    public NotificationSender get(Channel channel) {
        return senders.get(channel);
    }
}
