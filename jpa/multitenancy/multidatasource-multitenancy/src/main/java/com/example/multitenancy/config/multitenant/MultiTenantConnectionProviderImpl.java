package com.example.multitenancy.config.multitenant;

import com.example.multitenancy.utils.DatabaseType;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import javax.sql.DataSource;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.stereotype.Component;

@Component("multiTenantConnectionProviderImpl")
@DependsOnDatabaseInitialization
public class MultiTenantConnectionProviderImpl
        implements MultiTenantConnectionProvider<String>, HibernatePropertiesCustomizer {

    private final DataSource tenantRoutingDatasource;

    public MultiTenantConnectionProviderImpl(@Qualifier("tenantRoutingDatasource") DataSource tenantRoutingDatasource) {
        this.tenantRoutingDatasource = tenantRoutingDatasource;
    }

    @Override
    public Connection getAnyConnection() throws SQLException {
        return tenantRoutingDatasource.getConnection();
    }

    @Override
    public void releaseAnyConnection(Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public Connection getConnection(String tenantIdentifier) throws SQLException {
        var connection = tenantRoutingDatasource.getConnection();
        if (DatabaseType.SCHEMA1.getSchemaName().equals(tenantIdentifier)
                || DatabaseType.SCHEMA2.getSchemaName().equals(tenantIdentifier)) {
            connection.setSchema(tenantIdentifier);
        }
        return connection;
    }

    @Override
    public void releaseConnection(String tenantIdentifier, Connection connection) throws SQLException {
        try (connection) {
            if (DatabaseType.SCHEMA1.getSchemaName().equals(tenantIdentifier)
                    || DatabaseType.SCHEMA2.getSchemaName().equals(tenantIdentifier)) {
                if (!connection.isClosed()) {
                    connection.setSchema("public");
                }
            }
        }
    }

    @Override
    public boolean supportsAggressiveRelease() {
        return false;
    }

    @Override
    public boolean isUnwrappableAs(Class<?> unwrapType) {
        return false;
    }

    @Override
    public <T> T unwrap(Class<T> unwrapType) {
        throw new UnsupportedOperationException("Can't unwrap this.");
    }

    @Override
    public void customize(Map<String, Object> hibernateProperties) {
        hibernateProperties.put(AvailableSettings.MULTI_TENANT_CONNECTION_PROVIDER, this);
    }
}
