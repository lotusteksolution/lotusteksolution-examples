package com.lotusteksolution.typeannotations;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class Newsletter {

    private final List<@NonNull String> emails = new ArrayList<>();

    public void subscribe(@Nullable String email) {
        if (email == null) {   // delete this check and -Pcheck-nulls fails the build
            return;
        }
        emails.add(email);
    }

    public List<@NonNull String> getEmails() {
        return emails;
    }
}
