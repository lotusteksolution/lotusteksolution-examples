package com.lotustek.loom;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class RequestContextService {

    public record RequestContext(String traceId, String tenantId) {
    }

    private static final ScopedValue<RequestContext> CURRENT_REQUEST = ScopedValue.newInstance();

    public List<String> handleBatch(List<RequestContext> requests) throws InterruptedException, ExecutionException {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> futures = new ArrayList<>(requests.size());
            for (RequestContext ctx : requests) {
                futures.add(executor.submit(() ->
                        ScopedValue.where(CURRENT_REQUEST, ctx).call(this::buildAuditLine)));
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

    private String buildAuditLine() {
        // Deep callees read the immutable binding without extra method parameters.
        RequestContext ctx = CURRENT_REQUEST.get();
        return ctx.tenantId() + ":" + ctx.traceId() + ":virtual=" + Thread.currentThread().isVirtual();
    }
}
