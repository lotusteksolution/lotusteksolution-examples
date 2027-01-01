package com.lotustek.loom;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class RequestContextService {

    public record RequestContext(String requestId, String tenant) {}

    private static final ScopedValue<RequestContext> CURRENT_REQUEST = ScopedValue.newInstance();

    public List<String> handleRequests(List<RequestContext> requests)
            throws InterruptedException, ExecutionException {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> futures = new ArrayList<>(requests.size());
            for (RequestContext context : requests) {
                futures.add(executor.submit(() ->
                        ScopedValue.where(CURRENT_REQUEST, context).call(this::buildAuditLine)));
            }

            List<String> lines = new ArrayList<>(requests.size());
            for (Future<String> future : futures) {
                lines.add(future.get());
            }
            return lines;
        }
    }

    public boolean isContextBound() {
        return CURRENT_REQUEST.isBound();
    }

    private String buildAuditLine() throws InterruptedException {
        Thread.sleep(10);
        RequestContext ctx = CURRENT_REQUEST.get();
        return ctx.tenant() + ":" + ctx.requestId();
    }
}
