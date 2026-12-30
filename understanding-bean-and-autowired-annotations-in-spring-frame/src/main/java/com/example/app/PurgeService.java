package com.example.app;

import com.example.userlib.UserRepository;

/** Built by a @Bean method in AppConfig, so it needs no Spring annotations at all. */
public class PurgeService {

    private final UserRepository userRepository;
    private final int batchSize;

    public PurgeService(UserRepository userRepository, int batchSize) {
        this.userRepository = userRepository;
        this.batchSize = batchSize;
    }

    public String nextBatch() {
        return "To purge: " + userRepository.findAll().stream().limit(batchSize).toList();
    }
}
