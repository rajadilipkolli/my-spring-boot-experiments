package com.example.graphql.gql;

import com.example.graphql.entities.PostEntity;
import com.example.graphql.exception.PostNotFoundException;
import com.example.graphql.model.request.NewPostRequest;
import com.example.graphql.model.response.PostResponse;
import com.example.graphql.projections.PostInfo;
import com.example.graphql.services.PostService;
import com.example.graphql.utils.PageUtils;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Window;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.query.ScrollSubrange;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

@Controller
@Validated
public class PostQlController {

    private final PostService postService;

    public PostQlController(PostService postService) {
        this.postService = postService;
    }

    @QueryMapping
    public Window<PostResponse> allPosts(ScrollSubrange subrange) {
        return this.postService.findAllPosts(
                PageUtils.resolveScrollPosition(subrange), PageUtils.resolveScrollCount(subrange));
    }

    @QueryMapping
    public PostResponse postById(@Argument("id") Long id) {
        return this.postService.findPostById(id).orElseThrow(() -> new PostNotFoundException(id));
    }

    @QueryMapping
    public List<PostInfo> allPostsByEmail(@Argument("email") String email) {
        return this.postService.findAllPostsByAuthorEmail(email);
    }

    @MutationMapping
    public PostEntity createPost(@Valid @Argument("newPostRequest") NewPostRequest newPostRequest) {
        return this.postService.createPost(newPostRequest);
    }

    @MutationMapping
    public PostResponse updatePost(
            @Argument("id") Long id, @Valid @Argument("newPostRequest") NewPostRequest newPostRequest) {
        return this.postService.updatePost(id, newPostRequest).orElseThrow(() -> new PostNotFoundException(id));
    }

    @MutationMapping
    public boolean deletePost(@Argument("id") Long id) {
        if (!this.postService.existsPostById(id)) {
            throw new PostNotFoundException(id);
        }
        this.postService.deletePostById(id);
        return true;
    }
}
