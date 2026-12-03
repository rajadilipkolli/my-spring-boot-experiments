package com.example.graphql.gql;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.graphql.common.AbstractIntegrationTest;
import com.example.graphql.model.request.PostCommentRequest;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class GQLApplicationIntegrationTest extends AbstractIntegrationTest {

    @Test
    @Order(1)
    void allAuthors() {
        graphQlTester
                .documentName("allAuthorsPaginated")
                .execute()
                .path("allAuthors.pageInfo.hasNextPage")
                .entity(Boolean.class)
                .satisfies(hasNext -> assertThat(hasNext).isTrue())
                .path("allAuthors.edges[*].node.email")
                .entityList(String.class)
                .satisfies(emails -> assertThat(emails).hasSize(2));
    }

    @Order(2)
    @ParameterizedTest
    @CsvSource({
        "user1@example.com, first name1, last name1, Title1",
        "user2@example.com, first name2, last name2, Title2",
        "user3@example.com, first name3, last name3, Title3",
        "user4@example.com, first name4, last name4, Title4"
    })
    void findAuthorByEmailId(String email, String firstName, String lastName, String title) {
        graphQlTester
                .documentName("findAuthorByEmail")
                .variable("emailId", email)
                .execute()
                .path("findAuthorByEmailId.email")
                .entity(String.class)
                .satisfies(emails -> assertThat(emails).contains(email))
                .path("findAuthorByEmailId.firstName")
                .entity(String.class)
                .satisfies(names -> assertThat(names).contains(firstName))
                .path("findAuthorByEmailId.lastName")
                .entity(String.class)
                .satisfies(names -> assertThat(names).contains(lastName))
                .path("findAuthorByEmailId.posts[*].title")
                .entityList(String.class)
                .satisfies(names -> assertThat(names).contains(title))
                .hasSize(2)
                .path("findAuthorByEmailId.posts[*].content")
                .entityList(String.class)
                .satisfies(names -> assertThat(names).contains("content1"))
                .hasSize(2)
                .path("findAuthorByEmailId.posts[*].comments[*].title")
                .entityList(String.class)
                .hasSize(3);
    }

    @Order(3)
    @Test
    void createAuthor() {
        Map<String, Object> inputValues = new HashMap<>();
        inputValues.put("firstName", "Junit");
        inputValues.put("lastName", "LastName");
        inputValues.put("email", "Junit@email.com");
        inputValues.put("mobile", "9876543210");

        graphQlTester
                .documentName("createAuthor")
                .variable("authorInput", inputValues)
                .execute()
                .path("createAuthor.email")
                .entity(String.class)
                .satisfies(emails -> assertThat(emails).contains("Junit@email.com"))
                .path("createAuthor.firstName")
                .entity(String.class)
                .satisfies(names -> assertThat(names).contains("Junit"))
                .path("createAuthor.lastName")
                .entity(String.class)
                .satisfies(names -> assertThat(names).contains("LastName"))
                .path("createAuthor.posts")
                .entityList(String.class)
                .hasSize(0);
    }

    @Test
    @Order(4)
    void createPost() {
        Map<String, Object> inputValues = new HashMap<>();
        inputValues.put("title", "JunitTitle");
        inputValues.put("content", "JunitContent");
        inputValues.put("email", "Junit@email.com");
        inputValues.put("published", true);
        Map<String, String> detailsValues = new HashMap<>();
        detailsValues.put("detailsKey", "newPost");
        inputValues.put("details", detailsValues);

        graphQlTester
                .documentName("createPost")
                .variable("newPostRequest", inputValues)
                .execute()
                .path("createPost.id")
                .entity(Long.class)
                .satisfies(id -> assertThat(id).isPositive())
                .path("createPost.published")
                .entity(Boolean.class)
                .satisfies(published -> assertThat(published).isTrue())
                .path("createPost.publishedAt")
                .entity(LocalDateTime.class)
                .satisfies(localDateTime -> assertThat(localDateTime).isNotNull())
                .path("createPost.title")
                .entity(String.class)
                .isEqualTo("JunitTitle")
                .path("createPost.content")
                .entity(String.class)
                .isEqualTo("JunitContent")
                .path("createPost.details.detailsKey")
                .entity(String.class)
                .isEqualTo("newPost");
    }

    @Test
    @Order(5)
    // adding ordering to make sure others are not failed
    void addCommentToPost() {
        PostCommentRequest postCommentRequest = new PostCommentRequest("JunitTitle", "JunitContent", "1", true);

        graphQlTester
                .documentName("addCommentToPost")
                .variable("addCommentToPostRequest", postCommentRequest)
                .execute()
                .path("addCommentToPost.commentId")
                .entity(Long.class)
                .satisfies(id -> assertThat(id).isPositive())
                .path("addCommentToPost.published")
                .entity(Boolean.class)
                .satisfies(published -> assertThat(published).isTrue())
                .path("addCommentToPost.publishedAt")
                .entity(OffsetDateTime.class)
                .satisfies(localDateTime -> assertThat(localDateTime).isNotNull())
                .path("addCommentToPost.title")
                .entity(String.class)
                .isEqualTo("JunitTitle")
                .path("addCommentToPost.content")
                .entity(String.class)
                .isEqualTo("JunitContent")
                .path("addCommentToPost.createdAt")
                .entity(LocalDateTime.class)
                .satisfies(localDateTime -> assertThat(localDateTime).isNotNull());
    }

    @Test
    @Order(6)
    void authorCrudById() {
        var createMutation = """
                mutation {
                    createAuthor(authorInput: {
                        firstName: "Crud"
                        lastName: "Author"
                        email: "crud.author@example.com"
                        mobile: "9123456789"
                    }) {
                        id
                    }
                }""";
        Long createdId = graphQlTester
                .document(createMutation)
                .execute()
                .path("createAuthor.id")
                .entity(Long.class)
                .get();

        var byIdQuery = """
                query authorById($id: ID!) {
                    authorById(id: $id) {
                        id
                        firstName
                        email
                    }
                }""";
        graphQlTester
                .document(byIdQuery)
                .variable("id", createdId)
                .execute()
                .path("authorById.email")
                .entity(String.class)
                .isEqualTo("crud.author@example.com");

        var updateMutation = """
                mutation updateAuthor($id: ID!) {
                    updateAuthor(id: $id, authorInput: {
                        firstName: "CrudUpdated"
                        lastName: "Author"
                        email: "crud.author@example.com"
                        mobile: "9123456789"
                    }) {
                        id
                        firstName
                    }
                }""";
        graphQlTester
                .document(updateMutation)
                .variable("id", createdId)
                .execute()
                .path("updateAuthor.firstName")
                .entity(String.class)
                .isEqualTo("CrudUpdated");

        var deleteMutation = """
                mutation deleteAuthor($id: ID!) {
                    deleteAuthor(id: $id)
                }""";
        graphQlTester
                .document(deleteMutation)
                .variable("id", createdId)
                .execute()
                .path("deleteAuthor")
                .entity(Boolean.class)
                .isEqualTo(true);
    }

    @Test
    @Order(7)
    void postsPaginatedAndCrudById() {
        var paginatedQuery = """
                query {
                    allPosts(first: 2) {
                        edges {
                            node {
                                id
                                title
                                details {
                                    id
                                    detailsKey
                                }
                                comments {
                                    commentId
                                    title
                                }
                                tags {
                                    tagName
                                }
                            }
                            cursor
                        }
                        pageInfo {
                            hasNextPage
                            endCursor
                        }
                    }
                }""";
        var response = graphQlTester.document(paginatedQuery).execute();
        response.path("allPosts.edges[*].node.id").entityList(Long.class).hasSize(2);
        response.path("allPosts.pageInfo.hasNextPage").entity(Boolean.class).isEqualTo(true);
        String endCursor = response.path("allPosts.pageInfo.endCursor")
                .entity(String.class)
                .get();

        var nextPageQuery = """
                query allPostsAfter($after: String) {
                    allPosts(first: 2, after: $after) {
                        edges {
                            node {
                                id
                            }
                        }
                        pageInfo {
                            hasPreviousPage
                        }
                    }
                }""";
        graphQlTester
                .document(nextPageQuery)
                .variable("after", endCursor)
                .execute()
                .path("allPosts.edges[*].node.id")
                .entityList(Long.class)
                .hasSize(2)
                .path("allPosts.pageInfo.hasPreviousPage")
                .entity(Boolean.class)
                .isEqualTo(true);

        var createPostMutation = """
                mutation {
                    createPost(newPostRequest: {
                        title: "Integration Post"
                        content: "Integration Content"
                        email: "user1@example.com"
                        published: true
                        details: { detailsKey: "integ-key", createdBy: "user1" }
                    }) {
                        id
                    }
                }""";
        Long postId = graphQlTester
                .document(createPostMutation)
                .execute()
                .path("createPost.id")
                .entity(Long.class)
                .get();

        var postByIdQuery = """
                query postById($id: ID!) {
                    postById(id: $id) {
                        id
                        title
                        details {
                            id
                            detailsKey
                            createdBy
                        }
                    }
                }""";
        graphQlTester
                .document(postByIdQuery)
                .variable("id", postId)
                .execute()
                .path("postById.title")
                .entity(String.class)
                .isEqualTo("Integration Post")
                .path("postById.details.detailsKey")
                .entity(String.class)
                .isEqualTo("integ-key");

        var updatePostMutation = """
                mutation updatePost($id: ID!) {
                    updatePost(id: $id, newPostRequest: {
                        title: "Integration Post Updated"
                        content: "Updated Content"
                        email: "user1@example.com"
                        published: true
                        details: { detailsKey: "integ-key-updated", createdBy: "user1" }
                    }) {
                        id
                        title
                    }
                }""";
        graphQlTester
                .document(updatePostMutation)
                .variable("id", postId)
                .execute()
                .path("updatePost.title")
                .entity(String.class)
                .isEqualTo("Integration Post Updated");

        var deletePostMutation = """
                mutation deletePost($id: ID!) {
                    deletePost(id: $id)
                }""";
        graphQlTester
                .document(deletePostMutation)
                .variable("id", postId)
                .execute()
                .path("deletePost")
                .entity(Boolean.class)
                .isEqualTo(true);
    }

    @Test
    @Order(8)
    void postCommentsPaginatedAndCrudById() {
        var allCommentsQuery = """
                query {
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
                        }
                    }
                }""";
        graphQlTester
                .document(allCommentsQuery)
                .execute()
                .path("allPostComments.edges[*].node.commentId")
                .entityList(Long.class)
                .hasSize(2)
                .path("allPostComments.pageInfo.hasNextPage")
                .entity(Boolean.class)
                .isEqualTo(true);

        Long postIdForComment = graphQlTester
                .document("""
                        query {
                            allPosts(first: 1) {
                                edges {
                                    node {
                                        id
                                    }
                                }
                            }
                        }""")
                .execute()
                .path("allPosts.edges[0].node.id")
                .entity(Long.class)
                .get();

        var addCommentMutation = """
                mutation addCommentToPost($postId: String!) {
                    addCommentToPost(addCommentToPostRequest: {
                        title: "NewComment"
                        content: "NewCommentContent"
                        postId: $postId
                        published: false
                    }) {
                        commentId
                    }
                }""";
        Long commentId = graphQlTester
                .document(addCommentMutation)
                .variable("postId", String.valueOf(postIdForComment))
                .execute()
                .path("addCommentToPost.commentId")
                .entity(Long.class)
                .get();

        var byIdQuery = """
                query postCommentById($id: ID!) {
                    postCommentById(id: $id) {
                        commentId
                        title
                    }
                }""";
        graphQlTester
                .document(byIdQuery)
                .variable("id", commentId)
                .execute()
                .path("postCommentById.title")
                .entity(String.class)
                .isEqualTo("NewComment");

        var updateMutation = """
                mutation updatePostComment($id: ID!) {
                    updatePostComment(id: $id, commentInput: {
                        title: "UpdatedComment"
                        content: "UpdatedCommentContent"
                        published: true
                    }) {
                        commentId
                        title
                        published
                    }
                }""";
        graphQlTester
                .document(updateMutation)
                .variable("id", commentId)
                .execute()
                .path("updatePostComment.title")
                .entity(String.class)
                .isEqualTo("UpdatedComment")
                .path("updatePostComment.published")
                .entity(Boolean.class)
                .isEqualTo(true);

        var deleteMutation = """
                mutation deletePostComment($id: ID!) {
                    deletePostComment(id: $id)
                }""";
        graphQlTester
                .document(deleteMutation)
                .variable("id", commentId)
                .execute()
                .path("deletePostComment")
                .entity(Boolean.class)
                .isEqualTo(true);
    }

    @Test
    @Order(9)
    void postDetailsPaginatedAndUpdate() {
        var allDetailsQuery = """
                query {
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
                        }
                    }
                }""";
        Long detailsId = graphQlTester
                .document(allDetailsQuery)
                .execute()
                .path("allPostDetails.edges[*].node.id")
                .entityList(Long.class)
                .hasSize(2)
                .path("allPostDetails.pageInfo.hasNextPage")
                .entity(Boolean.class)
                .isEqualTo(true)
                .path("allPostDetails.edges[0].node.id")
                .entity(Long.class)
                .get();

        var byIdQuery = """
                query postDetailsById($id: ID!) {
                    postDetailsById(id: $id) {
                        id
                        detailsKey
                    }
                }""";
        graphQlTester
                .document(byIdQuery)
                .variable("id", detailsId)
                .execute()
                .path("postDetailsById.id")
                .entity(Long.class)
                .isEqualTo(detailsId);

        var updateMutation = """
                mutation updatePostDetails($id: ID!) {
                    updatePostDetails(id: $id, postDetailsInput: {
                        detailsKey: "updated-key"
                        createdBy: "updated-user"
                    }) {
                        id
                        detailsKey
                        createdBy
                    }
                }""";
        graphQlTester
                .document(updateMutation)
                .variable("id", detailsId)
                .execute()
                .path("updatePostDetails.detailsKey")
                .entity(String.class)
                .isEqualTo("updated-key");
    }

    @Test
    @Order(10)
    void tagsPaginatedAndCrudById() {
        var createTagMutation = """
                mutation {
                    createTag(tagName: "graphql-tag", tagDescription: "GraphQL Tag") {
                        id
                        tagName
                    }
                }""";
        Long tagId = graphQlTester
                .document(createTagMutation)
                .execute()
                .path("createTag.id")
                .entity(Long.class)
                .get();

        var allTagsQuery = """
                query {
                    allTags(first: 1) {
                        edges {
                            node {
                                id
                                tagName
                            }
                            cursor
                        }
                        pageInfo {
                            hasNextPage
                        }
                    }
                }""";
        graphQlTester
                .document(allTagsQuery)
                .execute()
                .path("allTags.edges[*].node.tagName")
                .entityList(String.class)
                .hasSize(1)
                .path("allTags.pageInfo.hasNextPage")
                .entity(Boolean.class)
                .isEqualTo(true);

        var tagByIdQuery = """
                query tagById($id: ID!) {
                    tagById(id: $id) {
                        id
                        tagName
                    }
                }""";
        graphQlTester
                .document(tagByIdQuery)
                .variable("id", tagId)
                .execute()
                .path("tagById.tagName")
                .entity(String.class)
                .isEqualTo("graphql-tag");

        var updateTagMutation = """
                mutation updateTag($id: ID!) {
                    updateTag(id: $id, tagInput: {
                        tagName: "graphql-tag-updated"
                        tagDescription: "Updated description"
                    }) {
                        id
                        tagName
                        tagDescription
                    }
                }""";
        graphQlTester
                .document(updateTagMutation)
                .variable("id", tagId)
                .execute()
                .path("updateTag.tagName")
                .entity(String.class)
                .isEqualTo("graphql-tag-updated");

        var deleteTagMutation = """
                mutation deleteTagById($id: ID!) {
                    deleteTagById(id: $id)
                }""";
        graphQlTester
                .document(deleteTagMutation)
                .variable("id", tagId)
                .execute()
                .path("deleteTagById")
                .entity(Boolean.class)
                .isEqualTo(true);
    }
}
