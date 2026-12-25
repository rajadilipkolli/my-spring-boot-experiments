package com.example.ultimateredis.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.ultimateredis.service.CacheServiceWithCustomKey;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.springframework.cache.interceptor.SimpleKey;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;

class ParamExcludingKeyGeneratorTest {

    private final ParamExcludingKeyGenerator keyGenerator = new ParamExcludingKeyGenerator();
    private final CacheServiceWithCustomKey target = new CacheServiceWithCustomKey();

    @Test
    void defaultParameterNameDiscovererResolvesParameterNames() throws NoSuchMethodException {
        Method method = CacheServiceWithCustomKey.class.getMethod("cacheWithKeyGenerator", String.class, String.class);
        String[] paramNames = new DefaultParameterNameDiscoverer().getParameterNames(method);
        assertThat(paramNames).containsExactly("relevant", "trackingId");
    }

    @Test
    void generatesEqualKeysForSameRelevantAndDifferentTrackingId() throws NoSuchMethodException {
        Method method = CacheServiceWithCustomKey.class.getMethod("cacheWithKeyGenerator", String.class, String.class);
        Object key1 = keyGenerator.generate(target, method, "valueA", "track-1");
        Object key2 = keyGenerator.generate(target, method, "valueA", "track-2");

        assertThat(key1)
                .isEqualTo("CacheServiceWithCustomKey_cacheWithKeyGenerator_" + new SimpleKey("valueA"))
                .isEqualTo(key2);
    }

    @Test
    void generatesDifferentKeysForDifferentRelevantValues() throws NoSuchMethodException {
        Method method = CacheServiceWithCustomKey.class.getMethod("cacheWithKeyGenerator", String.class, String.class);
        Object key1 = keyGenerator.generate(target, method, "valueA", "track-1");
        Object key2 = keyGenerator.generate(target, method, "valueB", "track-1");

        assertThat(key1).isNotEqualTo(key2);
    }

    @Test
    void includesAllParametersWhenDiscovererReturnsNullAndAvoidsDelimiterCollisions() throws NoSuchMethodException {
        ParameterNameDiscoverer nullDiscoverer = new ParameterNameDiscoverer() {
            @Override
            public String[] getParameterNames(Method method) {
                return null;
            }

            @Override
            public String[] getParameterNames(Constructor<?> ctor) {
                return null;
            }
        };
        ParamExcludingKeyGenerator fallbackGenerator = new ParamExcludingKeyGenerator(nullDiscoverer);
        Method method = CacheServiceWithCustomKey.class.getMethod("cacheWithKeyGenerator", String.class, String.class);

        Object key = fallbackGenerator.generate(target, method, "valueA", "track_1");
        Object delimiterCollisionKey = fallbackGenerator.generate(target, method, "valueA_track", "1");

        assertThat(key)
                .isEqualTo("CacheServiceWithCustomKey_cacheWithKeyGenerator_" + new SimpleKey("valueA", "track_1"));
        assertThat(delimiterCollisionKey).isNotEqualTo(key);
    }
}
