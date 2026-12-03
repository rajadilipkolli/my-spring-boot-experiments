package com.example.graphql.gql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.springframework.graphql.execution.ErrorType.NOT_FOUND;

import com.example.graphql.config.graphql.GraphQlConfiguration;
import com.example.graphql.entities.PostCommentEntity;
import com.example.graphql.model.request.PostCommentRequest;
import com.example.graphql.model.request.UpdatePostCommentRequest;
import com.example.graphql.model.response.PostCommentResponse;
import com.example.graphql.services.PostCommentService;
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

@GraphQlTest(PostCommentsQlController.class)
@Import(GraphQlConfiguration.class)
class PostCommentsQlControllerTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @MockitoBean
    PostCommentService postCommentService;

    @Test
    void addCommentToPost() {
        var requestMap = Map.of(
                "title", "Title",
                "content", "Content",
                "postId", "1",
                "published", true);
        PostCommentRequest expectedRequest = new PostCommentRequest("Title", "Content", "1", true);
        PostCommentResponse response = PostCommentResponse.builder()
                .title("Title")
                .content("Content")
                .postId(1L)
                .commentId(100L)
                .published(true)
                .build();
        given(postCommentService.addCommentToPost(expectedRequest)).willReturn(response);

        var mutation = """
            mutation addCommentToPost($addCommentToPostRequest: AddCommentToPostRequest!) {
                addCommentToPost(addCommentToPostRequest: $addCommentToPostRequest) {
                    title
                }
            }
        """;
        graphQlTester
                .document(mutation)
                .variable("addCommentToPostRequest", requestMap)
                .execute()
                .path("addCommentToPost.title")
                .entity(String.class)
                .isEqualTo("Title");

        verify(postCommentService, times(1)).addCommentToPost(expectedRequest);
        verifyNoMoreInteractions(postCommentService);
    }

    @Test
    void allPostComments() {
        var c1 = PostCommentResponse.builder()
                .postId(1L)
                .commentId(10L)
                .title("Title1")
                .content("Content1")
                .published(true)
                .build();
        var c2 = PostCommentResponse.builder()
                .postId(1L)
                .commentId(11L)
                .title("Title2")
                .content("Content2")
                .published(false)
                .build();
        Window<PostCommentResponse> window = Window.from(List.of(c1, c2), ScrollPosition::offset, false);
        given(postCommentService.findAllPostComments(any(), anyInt())).willReturn(window);

        var query = """
                query allPostComments {
                    allPostComments(first: 2) {
                        edges {
                            node {
                                commentId
                                postId
                                title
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
                .path("allPostComments.edges[*].node.title")
                .entityList(String.class)
                .containsExactly("Title1", "Title2")
                .path("allPostComments.pageInfo.hasNextPage")
                .entity(Boolean.class)
                .isEqualTo(false);

        verify(postCommentService, times(1)).findAllPostComments(any(), anyInt());
        verifyNoMoreInteractions(postCommentService);
    }

    @Test
    void postCommentById_found() {
        var c1 = PostCommentResponse.builder()
                .postId(1L)
                .commentId(10L)
                .title("Title1")
                .content("Content1")
                .published(true)
                .build();
        given(postCommentService.findPostCommentById(10L)).willReturn(Optional.of(c1));

        var query = """
                query postCommentById($id: ID!) {
                    postCommentById(id: $id) {
                        commentId
                        title
                        content
                    }
                }""";

        graphQlTester
                .document(query)
                .variable("id", 10L)
                .execute()
                .path("postCommentById.title")
                .entity(String.class)
                .isEqualTo("Title1");

        verify(postCommentService, times(1)).findPostCommentById(10L);
        verifyNoMoreInteractions(postCommentService);
    }

    @Test
    void postCommentById_notFound() {
        given(postCommentService.findPostCommentById(99L)).willReturn(Optional.empty());

        var query = """
                query postCommentById($id: ID!) {
                    postCommentById(id: $id) {
                        commentId
                    }
                }""";

        graphQlTester.document(query).variable("id", 99L).execute().errors().satisfy(errors -> {
            assertThat(errors).hasSize(1);
            assertThat(errors.getFirst().getErrorType()).isEqualTo(NOT_FOUND);
            assertThat(errors.getFirst().getMessage()).isEqualTo("PostComment: 99 was not found.");
        });

        verify(postCommentService, times(1)).findPostCommentById(99L);
        verifyNoMoreInteractions(postCommentService);
    }

    @Test
    void updatePostComment_found() {
        PostCommentEntity entity =
                new PostCommentEntity().setId(10L).setTitle("Old").setContent("Old");
        UpdatePostCommentRequest updateReq = new UpdatePostCommentRequest("Updated", "UpdatedContent", true);
        var updated = PostCommentResponse.builder()
                .postId(1L)
                .commentId(10L)
                .title("Updated")
                .content("UpdatedContent")
                .published(true)
                .build();
        given(postCommentService.findCommentById(10L)).willReturn(Optional.of(entity));
        given(postCommentService.updatePostComment(entity, updateReq)).willReturn(updated);

        var mutation = """
                mutation updatePostComment($id: ID!, $commentInput: PostCommentsInput!) {
                    updatePostComment(id: $id, commentInput: $commentInput) {
                        commentId
                        title
                        content
                        published
                    }
                }""";

        graphQlTester
                .document(mutation)
                .variable("id", 10L)
                .variable("commentInput", Map.of("title", "Updated", "content", "UpdatedContent", "published", true))
                .execute()
                .path("updatePostComment.title")
                .entity(String.class)
                .isEqualTo("Updated");

        verify(postCommentService, times(1)).findCommentById(10L);
        verify(postCommentService, times(1)).updatePostComment(entity, updateReq);
        verifyNoMoreInteractions(postCommentService);
    }

    @Test
    void deletePostComment_found() {
        given(postCommentService.existsPostCommentById(10L)).willReturn(true);
        doNothing().when(postCommentService).deletePostCommentById(10L);

        var mutation = """
                mutation deletePostComment($id: ID!) {
                    deletePostComment(id: $id)
                }""";

        graphQlTester
                .document(mutation)
                .variable("id", 10L)
                .execute()
                .path("deletePostComment")
                .entity(Boolean.class)
                .isEqualTo(true);

        verify(postCommentService, times(1)).existsPostCommentById(10L);
        verify(postCommentService, times(1)).deletePostCommentById(10L);
        verifyNoMoreInteractions(postCommentService);
    }
}
