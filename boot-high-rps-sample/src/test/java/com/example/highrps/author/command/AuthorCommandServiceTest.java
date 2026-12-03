package com.example.highrps.author.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.example.highrps.author.domain.AuthorRedisRepository;
import com.example.highrps.author.domain.events.AuthorCreatedEvent;
import com.example.highrps.author.domain.events.AuthorDeletedEvent;
import com.example.highrps.author.domain.events.AuthorUpdatedEvent;
import com.example.highrps.author.query.AuthorProjection;
import com.example.highrps.author.query.AuthorQuery;
import com.example.highrps.author.query.AuthorQueryService;
import com.example.highrps.shared.config.AppProperties;
import com.example.highrps.shared.redis.DeletionMarkerHandler;
import com.github.benmanes.caffeine.cache.Cache;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import tools.jackson.databind.json.JsonMapper;

/**
 * Unit tests for AuthorCommandService focusing on event publishing.
 * Uses pure Mockito for fast, isolated testing.
 */
@ExtendWith(MockitoExtension.class)
class AuthorCommandServiceTest {

    private AuthorCommandService authorCommandService;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Mock
    private Cache<String, String> localCache;

    @Mock
    private DeletionMarkerHandler deletionMarkerHandler;

    @Mock
    private AuthorRedisRepository authorRedisRepository;

    @Mock
    private JsonMapper jsonMapper;

    @Mock
    private AuthorQueryService authorQueryService;

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private MeterRegistry meterRegistry;

    @BeforeEach
    void setUp() {
        AppProperties appProperties = new AppProperties();
        appProperties.getKafka().setPublishTimeOutMs(5000L);
        authorCommandService = new AuthorCommandService(
                kafkaTemplate,
                localCache,
                jsonMapper,
                deletionMarkerHandler,
                authorQueryService,
                redisTemplate,
                authorRedisRepository,
                appProperties);
    }

    @Test
    @DisplayName("Should publish AuthorCreatedEvent when creating an author")
    void shouldPublishEventWhenCreatingAuthor() {
        // Arrange
        CreateAuthorCommand command =
                new CreateAuthorCommand("John99001@EXAMPLE.com", "John", null, "Doe", 1234567890L, LocalDateTime.now());
        given(redisTemplate.opsForValue()).willReturn(valueOperations);
        given(valueOperations.setIfAbsent(anyString(), anyString(), any(Duration.class)))
                .willReturn(true);
        given(kafkaTemplate.send(anyString(), anyString(), any())).willReturn(CompletableFuture.completedFuture(null));

        // Act
        AuthorCommandResult result = authorCommandService.createAuthor(command).join();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.email()).isEqualTo("john99001@example.com");

        // Verify event was published
        verify(kafkaTemplate)
                .send(eq("authors-aggregates"), eq("john99001@example.com"), any(AuthorCreatedEvent.class));
    }

    @Test
    @DisplayName("Should not delete author reservation when publish is pending")
    void shouldNotDeleteReservationWhenPublishIsPending() {
        CreateAuthorCommand command = new CreateAuthorCommand(
                "JohnTimeout@EXAMPLE.com", "John", null, "Doe", 1234567890L, LocalDateTime.now());
        given(redisTemplate.opsForValue()).willReturn(valueOperations);
        given(valueOperations.setIfAbsent(anyString(), anyString(), any(Duration.class)))
                .willReturn(true);
        CompletableFuture<SendResult<String, Object>> pendingSend =
                new CompletableFuture<>();
        given(kafkaTemplate.send(anyString(), anyString(), any())).willReturn(pendingSend);

        AppProperties pendingAppProperties = new AppProperties();
        pendingAppProperties.getKafka().setPublishTimeOutMs(1L);
        AuthorCommandService pendingAuthorCommandService = new AuthorCommandService(
                kafkaTemplate,
                localCache,
                jsonMapper,
                deletionMarkerHandler,
                authorQueryService,
                redisTemplate,
                authorRedisRepository,
                pendingAppProperties);

        assertThatThrownBy(
                        () -> pendingAuthorCommandService.createAuthor(command).join())
                .isInstanceOf(CompletionException.class);

        verify(redisTemplate, never()).delete(anyString());
    }

    @Test
    @DisplayName("Should publish AuthorUpdatedEvent when updating an author")
    void shouldPublishEventWhenUpdatingAuthor() {
        // Arrange
        String email = "Jane99002@Example.COM";
        String lowerEmail = "jane99002@example.com";
        UpdateAuthorCommand updateCommand =
                new UpdateAuthorCommand(email, "Jane", null, "Smith", 9876543210L, LocalDateTime.now());

        AuthorProjection authorProjection = new AuthorProjection(
                lowerEmail, "Jane", null, "Smith", 9876543210L, LocalDateTime.now(), LocalDateTime.now(), null);
        given(authorQueryService.getAuthor(new AuthorQuery(lowerEmail))).willReturn(authorProjection);
        given(kafkaTemplate.send(anyString(), anyString(), any())).willReturn(CompletableFuture.completedFuture(null));
        // Act
        AuthorCommandResult result =
                authorCommandService.updateAuthor(updateCommand).join();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.email()).isEqualTo(lowerEmail);

        // Verify event was published
        verify(kafkaTemplate).send(eq("authors-aggregates"), eq(lowerEmail), any(AuthorUpdatedEvent.class));
    }

    @Test
    @DisplayName("Should publish AuthorDeletedEvent when deleting an author")
    void shouldPublishEventWhenDeletingAuthor() {
        // Arrange
        String email = "Delete99003@EXample.com";
        String lowerEmail = "delete99003@example.com";
        given(kafkaTemplate.send(anyString(), anyString(), any())).willReturn(CompletableFuture.completedFuture(null));

        // Act
        authorCommandService.deleteAuthor(email).join();

        // Assert - verify event was published
        verify(kafkaTemplate).send(eq("authors-aggregates"), eq(lowerEmail), any(AuthorDeletedEvent.class));
        verify(deletionMarkerHandler).markDeleted("author", lowerEmail);
    }
}
