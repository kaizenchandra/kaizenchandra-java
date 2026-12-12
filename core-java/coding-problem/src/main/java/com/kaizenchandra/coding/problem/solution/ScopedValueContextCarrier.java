package com.kaizenchandra.coding.problem.solution;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Callable;

public final class ScopedValueContextCarrier
        implements RequestContextCarrier {

    private final ScopedValue<Optional<RequestContext>>
            contextKey = ScopedValue.newInstance();

    @Override
    public Optional<RequestContext> current() {

        return contextKey.isBound()
                ? contextKey.get()
                : Optional.empty();
    }

    @Override
    public <T> T withContext(
            Optional<RequestContext> context,
            Callable<T> action)
            throws Exception {

        Objects.requireNonNull(context);
        Objects.requireNonNull(action);

        return ScopedValue
                .where(contextKey, context)
                .call(action::call);
    }
}