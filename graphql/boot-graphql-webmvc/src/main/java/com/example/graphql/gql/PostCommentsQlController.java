package com.example.graphql.gql;

import com.example.graphql.exception.PostCommentNotFoundException;
import com.example.graphql.model.request.PostCommentRequest;
import com.example.graphql.model.request.UpdatePostCommentRequest;
import com.example.graphql.model.response.PostCommentResponse;
import com.example.graphql.services.PostCommentService;
import com.example.graphql.utils.PageUtils;
import jakarta.validation.Valid;
import org.springframework.data.domain.Window;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.query.ScrollSubrange;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

@Controller
@Validated
public class PostCommentsQlController {

    private final PostCommentService postCommentService;

    public PostCommentsQlController(PostCommentService postCommentService) {
        this.postCommentService = postCommentService;
    }

    @QueryMapping
    public Window<PostCommentResponse> allPostComments(ScrollSubrange subrange) {
        return this.postCommentService.findAllPostComments(
                PageUtils.resolveScrollPosition(subrange), PageUtils.resolveScrollCount(subrange));
    }

    @QueryMapping
    public PostCommentResponse postCommentById(@Argument("id") Long id) {
        return this.postCommentService.findPostCommentById(id).orElseThrow(() -> new PostCommentNotFoundException(id));
    }

    @MutationMapping
    public PostCommentResponse addCommentToPost(
            @Valid @Argument("addCommentToPostRequest") PostCommentRequest postCommentRequest) {
        return this.postCommentService.addCommentToPost(postCommentRequest);
    }

    @MutationMapping
    public PostCommentResponse updatePostComment(
            @Argument("id") Long id, @Valid @Argument("commentInput") UpdatePostCommentRequest commentInput) {
        return this.postCommentService
                .findCommentById(id)
                .map(comment -> this.postCommentService.updatePostComment(comment, commentInput))
                .orElseThrow(() -> new PostCommentNotFoundException(id));
    }

    @MutationMapping
    public boolean deletePostComment(@Argument("id") Long id) {
        if (!this.postCommentService.existsPostCommentById(id)) {
            throw new PostCommentNotFoundException(id);
        }
        this.postCommentService.deletePostCommentById(id);
        return true;
    }
}
