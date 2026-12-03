package com.example.graphql.gql;

import com.example.graphql.exception.TagNotFoundException;
import com.example.graphql.model.request.TagsRequest;
import com.example.graphql.model.response.TagResponse;
import com.example.graphql.services.TagService;
import com.example.graphql.utils.PageUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Window;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.query.ScrollSubrange;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

@Controller
@Validated
public class TagGraphQLController {

    private static final Logger log = LoggerFactory.getLogger(TagGraphQLController.class);

    private final TagService tagService;

    public TagGraphQLController(TagService tagService) {
        this.tagService = tagService;
    }

    @QueryMapping
    public Window<TagResponse> allTags(ScrollSubrange subrange) {
        return this.tagService.findAllTags(
                PageUtils.resolveScrollPosition(subrange), PageUtils.resolveScrollCount(subrange));
    }

    @QueryMapping
    public TagResponse tagById(@Argument("id") Long id) {
        return this.tagService.findTagById(id).orElseThrow(() -> new TagNotFoundException(id));
    }

    @QueryMapping
    public TagResponse findTagByName(@Argument("tagName") String tagName) {
        return this.tagService.findTagByName(tagName).orElseThrow(() -> new TagNotFoundException(tagName));
    }

    @MutationMapping
    public TagResponse createTag(
            @NotBlank @Argument("tagName") String tagName, @Argument("tagDescription") String tagDescription) {
        return this.tagService.saveTag(tagName, tagDescription);
    }

    @MutationMapping
    public TagResponse updateTag(@Argument("id") Long id, @Valid @Argument("tagInput") TagsRequest tagInput) {
        if (!this.tagService.existsTagById(id)) {
            throw new TagNotFoundException(id);
        }
        return this.tagService.updateTag(id, tagInput);
    }

    @MutationMapping
    public TagResponse updateTagDescription(
            @NotBlank @Argument("tagName") String tagName,
            @NotBlank @Argument("tagDescription") String tagDescription) {
        return this.tagService.updateTag(tagName, tagDescription);
    }

    @MutationMapping
    public boolean deleteTag(@NotBlank @Argument("tagName") String tagName) {
        this.tagService.deleteTagByName(tagName);
        log.info("Deleted tag with Name :{}", tagName);
        return true;
    }

    @MutationMapping
    public boolean deleteTagById(@Argument("id") Long id) {
        if (!this.tagService.existsTagById(id)) {
            throw new TagNotFoundException(id);
        }
        this.tagService.deleteTagById(id);
        log.info("Deleted tag with Id :{}", id);
        return true;
    }
}
