package com.lotusteksolution.typeannotations;

import java.util.List;
import java.util.Map;

public class Customer {

    private final @NonNull String name;
    private final List<@NonNull String> emails;
    private final Map<@NonNull String, List<@NonNull String>> tagsByGroup;

    public Customer(String name, List<String> emails, Map<String, List<String>> tagsByGroup) {
        this.name = name;
        this.emails = emails;
        this.tagsByGroup = tagsByGroup;
    }

    public @NonNull String getName() {
        return name;
    }

    public List<@NonNull String> getEmails() {
        return emails;
    }

    public Map<@NonNull String, List<@NonNull String>> getTagsByGroup() {
        return tagsByGroup;
    }
}
