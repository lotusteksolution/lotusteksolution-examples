package com.example.account;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import lombok.ToString;

@Getter
@Builder
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Account {

    @EqualsAndHashCode.Include
    @NonNull
    private final String id;

    @Setter
    @NonNull
    private String email;

    @ToString.Exclude
    private final String apiToken;

    @Setter
    @Builder.Default
    private Plan plan = Plan.FREE;
}
