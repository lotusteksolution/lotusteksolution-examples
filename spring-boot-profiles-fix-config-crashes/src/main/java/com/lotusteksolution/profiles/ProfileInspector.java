package com.lotusteksolution.profiles;

import java.util.List;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;

@Component
public class ProfileInspector {

    private final Environment environment;

    public ProfileInspector(Environment environment) {
        this.environment = environment;
    }

    public List<String> activeProfiles() {
        return List.of(environment.getActiveProfiles());
    }

    public List<String> effectiveProfiles() {
        String[] active = environment.getActiveProfiles();
        return active.length > 0
                ? List.of(active)
                : List.of(environment.getDefaultProfiles());
    }

    public boolean matches(String expression) {
        return environment.acceptsProfiles(Profiles.of(expression));
    }
}
