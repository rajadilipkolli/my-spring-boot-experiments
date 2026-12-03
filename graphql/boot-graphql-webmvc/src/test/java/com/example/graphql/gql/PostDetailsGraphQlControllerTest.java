package com.example.graphql.gql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.springframework.graphql.execution.ErrorType.NOT_FOUND;

import com.example.graphql.config.graphql.GraphQlConfiguration;
import com.example.graphql.entities.PostDetailsEntity;
import com.example.graphql.model.request.PostDetailsRequest;
import com.example.graphql.model.response.PostDetailsResponse;
import com.example.graphql.services.PostDetailsService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.GraphQlTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Window;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@GraphQlTest(PostDetailsGraphQlController.class)
@Import(GraphQlConfiguration.class)
class PostDetailsGraphQlControllerTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @MockitoBean
    PostDetailsService postDetailsService;

    @Test
    void allPostDetails() {
        var now = LocalDateTime.of(2024, 1, 1, 10, 0);
        var d1 = new PostDetailsResponse(1L, "key1", now, "user1");
        var d2 = new PostDetailsResponse(2L, "key2", now, "user2");
        Window<PostDetailsResponse> window = Window.from(List.of(d1, d2), ScrollPosition::offset, false);
        given(postDetailsService.findAllPostDetails(any(), anyInt())).willReturn(window);

        var query = """
                query allPostDetails {
                    allPostDetails(first: 2) {
                        edges {
                            node {
                                id
                                detailsKey
                                createdBy
                            }
                            cursor
                        }
                        pageInfo {
                            hasNextPage
                            hasPreviousPage
                        }
                    }
                }""";

        graphQlTester
                .document(query)
                .execute()
                .path("allPostDetails.edges[*].node.detailsKey")
                .entityList(String.class)
                .containsExactly("key1", "key2")
                .path("allPostDetails.pageInfo.hasNextPage")
                .entity(Boolean.class)
                .isEqualTo(false);

        verify(postDetailsService, times(1)).findAllPostDetails(any(), anyInt());
        verifyNoMoreInteractions(postDetailsService);
    }

    @Test
    void postDetailsById_found() {
        var now = LocalDateTime.of(2024, 1, 1, 10, 0);
        var details = new PostDetailsResponse(1L, "key1", now, "user1");
        given(postDetailsService.findPostDetailsById(1L)).willReturn(Optional.of(details));

        var query = """
                query postDetailsById($id: ID!) {
                    postDetailsById(id: $id) {
                        id
                        detailsKey
                        createdBy
                    }
                }""";

        graphQlTester
                .document(query)
                .variable("id", 1L)
                .execute()
                .path("postDetailsById.detailsKey")
                .entity(String.class)
                .isEqualTo("key1");

        verify(postDetailsService, times(1)).findPostDetailsById(1L);
        verifyNoMoreInteractions(postDetailsService);
    }

    @Test
    void postDetailsById_notFound() {
        given(postDetailsService.findPostDetailsById(99L)).willReturn(Optional.empty());

        var query = """
                query postDetailsById($id: ID!) {
                    postDetailsById(id: $id) {
                        id
                    }
                }""";

        graphQlTester.document(query).variable("id", 99L).execute().errors().satisfy(errors -> {
            assertThat(errors).hasSize(1);
            assertThat(errors.getFirst().getErrorType()).isEqualTo(NOT_FOUND);
            assertThat(errors.getFirst().getMessage()).isEqualTo("PostDetails: 99 was not found.");
        });

        verify(postDetailsService, times(1)).findPostDetailsById(99L);
        verifyNoMoreInteractions(postDetailsService);
    }

    @Test
    void updatePostDetails_found() {
        var now = LocalDateTime.of(2024, 1, 1, 10, 0);
        var entity = new PostDetailsEntity().setId(1L).setDetailsKey("old").setCreatedBy("user1");
        var request = new PostDetailsRequest("newKey", "user2");
        var updated = new PostDetailsResponse(1L, "newKey", now, "user2");

        given(postDetailsService.findDetailsById(1L)).willReturn(Optional.of(entity));
        given(postDetailsService.updatePostDetails(entity, request)).willReturn(Optional.of(updated));

        var mutation = """
                mutation updatePostDetails($id: ID!, $postDetailsInput: PostDetailsInput!) {
                    updatePostDetails(id: $id, postDetailsInput: $postDetailsInput) {
                        id
                        detailsKey
                        createdBy
                    }
                }""";

        graphQlTester
                .document(mutation)
                .variable("id", 1L)
                .variable("postDetailsInput", Map.of("detailsKey", "newKey", "createdBy", "user2"))
                .execute()
                .path("updatePostDetails.detailsKey")
                .entity(String.class)
                .isEqualTo("newKey");

        verify(postDetailsService, times(1)).findDetailsById(1L);
        verify(postDetailsService, times(1)).updatePostDetails(entity, request);
        verifyNoMoreInteractions(postDetailsService);
    }

    @Test
    void updatePostDetails_notFound() {
        given(postDetailsService.findDetailsById(99L)).willReturn(Optional.empty());

        var mutation = """
                mutation updatePostDetails($id: ID!, $postDetailsInput: PostDetailsInput!) {
                    updatePostDetails(id: $id, postDetailsInput: $postDetailsInput) {
                        id
                    }
                }""";

        graphQlTester
                .document(mutation)
                .variable("id", 99L)
                .variable("postDetailsInput", Map.of("detailsKey", "newKey", "createdBy", "user2"))
                .execute()
                .errors()
                .satisfy(errors -> {
                    assertThat(errors).hasSize(1);
                    assertThat(errors.getFirst().getErrorType()).isEqualTo(NOT_FOUND);
                    assertThat(errors.getFirst().getMessage()).isEqualTo("PostDetails: 99 was not found.");
                });

        verify(postDetailsService, times(1)).findDetailsById(99L);
        verifyNoMoreInteractions(postDetailsService);
    }
}
