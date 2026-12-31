package com.example.ultimateredis.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.example.ultimateredis.common.AbstractIntegrationTest;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cache.interceptor.SimpleKey;
import org.springframework.data.redis.cache.RedisCache;

class CacheKeyGeneratorIntegrationTest extends AbstractIntegrationTest {

    // The Redis cache writer can return before writes and evictions are visible.
    private static final Duration CACHE_UPDATE_TIMEOUT = Duration.ofSeconds(2);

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

        String expectedKey = "myCache::CacheServiceWithCustomKey_cacheWithKeyGenerator_" + new SimpleKey(relevant);
        await().atMost(CACHE_UPDATE_TIMEOUT)
                .untilAsserted(
                        () -> assertThat(redisTemplate.keys("myCache::*")).containsExactly(expectedKey));

        String second = cacheServiceWithCustomKey.cacheWithKeyGenerator(
                relevant, UUID.randomUUID().toString());
        assertThat(second).isEqualTo(first);
        assertThat(myCache.getStatistics().getHits()).isEqualTo(hitsBefore + 1);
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

        String expectedKey = "myCache::v3_singleParam_" + relevant;
        await().atMost(CACHE_UPDATE_TIMEOUT)
                .untilAsserted(
                        () -> assertThat(redisTemplate.hasKey(expectedKey)).isTrue());

        String second = cacheServiceWithCustomKey.cacheWithSingleKey(relevant);
        assertThat(second).isEqualTo(first);
        assertThat(myCache.getStatistics().getHits()).isEqualTo(hitsBefore + 1);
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
        String keyPrefix = "myCache::CacheServiceWithCustomKey_cacheWithKeyGenerator_";
        await().atMost(CACHE_UPDATE_TIMEOUT)
                .untilAsserted(() -> assertThat(redisTemplate.keys(keyPrefix + "*"))
                        .containsExactlyInAnyOrder(
                                keyPrefix + new SimpleKey(valueA), keyPrefix + new SimpleKey(valueB)));
    }

    @Test
    void cacheThisUsesSpelPrefixAndEvictsOnForgetAboutThis() {
        String relevant = "rel-" + UUID.randomUUID();
        cacheServiceWithCustomKey.cacheThis(relevant, UUID.randomUUID().toString());

        String expectedKey = "myCache::v2_myPrefix_" + relevant;
        await().atMost(CACHE_UPDATE_TIMEOUT)
                .untilAsserted(
                        () -> assertThat(redisTemplate.hasKey(expectedKey)).isTrue());
        assertThat(redisTemplate.keys("myCache::CacheServiceWithCustomKey_*")).isEmpty();

        cacheServiceWithCustomKey.forgetAboutThis(relevant);
        await().atMost(CACHE_UPDATE_TIMEOUT)
                .untilAsserted(
                        () -> assertThat(redisTemplate.hasKey(expectedKey)).isFalse());
    }

    @Test
    void controlledCachePopulatesGetsAndRemoves() {
        String relevant = "rel-" + UUID.randomUUID();
        String value = "val-" + UUID.randomUUID();

        String expectedValue = "this is it again!";
        String populated = controlledCacheServiceWithGenericKey.populateCache(relevant, value);
        assertThat(populated).isEqualTo(expectedValue);

        String expectedKey = "myControlledCache::v2_myControlledPrefix_" + relevant;
        await().atMost(CACHE_UPDATE_TIMEOUT)
                .untilAsserted(
                        () -> assertThat(redisTemplate.hasKey(expectedKey)).isTrue());
        assertThat(controlledCacheServiceWithGenericKey.getFromCache(relevant)).isEqualTo(expectedValue);

        controlledCacheServiceWithGenericKey.removeFromCache(relevant);
        await().atMost(CACHE_UPDATE_TIMEOUT)
                .untilAsserted(
                        () -> assertThat(redisTemplate.hasKey(expectedKey)).isFalse());
    }
}
