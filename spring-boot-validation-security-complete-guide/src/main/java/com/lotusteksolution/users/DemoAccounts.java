package com.lotusteksolution.users;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

/** Logins for trying the demo with curl. {noop} means plain text: never do this outside a demo. */
@Configuration
public class DemoAccounts {

    @Bean
    UserDetailsService userDetailsService() {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin@example.com").password("{noop}demo").roles("ADMIN").build(),
                User.withUsername("support@example.com").password("{noop}demo").roles("SUPPORT").build(),
                User.withUsername("ana@example.com").password("{noop}demo").roles("USER").build());
    }
}
