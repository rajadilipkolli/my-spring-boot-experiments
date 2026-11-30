package com.example.multitenancy.config.multitenant;

import java.util.Objects;
import java.util.concurrent.Callable;
import org.jspecify.annotations.Nullable;

public final class TenantContext {

    public static final ScopedValue<String> TENANT_SCOPE = ScopedValue.newInstance();
    private static final ThreadLocal<String> FALLBACK_THREAD_LOCAL = new ThreadLocal<>();

    private TenantContext() {}

    public static String getTenant() {
        if (TENANT_SCOPE.isBound()) {
            return TENANT_SCOPE.get();
        }
        String fallback = FALLBACK_THREAD_LOCAL.get();
        return fallback != null ? fallback : "unknown";
    }

    public static void runWithTenant(String tenant, Runnable task) {
        ScopedValue.where(TENANT_SCOPE, tenant).run(task);
    }

    public static <T> T callWithTenant(String tenant, Callable<T> task) throws Exception {
        return ScopedValue.where(TENANT_SCOPE, Objects.requireNonNullElse(tenant, "unknown"))
                .call(task::call);
    }

    public static void setFallbackTenant(@Nullable String tenant) {
        FALLBACK_THREAD_LOCAL.set(Objects.requireNonNullElse(tenant, "unknown"));
    }

    public static void clearFallbackTenant() {
        FALLBACK_THREAD_LOCAL.remove();
    }
}
