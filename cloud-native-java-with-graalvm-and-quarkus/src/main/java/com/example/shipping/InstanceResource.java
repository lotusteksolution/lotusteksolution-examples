package com.example.shipping;

import java.time.Instant;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

import io.quarkus.runtime.Startup;

@Path("/instance")
@ApplicationScoped
@Startup
public class InstanceResource {

    // Not static: a static field would be filled in during the native build.
    private final Instant startedAt = Instant.now();

    @GET
    public InstanceInfo info() {
        return new InstanceInfo(startedAt);
    }

    public record InstanceInfo(Instant startedAt) {
    }
}
