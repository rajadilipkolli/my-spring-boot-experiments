package com.example.multitenancy.config.multitenant;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TenantRegistryTest {

    private TenantRegistry tenantRegistry;

    @BeforeEach
    void setUp() {
        tenantRegistry = new TenantRegistry();
    }

    @Test
    void shouldRecognizePredefinedTenants() {
        assertThat(tenantRegistry.isValidTenant("primary")).isTrue();
        assertThat(tenantRegistry.isValidTenant("secondary")).isTrue();
        assertThat(tenantRegistry.isValidTenant("schema1")).isTrue();
        assertThat(tenantRegistry.isValidTenant("schema2")).isTrue();
        assertThat(tenantRegistry.isValidTenant("invalid")).isFalse();
        assertThat(tenantRegistry.isValidTenant(null)).isFalse();
    }

    @Test
    void shouldAllowRegisteringAndUnregisteringTenantsDynamically() {
        assertThat(tenantRegistry.isValidTenant("tenant-dynamic")).isFalse();

        boolean registered = tenantRegistry.registerTenant("tenant-dynamic");
        assertThat(registered).isTrue();
        assertThat(tenantRegistry.isValidTenant("tenant-dynamic")).isTrue();

        boolean unregistered = tenantRegistry.unregisterTenant("tenant-dynamic");
        assertThat(unregistered).isTrue();
        assertThat(tenantRegistry.isValidTenant("tenant-dynamic")).isFalse();
    }
}
