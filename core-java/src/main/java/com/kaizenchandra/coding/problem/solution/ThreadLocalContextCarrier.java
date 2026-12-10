package com.kaizenchandra.coding.problem.solution;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.*;

record RequestContext(
        String correlationId,
        String tenantId,
        Map<String, String> attributes) {

    public RequestContext {

        Objects.requireNonNull(correlationId);
        Objects.requireNonNull(tenantId);
        Objects.requireNonNull(attributes);

        if (correlationId.isBlank()
                || tenantId.isBlank()) {

            throw new IllegalArgumentException(
                    "Context identifiers must not be blank");
        }

        attributes = Map.copyOf(attributes);
    }
}


interface RequestContextCarrier {

    Optional<RequestContext> current();

    <T> T withContext(
            Optional<RequestContext> context,
            Callable<T> action)
            throws Exception;

    default <T> T withContext(
            RequestContext context,
            Callable<T> action)
            throws Exception {

        return withContext(
                Optional.of(context),
                action);
    }

    default RequestContext requireCurrent() {

        return current().orElseThrow(
                () -> new IllegalStateException(
                        "No request context is bound"));
    }

    default Runnable wrap(Runnable command) {

        Objects.requireNonNull(command);

        // Capture at submission, not execution.
        Optional<RequestContext> snapshot =
                current();

        return () -> {

            try {
                withContext(snapshot, () -> {

                    command.run();

                    return null;
                });

            } catch (RuntimeException | Error failure) {

                throw failure;

            } catch (Exception failure) {

                if (failure instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }

                throw new CompletionException(failure);
            }
        };
    }

    default Executor decorate(Executor delegate) {

        Objects.requireNonNull(delegate);

        return command ->
                delegate.execute(wrap(command));
    }
}

public final class ThreadLocalContextCarrier
        implements RequestContextCarrier {

    private final ThreadLocal<RequestContext> local =
            new ThreadLocal<>();

    @Override
    public Optional<RequestContext> current() {

        RequestContext value = local.get();

        if (value == null) {
            local.remove();
        }

        return Optional.ofNullable(value);
    }

    @Override
    public <T> T withContext(
            Optional<RequestContext> context,
            Callable<T> action)
            throws Exception {

        Objects.requireNonNull(context);
        Objects.requireNonNull(action);

        RequestContext previous =
                local.get();

        try {
            if (context.isPresent()) {

                local.set(context.get());

            } else {

                local.remove();
            }

            return action.call();

        } finally {

            if (previous == null) {

                local.remove();

            } else {

                local.set(previous);
            }
        }
    }

    static void completableFutureIntegration() throws Exception {

        var carrier = new ThreadLocalContextCarrier();

        var request = new RequestContext(
                "req-1001",
                "tenant-42",
                Map.of("region", "ap-south-1"));

        try (var workers = Executors.newFixedThreadPool(4)) {

            Executor contextualExecutor =
                    carrier.decorate(workers);

            String response = carrier.withContext(
                    request,
                    () -> CompletableFuture.supplyAsync(
                            () -> {

                                var context =
                                        carrier.requireCurrent();

                                return context.tenantId();

                            },
                            contextualExecutor
                    ).get(3, TimeUnit.SECONDS));

            System.out.println(response);
        }
    }
    static void structuredConcurrencyIntegration() throws Exception {
        var carrier = new ScopedValueContextCarrier();

        var scatterGather = new ScatterGather(10);

        var request = new RequestContext(
                "req-2001",
                "tenant-99",
                Map.of());

        List<String> results = carrier.withContext(
                request,
                () -> scatterGather.all(
                        List.<Callable<String>>of(

                                () -> carrier.requireCurrent()
                                        .correlationId(),

                                () -> carrier.requireCurrent()
                                        .tenantId()
                        ),
                        Duration.ofSeconds(3)));

        System.out.println(results);

    }

    static void main() throws Exception {
        completableFutureIntegration();
        structuredConcurrencyIntegration();
    }
}
