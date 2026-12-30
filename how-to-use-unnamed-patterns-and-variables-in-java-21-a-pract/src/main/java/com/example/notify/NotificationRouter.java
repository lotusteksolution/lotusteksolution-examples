package com.example.notify;

import com.example.notify.Notification.Email;
import com.example.notify.Notification.Push;
import com.example.notify.Notification.Sms;

public class NotificationRouter {

    /** Before: six variables that nobody reads. */
    public String describeVerbose(Notification notification) {
        return switch (notification) {
            case Email(String sender, String subject, String body) -> "Email from " + sender;
            case Sms(String sender, String message) -> "SMS from " + sender;
            case Push(String deviceId, String title, String body, var metadata) -> "Push to " + deviceId;
        };
    }

    /** After: only the values the code uses have a name. */
    public String describe(Notification notification) {
        return switch (notification) {
            case Email(String sender, _, _) -> "Email from " + sender;
            case Sms(String sender, _) -> "SMS from " + sender;
            case Push(String deviceId, _, _, _) -> "Push to " + deviceId;
        };
    }

    /** Still on Java 21? Type patterns need no underscore and no preview flag. */
    public String describeOnJava21(Notification notification) {
        return switch (notification) {
            case Email email -> "Email from " + email.sender();
            case Sms sms -> "SMS from " + sms.sender();
            case Push push -> "Push to " + push.deviceId();
        };
    }

    /** Only the type matters, and two types share one branch. No default on purpose. */
    public String queueFor(Notification notification) {
        return switch (notification) {
            case Email _ -> "bulk";
            case Sms _, Push _ -> "realtime";
        };
    }

    /** The guard belongs to the whole case label, not to the last pattern. */
    public String queueFor(Notification notification, boolean quietHours) {
        return switch (notification) {
            case Sms _, Push _ when quietHours -> "delayed";
            case Sms _, Push _ -> "realtime";
            case Email _ -> "bulk";
        };
    }
}
