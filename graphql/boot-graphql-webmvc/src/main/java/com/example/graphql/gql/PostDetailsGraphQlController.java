package com.example.graphql.gql;

import com.example.graphql.exception.PostDetailsNotFoundException;
import com.example.graphql.model.request.PostDetailsRequest;
import com.example.graphql.model.response.PostDetailsResponse;
import com.example.graphql.services.PostDetailsService;
import com.example.graphql.utils.PageUtils;
import jakarta.validation.Valid;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Window;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.pagination.Subrange;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

@Controller
@Validated
public class PostDetailsGraphQlController {

    private final PostDetailsService postDetailsService;

    public PostDetailsGraphQlController(PostDetailsService postDetailsService) {
        this.postDetailsService = postDetailsService;
    }

    @QueryMapping
    public Window<PostDetailsResponse> allPostDetails(Subrange<ScrollPosition> subrange) {
        return PageUtils.scroll(
                subrange, this.postDetailsService::findAllPostDetails, this.postDetailsService::countPostDetails);
    }

    @QueryMapping
    public PostDetailsResponse postDetailsById(@Argument("id") Long id) {
        return this.postDetailsService.findPostDetailsById(id).orElseThrow(() -> new PostDetailsNotFoundException(id));
    }

    @MutationMapping
    public PostDetailsResponse updatePostDetails(
            @Argument("id") Long id, @Valid @Argument("postDetailsInput") PostDetailsRequest postDetailsInput) {
        return this.postDetailsService
                .findDetailsById(id)
                .flatMap(details -> this.postDetailsService.updatePostDetails(details, postDetailsInput))
                .orElseThrow(() -> new PostDetailsNotFoundException(id));
    }
}
