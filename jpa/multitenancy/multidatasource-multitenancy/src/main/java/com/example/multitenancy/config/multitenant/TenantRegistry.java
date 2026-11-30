package com.example.multitenancy.config.multitenant;

import com.example.multitenancy.utils.DatabaseType;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class TenantRegistry {

    private final Set<String> registeredTenants = ConcurrentHashMap.newKeySet();

    public TenantRegistry() {
        Arrays.stream(DatabaseType.values()).map(DatabaseType::getSchemaName).forEach(registeredTenants::add);
    }

    public boolean isValidTenant(String tenant) {
        return tenant != null && registeredTenants.contains(tenant);
    }

    public boolean registerTenant(String tenant) {
        if (tenant != null && !tenant.isBlank()) {
            return registeredTenants.add(tenant);
        }
        return false;
    }

    public boolean unregisterTenant(String tenant) {
        if (tenant != null && !tenant.isBlank()) {
            return registeredTenants.remove(tenant);
        }
        return false;
    }

    public Collection<String> getValidTenants() {
        return Collections.unmodifiableSet(registeredTenants);
    }
}
