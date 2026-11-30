package com.example.multitenancy.config.multitenant;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;

@Configuration(proxyBeanMethods = false)
class TenantTaskDecoratorConfig {

    @Bean
    TaskDecorator tenantTaskDecorator() {
        return runnable -> {
            String tenant = TenantContext.getTenant();
            return () -> TenantContext.runWithTenant(tenant, runnable);
        };
    }
}
