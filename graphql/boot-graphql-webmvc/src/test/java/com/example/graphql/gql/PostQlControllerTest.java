package com.example.graphql.gql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.springframework.graphql.execution.ErrorType.NOT_FOUND;

import com.example.graphql.config.graphql.GraphQlConfiguration;
import com.example.graphql.entities.PostEntity;
import com.example.graphql.model.request.NewPostRequest;
import com.example.graphql.model.response.PostDetailsResponse;
import com.example.graphql.model.response.PostResponse;
import com.example.graphql.model.response.TagResponse;
import com.example.graphql.projections.AuthorInfo;
import com.example.graphql.projections.PostDetailsInfo;
import com.example.graphql.projections.PostInfo;
import com.example.graphql.services.PostService;
import java.time.LocalDateTime;
import java.util.HashMap;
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

@GraphQlTest(PostQlController.class)
@Import(GraphQlConfiguration.class)
class PostQlControllerTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @MockitoBean
    PostService postService;

    record TestPostInfo(Long id, String title, String content, boolean published) implements PostInfo {
        @Override
        public Long getId() {
            return id;
        }

        @Override
        public String getTitle() {
            return title;
        }

        @Override
        public String getContent() {
            return content;
        }

        @Override
        public boolean isPublished() {
            return published;
        }

        public LocalDateTime getCreatedAt() {
            return LocalDateTime.of(2024, 1, 1, 10, 0);
        }

        public LocalDateTime getModifiedAt() {
            return LocalDateTime.of(2024, 1, 1, 11, 0, 0);
        }

        public LocalDateTime getPublishedAt() {
            return LocalDateTime.of(2024, 1, 1, 12, 0, 0);
        }

        public PostDetailsInfo getDetails() {
            return null;
        }

        public AuthorInfo getAuthorEntity() {
            return null;
        }
    }

    @Test
    void allPostsByEmail() {
        given(postService.findAllPostsByAuthorEmail("test@email.com"))
                .willReturn(List.of(
                        new TestPostInfo(1L, "Title1", "Content1", true),
                        new TestPostInfo(2L, "Title2", "Content2", false)));

        var query = """
            query allPostsByEmail($email: String!) {
                allPostsByEmail(email: $email) {
                    id
                    title
                    content
                    published
                }
            }
        """;
        graphQlTester
                .document(query)
                .variable("email", "test@email.com")
                .execute()
                .path("allPostsByEmail[*].title")
                .entityList(String.class)
                .satisfies(titles -> assertThat(titles).contains("Title1", "Title2"));

        verify(postService, times(1)).findAllPostsByAuthorEmail("test@email.com");
        verifyNoMoreInteractions(postService);
    }

    @Test
    void createPost() {
        Map<String, Object> inputValues = new HashMap<>();
        inputValues.put("title", "JunitTitle");
        inputValues.put("content", "JunitContent");
        inputValues.put("email", "Junit@email.com");
        inputValues.put("published", true);
        Map<String, String> detailsValues = new HashMap<>();
        detailsValues.put("detailsKey", "newPost");
        inputValues.put("details", detailsValues);
        PostEntity expectedPost = new PostEntity();
        expectedPost.setTitle("JunitTitle");
        expectedPost.setId(2L);
        expectedPost.setContent("JunitContent");
        given(postService.createPost(any(NewPostRequest.class))).willReturn(expectedPost);

        graphQlTester
                .documentName("createPost")
                .variable("newPostRequest", inputValues)
                .execute()
                .path("createPost.title")
                .entity(String.class)
                .isEqualTo("JunitTitle");

        verify(postService, times(1)).createPost(any(NewPostRequest.class));
        verifyNoMoreInteractions(postService);
    }

    @Test
    void allPosts() {
        var now = LocalDateTime.of(2024, 1, 1, 10, 0);
        var p1 = new PostResponse(
                1L,
                "Title1",
                "Content1",
                true,
                now,
                now,
                now,
                new PostDetailsResponse(1L, "k1", now, "user1"),
                List.of(new TagResponse(1L, "java", "Java")));
        var p2 = new PostResponse(2L, "Title2", "Content2", false, now, now, null, null, List.of());
        Window<PostResponse> window = Window.from(List.of(p1, p2), ScrollPosition::offset, false);
        given(postService.findAllPosts(any(), anyInt())).willReturn(window);

        var query = """
                query allPosts {
                    allPosts(first: 2) {
                        edges {
                            node {
                                id
                                title
                                content
                                published
                                tags {
                                    tagName
                                }
                            }
                            cursor
                        }
                        pageInfo {
                            hasNextPage
                            hasPreviousPage
                            startCursor
                            endCursor
                        }
                    }
                }""";

        graphQlTester
                .document(query)
                .execute()
                .path("allPosts.edges[*].node.title")
                .entityList(String.class)
                .containsExactly("Title1", "Title2")
                .path("allPosts.pageInfo.hasNextPage")
                .entity(Boolean.class)
                .isEqualTo(false);

        verify(postService, times(1)).findAllPosts(any(), anyInt());
        verifyNoMoreInteractions(postService);
    }

    @Test
    void postById_found() {
        var now = LocalDateTime.of(2024, 1, 1, 10, 0);
        var post = new PostResponse(1L, "Title1", "Content1", true, now, now, now, null, List.of());
        given(postService.findPostById(1L)).willReturn(Optional.of(post));

        var query = """
                query postById($id: ID!) {
                    postById(id: $id) {
                        id
                        title
                        content
                    }
                }""";

        graphQlTester
                .document(query)
                .variable("id", 1L)
                .execute()
                .path("postById.title")
                .entity(String.class)
                .isEqualTo("Title1");

        verify(postService, times(1)).findPostById(1L);
        verifyNoMoreInteractions(postService);
    }

    @Test
    void postById_notFound() {
        given(postService.findPostById(99L)).willReturn(Optional.empty());

        var query = """
                query postById($id: ID!) {
                    postById(id: $id) {
                        id
                    }
                }""";

        graphQlTester.document(query).variable("id", 99L).execute().errors().satisfy(errors -> {
            assertThat(errors).hasSize(1);
            assertThat(errors.getFirst().getErrorType()).isEqualTo(NOT_FOUND);
            assertThat(errors.getFirst().getMessage()).isEqualTo("Post: 99 was not found.");
        });

        verify(postService, times(1)).findPostById(99L);
        verifyNoMoreInteractions(postService);
    }

    @Test
    void updatePost_found() {
        var now = LocalDateTime.of(2024, 1, 1, 10, 0);
        var updated = new PostResponse(1L, "Updated", "UpdatedContent", true, now, now, now, null, List.of());
        given(postService.updatePost(eq(1L), any(NewPostRequest.class))).willReturn(Optional.of(updated));

        var mutation = """
                mutation updatePost($id: ID!, $newPostRequest: NewPostRequest!) {
                    updatePost(id: $id, newPostRequest: $newPostRequest) {
                        id
                        title
                        content
                    }
                }""";

        graphQlTester
                .document(mutation)
                .variable("id", 1L)
                .variable(
                        "newPostRequest",
                        Map.of(
                                "title",
                                "Updated",
                                "content",
                                "UpdatedContent",
                                "email",
                                "u@example.com",
                                "published",
                                true))
                .execute()
                .path("updatePost.title")
                .entity(String.class)
                .isEqualTo("Updated");

        verify(postService, times(1)).updatePost(eq(1L), any(NewPostRequest.class));
        verifyNoMoreInteractions(postService);
    }

    @Test
    void deletePost_found() {
        given(postService.existsPostById(1L)).willReturn(true);
        doNothing().when(postService).deletePostById(1L);

        var mutation = """
                mutation deletePost($id: ID!) {
                    deletePost(id: $id)
                }""";

        graphQlTester
                .document(mutation)
                .variable("id", 1L)
                .execute()
                .path("deletePost")
                .entity(Boolean.class)
                .isEqualTo(true);

        verify(postService, times(1)).existsPostById(1L);
        verify(postService, times(1)).deletePostById(1L);
        verifyNoMoreInteractions(postService);
    }
}
