package com.example.scantrap.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories // scans com.example.scantrap.config only
public class JpaConfig {
}
