package com.example.plugin.strategyplugin.common;

import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.test.context.SpringBootContextLoader;
import org.springframework.test.context.MergedContextConfiguration;
import org.testcontainers.grafana.LgtmStackContainer;

public class LgtmTestContextLoader extends SpringBootContextLoader {

    @Override
    protected String @NonNull [] getInlinedProperties(
            @NonNull MergedContextConfiguration mergedConfig) {
        // Spring Boot initializes Logback before the context can register dynamic properties.
        LgtmStackContainer lgtm = LgtmFixture.CONTAINER;
        List<String> properties =
                new ArrayList<>(List.of(super.getInlinedProperties(mergedConfig)));
        properties.add("loki.uri=" + lgtm.getLokiUrl() + "/loki/api/v1/push");
        properties.add(
                "management.opentelemetry.tracing.export.otlp.endpoint="
                        + lgtm.getOtlpHttpUrl()
                        + "/v1/traces");
        return properties.toArray(String[]::new);
    }

    // Share the fixture across test classes and let Testcontainers clean it up after the JVM exits.
    private static class LgtmFixture {
        private static final LgtmStackContainer CONTAINER = ContainerConfig.createLgtmContainer();

        static {
            CONTAINER.start();
        }
    }
}
