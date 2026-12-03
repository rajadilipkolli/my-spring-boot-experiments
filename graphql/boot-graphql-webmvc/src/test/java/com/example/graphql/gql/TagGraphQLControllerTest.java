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
import com.example.graphql.model.request.TagsRequest;
import com.example.graphql.model.response.TagResponse;
import com.example.graphql.services.TagService;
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

@GraphQlTest(TagGraphQLController.class)
@Import(GraphQlConfiguration.class)
class TagGraphQLControllerTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @MockitoBean
    TagService tagService;

    @Test
    void allTags() {
        TagResponse tag1 = new TagResponse(1L, "tag1", "desc1");
        TagResponse tag2 = new TagResponse(2L, "tag2", "desc2");
        Window<TagResponse> window = Window.from(List.of(tag1, tag2), ScrollPosition::offset, false);
        given(tagService.findAllTags(any(), anyInt())).willReturn(window);

        var query = """
                    query {
                        allTags(first: 2) {
                            edges {
                                node {
                                    id
                                    tagName
                                    tagDescription
                                }
                                cursor
                            }
                            pageInfo {
                                hasNextPage
                                hasPreviousPage
                            }
                        }
                    }
                """;
        graphQlTester
                .document(query)
                .execute()
                .path("allTags.edges[*].node.tagName")
                .entityList(String.class)
                .satisfies(names -> assertThat(names).containsExactly("tag1", "tag2"))
                .path("allTags.pageInfo.hasNextPage")
                .entity(Boolean.class)
                .isEqualTo(false);

        verify(tagService, times(1)).findAllTags(any(), anyInt());
        verifyNoMoreInteractions(tagService);
    }

    @Test
    void tagById_found() {
        TagResponse tag = new TagResponse(1L, "tag1", "desc1");
        given(tagService.findTagById(1L)).willReturn(Optional.of(tag));

        var query = """
            query tagById($id: ID!) {
                tagById(id: $id) {
                    id
                    tagName
                    tagDescription
                }
            }
        """;
        graphQlTester
                .document(query)
                .variable("id", 1L)
                .execute()
                .path("tagById.tagName")
                .entity(String.class)
                .isEqualTo("tag1");

        verify(tagService, times(1)).findTagById(1L);
        verifyNoMoreInteractions(tagService);
    }

    @Test
    void tagById_notFound() {
        given(tagService.findTagById(99L)).willReturn(Optional.empty());

        var query = """
            query tagById($id: ID!) {
                tagById(id: $id) {
                    id
                    tagName
                }
            }
        """;
        graphQlTester.document(query).variable("id", 99L).execute().errors().satisfy(errors -> {
            assertThat(errors).hasSize(1);
            assertThat(errors.getFirst().getErrorType()).isEqualTo(NOT_FOUND);
            assertThat(errors.getFirst().getMessage()).isEqualTo("Tag: 99 was not found.");
        });

        verify(tagService, times(1)).findTagById(99L);
        verifyNoMoreInteractions(tagService);
    }

    @Test
    void findTagByName_found() {
        TagResponse tag = new TagResponse(null, "tag1", "desc1");
        given(tagService.findTagByName("tag1")).willReturn(Optional.of(tag));

        var query = """
            query findTagByName($tagName: String!) {
                findTagByName(tagName: $tagName) {
                    tagName
                }
            }
        """;
        graphQlTester
                .document(query)
                .variable("tagName", "tag1")
                .execute()
                .path("findTagByName.tagName")
                .entity(String.class)
                .isEqualTo("tag1");

        verify(tagService, times(1)).findTagByName("tag1");
        verifyNoMoreInteractions(tagService);
    }

    @Test
    void findTagByName_notFound() {
        given(tagService.findTagByName("notfound")).willReturn(Optional.empty());

        var query = """
            query findTagByName($tagName: String!) {
                findTagByName(tagName: $tagName) {
                    tagName
                }
            }
        """;
        graphQlTester
                .document(query)
                .variable("tagName", "notfound")
                .execute()
                .errors()
                .satisfy(errors -> assertThat(errors).isNotEmpty());

        verify(tagService, times(1)).findTagByName("notfound");
        verifyNoMoreInteractions(tagService);
    }

    @Test
    void createTag() {
        TagResponse tagResponse = new TagResponse(null, "tag3", "desc3");
        given(tagService.saveTag("tag3", "desc3")).willReturn(tagResponse);

        var mutation = """
            mutation {
                createTag(tagName: "tag3", tagDescription: "desc3") {
                    tagName
                    tagDescription
                }
            }
        """;
        graphQlTester
                .document(mutation)
                .execute()
                .path("createTag")
                .entity(TagResponse.class)
                .satisfies(created -> {
                    assertThat(created.tagName()).isEqualTo("tag3");
                    assertThat(created.tagDescription()).isEqualTo("desc3");
                });

        verify(tagService, times(1)).saveTag("tag3", "desc3");
        verifyNoMoreInteractions(tagService);
    }

    @Test
    void updateTagDescription() {
        TagResponse tagResponse = new TagResponse(null, "tag4", "newdesc");
        given(tagService.updateTag("tag4", "newdesc")).willReturn(tagResponse);

        var mutation = """
            mutation {
                updateTagDescription(tagName: "tag4", tagDescription: "newdesc") {
                    tagName
                    tagDescription
                }
            }
        """;
        graphQlTester
                .document(mutation)
                .execute()
                .path("updateTagDescription")
                .entity(TagResponse.class)
                .satisfies(updated -> {
                    assertThat(updated.tagName()).isEqualTo("tag4");
                    assertThat(updated.tagDescription()).isEqualTo("newdesc");
                });

        verify(tagService, times(1)).updateTag("tag4", "newdesc");
        verifyNoMoreInteractions(tagService);
    }

    @Test
    void deleteTag() {
        // deleteTag returns boolean true, just verify service call
        var mutation = """
            mutation {
                deleteTag(tagName: "tag5")
            }
        """;

        // No need to stub, as deleteTagByName is void
        graphQlTester
                .document(mutation)
                .execute()
                .path("deleteTag")
                .entity(Boolean.class)
                .isEqualTo(true);

        verify(tagService, times(1)).deleteTagByName("tag5");
        verifyNoMoreInteractions(tagService);
    }

    @Test
    void updateTag_found() {
        TagsRequest req = new TagsRequest("tag6", "updated desc");
        TagResponse tagResponse = new TagResponse(1L, "tag6", "updated desc");
        given(tagService.existsTagById(1L)).willReturn(true);
        given(tagService.updateTag(1L, req)).willReturn(tagResponse);

        var mutation = """
            mutation updateTag($id: ID!, $tagInput: TagsInput!) {
                updateTag(id: $id, tagInput: $tagInput) {
                    id
                    tagName
                    tagDescription
                }
            }
        """;
        graphQlTester
                .document(mutation)
                .variable("id", 1L)
                .variable("tagInput", Map.of("tagName", "tag6", "tagDescription", "updated desc"))
                .execute()
                .path("updateTag.tagDescription")
                .entity(String.class)
                .isEqualTo("updated desc");

        verify(tagService, times(1)).existsTagById(1L);
        verify(tagService, times(1)).updateTag(1L, req);
        verifyNoMoreInteractions(tagService);
    }

    @Test
    void deleteTagById_found() {
        given(tagService.existsTagById(1L)).willReturn(true);
        doNothing().when(tagService).deleteTagById(1L);

        var mutation = """
            mutation deleteTagById($id: ID!) {
                deleteTagById(id: $id)
            }
        """;
        graphQlTester
                .document(mutation)
                .variable("id", 1L)
                .execute()
                .path("deleteTagById")
                .entity(Boolean.class)
                .isEqualTo(true);

        verify(tagService, times(1)).existsTagById(1L);
        verify(tagService, times(1)).deleteTagById(1L);
        verifyNoMoreInteractions(tagService);
    }

    @Test
    void deleteTagById_notFound() {
        given(tagService.existsTagById(99L)).willReturn(false);

        var mutation = """
            mutation deleteTagById($id: ID!) {
                deleteTagById(id: $id)
            }
        """;
        graphQlTester.document(mutation).variable("id", 99L).execute().errors().satisfy(errors -> {
            assertThat(errors).hasSize(1);
            assertThat(errors.getFirst().getErrorType()).isEqualTo(NOT_FOUND);
            assertThat(errors.getFirst().getMessage()).isEqualTo("Tag: 99 was not found.");
        });

        verify(tagService, times(1)).existsTagById(99L);
        verifyNoMoreInteractions(tagService);
    }
}
