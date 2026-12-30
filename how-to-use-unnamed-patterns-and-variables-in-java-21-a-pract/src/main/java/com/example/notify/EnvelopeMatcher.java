package com.example.notify;

import com.example.notify.Notification.Email;

/** Four patterns that look alike. Only the last one checks the content. */
public class EnvelopeMatcher {

    public boolean matchesUnnamedPattern(Object value) {
        return value instanceof Envelope(_,_);
    }

    public boolean matchesVar(Object value) {
        return value instanceof Envelope(_,var _);
    }

    public boolean matchesDeclaredType(Object value) {
        return value instanceof Envelope(_,Notification _);
    }

    public boolean matchesEmailOnly(Object value) {
        return value instanceof Envelope(_,Email _);
    }
}
