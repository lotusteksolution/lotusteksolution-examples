package com.example.account;

import lombok.Builder;
import lombok.Data;

/** The class most tutorials teach. It compiles, and it has three bugs. */
@Data
@Builder
public class LeakyAccount {
    private String email;
    private String apiToken;
    private Plan plan = Plan.FREE;
}
