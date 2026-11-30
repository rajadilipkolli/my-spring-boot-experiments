package com.example.multitenancy.config.multitenant;

import com.example.multitenancy.utils.AppConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.json.JsonMapper;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TenantScopeFilter extends OncePerRequestFilter {

    private final JsonMapper jsonMapper;
    private final TenantRegistry tenantRegistry;

    public TenantScopeFilter(JsonMapper jsonMapper, TenantRegistry tenantRegistry) {
        this.jsonMapper = jsonMapper;
        this.tenantRegistry = tenantRegistry;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String tenant = request.getHeader(AppConstants.X_TENANT_ID);
        String path = request.getRequestURI().substring(request.getContextPath().length());

        if (tenant != null && path.startsWith("/api/") && !tenantRegistry.isValidTenant(tenant)) {
            ProblemDetail problemDetail =
                    ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Unknown Database tenant");
            problemDetail.setType(URI.create("https://multitenancy.com/errors/tenant-error"));
            problemDetail.setTitle("Invalid Tenant");
            problemDetail.setInstance(URI.create(request.getRequestURI()));

            response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write(jsonMapper.writeValueAsString(problemDetail));
            response.getWriter().flush();
            return;
        }

        String resolvedTenant = (tenant != null && !tenant.isBlank()) ? tenant : "unknown";

        try {
            ScopedValue.where(TenantContext.TENANT_SCOPE, resolvedTenant).call(() -> {
                filterChain.doFilter(request, response);
                return null;
            });
        } catch (ServletException | IOException e) {
            throw e;
        } catch (Exception e) {
            throw new ServletException("Error during scoped tenant request processing", e);
        }
    }
}
