package com.example.graphql.gql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.springframework.graphql.execution.ErrorType.NOT_FOUND;

import com.example.graphql.config.graphql.GraphQlConfiguration;
import com.example.graphql.model.request.AuthorRequest;
import com.example.graphql.model.response.AuthorResponse;
import com.example.graphql.services.AuthorService;
import com.example.graphql.services.PostCommentService;
import com.example.graphql.services.PostService;
import com.example.graphql.services.TagService;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.GraphQlTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Window;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@GraphQlTest(AuthorGraphQlController.class)
@Import(GraphQlConfiguration.class)
class AuthorEntityQueryTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @MockitoBean
    AuthorService authorService;

    @MockitoBean
    PostService postService;

    @MockitoBean
    PostCommentService postCommentService;

    @MockitoBean
    TagService tagService;

    @Test
    void allAuthors() {
        var r1 = new AuthorResponse(
                1L, "firstName", "middleName", "lastName", 9848022338L, "junit1@email.com", LocalDateTime.now());
        var r2 = new AuthorResponse(
                2L, "secondName", "middleName", "lastName", 9848022338L, "junit2@email.com", LocalDateTime.now());

        // simple Window implementation for test
        var window = new Window<AuthorResponse>() {
            private final List<AuthorResponse> content = List.of(r1, r2);

            @Override
            public int size() {
                return content.size();
            }

            @Override
            public boolean isEmpty() {
                return content.isEmpty();
            }

            @Override
            public List<AuthorResponse> getContent() {
                return content;
            }

            @Override
            public boolean hasNext() {
                return false;
            }

            @Override
            public ScrollPosition positionAt(int index) {
                return ScrollPosition.offset(0);
            }

            @Override
            public <U> Window<U> map(Function<? super AuthorResponse, ? extends U> converter) {
                return null;
            }

            @Override
            public Iterator<AuthorResponse> iterator() {
                return content.iterator();
            }
        };

        given(authorService.findAllAuthors(ArgumentMatchers.any(), ArgumentMatchers.anyInt()))
                .willReturn(window);

        var allAuthors = """
                query authorEntities{
                    allAuthors(first:2){
                      edges { node { id firstName email } cursor }
                      pageInfo { hasNextPage startCursor endCursor }
                    }
                 }""";

        graphQlTester
                .document(allAuthors)
                .execute()
                .path("allAuthors.edges[*].node.email")
                .entityList(String.class)
                .satisfies(emails -> assertThat(emails).contains("junit1@email.com", "junit2@email.com"))
                .path("allAuthors.pageInfo.hasNextPage")
                .entity(Boolean.class)
                .satisfies(hasNext -> assertThat(hasNext).isFalse());

        verify(authorService, times(1)).findAllAuthors(ArgumentMatchers.any(), ArgumentMatchers.anyInt());
        verifyNoMoreInteractions(authorService);
    }

    @Test
    void findAuthorByEmailId() {
        given(authorService.findAuthorByEmailId("junit@email.com")).willReturn(Optional.empty());
        graphQlTester
                .documentName("findAuthorByEmail")
                .variable("emailId", "junit@email.com")
                .execute()
                .errors()
                .satisfy(responseErrors -> {
                    assertThat(responseErrors).hasSize(1);
                    assertThat(responseErrors.getFirst().getPath()).isEqualTo("findAuthorByEmailId");
                    assertThat(responseErrors.getFirst().getErrorType()).isEqualTo(NOT_FOUND);
                    assertThat(responseErrors.getFirst().getMessage())
                            .isEqualTo("Author: junit@email.com was not found.");
                });

        verify(authorService, times(1)).findAuthorByEmailId("junit@email.com");
        verifyNoMoreInteractions(authorService);
    }

    @Test
    void authorById_found() {
        var r1 = new AuthorResponse(
                1L, "firstName", "middleName", "lastName", 9848022338L, "junit1@email.com", LocalDateTime.now());
        given(authorService.findAuthorById(1L)).willReturn(Optional.of(r1));

        var query = """
                query authorById($id: ID!) {
                    authorById(id: $id) {
                        id
                        firstName
                        lastName
                        email
                    }
                }""";

        graphQlTester
                .document(query)
                .variable("id", 1L)
                .execute()
                .path("authorById.email")
                .entity(String.class)
                .isEqualTo("junit1@email.com");

        verify(authorService, times(1)).findAuthorById(1L);
        verifyNoMoreInteractions(authorService);
    }

    @Test
    void authorById_notFound() {
        given(authorService.findAuthorById(99L)).willReturn(Optional.empty());

        var query = """
                query authorById($id: ID!) {
                    authorById(id: $id) {
                        id
                        firstName
                    }
                }""";

        graphQlTester.document(query).variable("id", 99L).execute().errors().satisfy(errors -> {
            assertThat(errors).hasSize(1);
            assertThat(errors.getFirst().getErrorType()).isEqualTo(NOT_FOUND);
            assertThat(errors.getFirst().getMessage()).isEqualTo("Author: 99 was not found.");
        });

        verify(authorService, times(1)).findAuthorById(99L);
        verifyNoMoreInteractions(authorService);
    }

    @Test
    void updateAuthor_found() {
        var updated = new AuthorResponse(
                1L, "Updated", "middleName", "lastName", 9848022338L, "junit1@email.com", LocalDateTime.now());
        given(authorService.updateAuthor(any(AuthorRequest.class), eq(1L))).willReturn(Optional.of(updated));

        var mutation = """
                mutation updateAuthor($id: ID!, $authorInput: AuthorInput!) {
                    updateAuthor(id: $id, authorInput: $authorInput) {
                        id
                        firstName
                        email
                    }
                }""";

        graphQlTester
                .document(mutation)
                .variable("id", 1L)
                .variable(
                        "authorInput",
                        Map.of(
                                "firstName", "Updated",
                                "middleName", "middleName",
                                "lastName", "lastName",
                                "mobile", "9848022338",
                                "email", "junit1@email.com"))
                .execute()
                .path("updateAuthor.firstName")
                .entity(String.class)
                .isEqualTo("Updated");

        verify(authorService, times(1)).updateAuthor(any(AuthorRequest.class), eq(1L));
        verifyNoMoreInteractions(authorService);
    }

    @Test
    void deleteAuthor_found() {
        given(authorService.existsAuthorById(1L)).willReturn(true);
        doNothing().when(authorService).deleteAuthorById(1L);

        var mutation = """
                mutation deleteAuthor($id: ID!) {
                    deleteAuthor(id: $id)
                }""";

        graphQlTester
                .document(mutation)
                .variable("id", 1L)
                .execute()
                .path("deleteAuthor")
                .entity(Boolean.class)
                .isEqualTo(true);

        verify(authorService, times(1)).existsAuthorById(1L);
        verify(authorService, times(1)).deleteAuthorById(1L);
        verifyNoMoreInteractions(authorService);
    }

    @Test
    void deleteAuthor_notFound() {
        given(authorService.existsAuthorById(99L)).willReturn(false);

        var mutation = """
                mutation deleteAuthor($id: ID!) {
                    deleteAuthor(id: $id)
                }""";

        graphQlTester.document(mutation).variable("id", 99L).execute().errors().satisfy(errors -> {
            assertThat(errors).hasSize(1);
            assertThat(errors.getFirst().getErrorType()).isEqualTo(NOT_FOUND);
            assertThat(errors.getFirst().getMessage()).isEqualTo("Author: 99 was not found.");
        });

        verify(authorService, times(1)).existsAuthorById(99L);
        verifyNoMoreInteractions(authorService);
    }
}
