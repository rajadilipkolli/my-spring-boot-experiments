package com.example.ultimateredis.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.ultimateredis.common.AbstractIntegrationTest;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cache.interceptor.SimpleKey;
import org.springframework.data.redis.cache.RedisCache;

class CacheKeyGeneratorIntegrationTest extends AbstractIntegrationTest {

    @BeforeEach
    void setUp() {
        assert redisTemplate.getConnectionFactory() != null;
        redisTemplate.getConnectionFactory().getConnection().serverCommands().flushAll();
    }

    @Test
    void cacheWithKeyGeneratorUsesSameKeyForDifferentTrackingIds() {
        String relevant = "rel-" + UUID.randomUUID();
        RedisCache myCache = (RedisCache) cacheManager.getCache("myCache");
        assertThat(myCache).isNotNull();

        long hitsBefore = myCache.getStatistics().getHits();
        long missesBefore = myCache.getStatistics().getMisses();

        String first = cacheServiceWithCustomKey.cacheWithKeyGenerator(
                relevant, UUID.randomUUID().toString());
        assertThat(myCache.getStatistics().getMisses()).isEqualTo(missesBefore + 1);

        String second = cacheServiceWithCustomKey.cacheWithKeyGenerator(
                relevant, UUID.randomUUID().toString());
        assertThat(second).isEqualTo(first);
        assertThat(myCache.getStatistics().getHits()).isEqualTo(hitsBefore + 1);

        String expectedKey = "myCache::CacheServiceWithCustomKey_cacheWithKeyGenerator_" + new SimpleKey(relevant);
        Set<String> keys = redisTemplate.keys("myCache::*");
        assertThat(keys).containsExactly(expectedKey);
    }

    @Test
    void cacheWithSingleKeyCachesOnSecondCall() {
        String relevant = "rel-" + UUID.randomUUID();
        RedisCache myCache = (RedisCache) cacheManager.getCache("myCache");
        assertThat(myCache).isNotNull();

        long hitsBefore = myCache.getStatistics().getHits();
        long missesBefore = myCache.getStatistics().getMisses();

        String first = cacheServiceWithCustomKey.cacheWithSingleKey(relevant);
        assertThat(myCache.getStatistics().getMisses()).isEqualTo(missesBefore + 1);

        String second = cacheServiceWithCustomKey.cacheWithSingleKey(relevant);
        assertThat(second).isEqualTo(first);
        assertThat(myCache.getStatistics().getHits()).isEqualTo(hitsBefore + 1);

        String expectedKey = "myCache::v3_singleParam_" + relevant;
        assertThat(redisTemplate.hasKey(expectedKey)).isTrue();
    }

    @Test
    void cacheWithKeyGeneratorCreatesDistinctKeysForDistinctValues() {
        String valueA = "relA-" + UUID.randomUUID();
        String valueB = "relB-" + UUID.randomUUID();
        RedisCache myCache = (RedisCache) cacheManager.getCache("myCache");
        assertThat(myCache).isNotNull();

        long missesBefore = myCache.getStatistics().getMisses();

        cacheServiceWithCustomKey.cacheWithKeyGenerator(
                valueA, UUID.randomUUID().toString());
        cacheServiceWithCustomKey.cacheWithKeyGenerator(
                valueB, UUID.randomUUID().toString());

        assertThat(myCache.getStatistics().getMisses()).isEqualTo(missesBefore + 2);
        Set<String> keys = redisTemplate.keys("myCache::CacheServiceWithCustomKey_cacheWithKeyGenerator_*");
        assertThat(keys)
                .containsExactlyInAnyOrder(
                        "myCache::CacheServiceWithCustomKey_cacheWithKeyGenerator_" + new SimpleKey(valueA),
                        "myCache::CacheServiceWithCustomKey_cacheWithKeyGenerator_" + new SimpleKey(valueB));
    }

    @Test
    void cacheThisUsesSpelPrefixAndEvictsOnForgetAboutThis() {
        String relevant = "rel-" + UUID.randomUUID();
        cacheServiceWithCustomKey.cacheThis(relevant, UUID.randomUUID().toString());

        String expectedKey = "myCache::v2_myPrefix_" + relevant;
        assertThat(redisTemplate.hasKey(expectedKey)).isTrue();
        assertThat(redisTemplate.keys("myCache::CacheServiceWithCustomKey_*")).isEmpty();

        cacheServiceWithCustomKey.forgetAboutThis(relevant);
        assertThat(redisTemplate.hasKey(expectedKey)).isFalse();
    }

    @Test
    void controlledCachePopulatesGetsAndRemoves() {
        String relevant = "rel-" + UUID.randomUUID();
        String value = "val-" + UUID.randomUUID();

        String expectedValue = "this is it again!";
        String populated = controlledCacheServiceWithGenericKey.populateCache(relevant, value);
        assertThat(populated).isEqualTo(expectedValue);

        String expectedKey = "myControlledCache::v2_myControlledPrefix_" + relevant;
        assertThat(redisTemplate.hasKey(expectedKey)).isTrue();
        assertThat(controlledCacheServiceWithGenericKey.getFromCache(relevant)).isEqualTo(expectedValue);

        controlledCacheServiceWithGenericKey.removeFromCache(relevant);
        assertThat(redisTemplate.hasKey(expectedKey)).isFalse();
    }
}
