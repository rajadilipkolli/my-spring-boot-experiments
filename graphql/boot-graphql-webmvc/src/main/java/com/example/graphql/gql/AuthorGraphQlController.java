package com.example.graphql.gql;

import com.example.graphql.entities.PostEntity;
import com.example.graphql.entities.TagEntity;
import com.example.graphql.exception.AuthorNotFoundException;
import com.example.graphql.model.request.AuthorRequest;
import com.example.graphql.model.response.AuthorResponse;
import com.example.graphql.model.response.PostCommentResponse;
import com.example.graphql.model.response.PostResponse;
import com.example.graphql.projections.PostInfo;
import com.example.graphql.services.AuthorService;
import com.example.graphql.services.PostCommentService;
import com.example.graphql.services.PostService;
import com.example.graphql.services.TagService;
import com.example.graphql.utils.PageUtils;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Window;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.query.ScrollSubrange;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;

@Controller
@Validated
public class AuthorGraphQlController {

    private static final Logger log = LoggerFactory.getLogger(AuthorGraphQlController.class);

    private final AuthorService authorService;

    private final PostService postService;

    private final PostCommentService postCommentService;

    private final TagService tagService;

    public AuthorGraphQlController(
            AuthorService authorService,
            PostService postService,
            PostCommentService postCommentService,
            TagService tagService) {
        this.authorService = authorService;
        this.postService = postService;
        this.postCommentService = postCommentService;
        this.tagService = tagService;
    }

    @BatchMapping(typeName = "Author")
    public Map<AuthorResponse, List<PostInfo>> posts(List<AuthorResponse> authorResponses) {
        log.info("Fetching PostInformation by AuthorIds");
        List<Long> authorIds = authorResponses.stream().map(AuthorResponse::id).toList();

        var authorPostsMap = this.postService.getPostByAuthorIdIn(authorIds);

        return authorResponses.stream()
                .collect(Collectors.toMap(
                        Function.identity(), author -> authorPostsMap.getOrDefault(author.id(), new ArrayList<>())));
    }

    @BatchMapping(typeName = "Post")
    public Map<Object, List<PostCommentResponse>> comments(List<Object> posts) {
        log.info("Fetching PostComments by PostIds");
        List<Long> postIds = posts.stream().map(this::extractPostId).toList();

        var postCommentsMap = this.postCommentService.getCommentsByPostIdIn(postIds);

        return posts.stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        post -> postCommentsMap.getOrDefault(extractPostId(post), new ArrayList<>())));
    }

    @BatchMapping(typeName = "Post")
    public Map<Object, List<?>> tags(List<Object> posts) {
        log.info("Fetching Tags by PostIds");
        Map<Object, List<?>> result = new HashMap<>();
        List<Object> postsToFetch = new ArrayList<>();
        for (Object post : posts) {
            if (post instanceof PostResponse postResponse && postResponse.tags() != null) {
                result.put(post, postResponse.tags());
            } else {
                postsToFetch.add(post);
            }
        }
        if (!postsToFetch.isEmpty()) {
            List<Long> postIds = postsToFetch.stream().map(this::extractPostId).toList();
            Map<Long, List<TagEntity>> tagsMap = this.tagService.getTagsByPostIdIn(postIds);
            for (Object post : postsToFetch) {
                result.put(post, tagsMap.getOrDefault(extractPostId(post), new ArrayList<>()));
            }
        }
        return result;
    }

    private Long extractPostId(Object post) {
        return switch (post) {
            case PostInfo info -> info.getId();
            case PostResponse response -> response.id();
            case PostEntity entity -> entity.getId();
            default -> throw new IllegalArgumentException("Unsupported Post source type: " + post.getClass());
        };
    }

    @QueryMapping
    public Window<AuthorResponse> allAuthors(ScrollSubrange subrange) {
        return this.authorService.findAllAuthors(
                PageUtils.resolveScrollPosition(subrange), PageUtils.resolveScrollCount(subrange));
    }

    @QueryMapping
    public AuthorResponse authorById(@Argument("id") Long id) {
        return this.authorService.findAuthorById(id).orElseThrow(() -> new AuthorNotFoundException(id));
    }

    @QueryMapping
    public AuthorResponse findAuthorByEmailId(@Argument("email") String email) {
        return this.authorService.findAuthorByEmailId(email).orElseThrow(() -> new AuthorNotFoundException(email));
    }

    @MutationMapping
    public AuthorResponse createAuthor(@Valid @Argument("authorInput") AuthorRequest authorRequest) {
        return this.authorService.saveAuthor(authorRequest);
    }

    @MutationMapping
    public AuthorResponse updateAuthor(
            @Argument("id") Long id, @Valid @Argument("authorInput") AuthorRequest authorRequest) {
        return this.authorService.updateAuthor(authorRequest, id).orElseThrow(() -> new AuthorNotFoundException(id));
    }

    @MutationMapping
    public boolean deleteAuthor(@Argument("id") Long id) {
        if (!this.authorService.existsAuthorById(id)) {
            throw new AuthorNotFoundException(id);
        }
        this.authorService.deleteAuthorById(id);
        return true;
    }
}
