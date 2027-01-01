package com.lotusteksolution.profiles;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
public class LocalStorageClient implements StorageClient {

    private final AppSettings settings;

    public LocalStorageClient(AppSettings settings) {
        this.settings = settings;
    }

    @Override
    public String describeTarget() {
        return "local:" + settings.storageBucket();
    }
}
