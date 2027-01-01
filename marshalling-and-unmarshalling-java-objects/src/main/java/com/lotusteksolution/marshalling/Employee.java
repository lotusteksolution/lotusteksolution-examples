package com.lotusteksolution.marshalling;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;

public record Employee(
        @JsonProperty("employee_id") long id,
        String name,
        double salary,
        LocalDate hiredOn,
        @JsonIgnore String internalNote
) {}
