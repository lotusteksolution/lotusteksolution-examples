package com.lotusteksolution.profiles;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("prod & prod-storage")
public class CloudStorageClient implements StorageClient {

    private final AppSettings settings;

    public CloudStorageClient(AppSettings settings) {
        this.settings = settings;
    }

    @Override
    public String describeTarget() {
        return "cloud:" + settings.storageBucket();
    }
}
