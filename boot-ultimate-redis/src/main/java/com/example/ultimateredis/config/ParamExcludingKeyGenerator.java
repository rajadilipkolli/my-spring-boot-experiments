package com.example.ultimateredis.config;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.cache.interceptor.SimpleKey;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;

public class ParamExcludingKeyGenerator implements KeyGenerator {

    private static final Set<String> EXCLUDED_SUBSTRINGS = Set.of("tracking", "correlation", "unrelevant");

    private final ParameterNameDiscoverer parameterNameDiscoverer;

    public ParamExcludingKeyGenerator() {
        this(new DefaultParameterNameDiscoverer());
    }

    public ParamExcludingKeyGenerator(ParameterNameDiscoverer parameterNameDiscoverer) {
        this.parameterNameDiscoverer = parameterNameDiscoverer;
    }

    @Override
    public Object generate(Object target, Method method, Object... params) {
        String[] paramNames = parameterNameDiscoverer.getParameterNames(method);
        List<Object> includedValues = new ArrayList<>();
        for (int i = 0; i < params.length; i++) {
            String paramName = (paramNames != null && i < paramNames.length) ? paramNames[i] : null;
            if (!isExcluded(paramName)) {
                includedValues.add(params[i]);
            }
        }
        return target.getClass().getSimpleName() + "_" + method.getName() + "_"
                + new SimpleKey(includedValues.toArray());
    }

    private boolean isExcluded(String paramName) {
        if (paramName == null) {
            return false;
        }
        String lower = paramName.toLowerCase(Locale.ROOT);
        return EXCLUDED_SUBSTRINGS.stream().anyMatch(lower::contains);
    }
}
