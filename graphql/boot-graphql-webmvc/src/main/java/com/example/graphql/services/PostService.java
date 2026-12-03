package com.example.graphql.services;

import com.example.graphql.config.logging.Loggable;
import com.example.graphql.entities.PostEntity;
import com.example.graphql.mapper.NewPostRequestToPostEntityMapper;
import com.example.graphql.model.query.FindQuery;
import com.example.graphql.model.request.NewPostRequest;
import com.example.graphql.model.response.PagedResult;
import com.example.graphql.model.response.PostResponse;
import com.example.graphql.projections.PostInfo;
import com.example.graphql.repositories.AuthorRepository;
import com.example.graphql.repositories.PostRepository;
import com.example.graphql.repositories.TagRepository;
import com.example.graphql.utils.PageUtils;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.core.convert.ConversionService;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Window;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@Loggable
public class PostService {

    private final PostRepository postRepository;
    private final AuthorRepository authorRepository;
    private final TagRepository tagRepository;

    private final ConversionService appConversionService;
    private final NewPostRequestToPostEntityMapper mapNewPostRequestToPostEntityMapper;

    public PostService(
            PostRepository postRepository,
            AuthorRepository authorRepository,
            TagRepository tagRepository,
            ConversionService appConversionService,
            NewPostRequestToPostEntityMapper mapNewPostRequestToPostEntityMapper) {
        this.postRepository = postRepository;
        this.authorRepository = authorRepository;
        this.tagRepository = tagRepository;
        this.appConversionService = appConversionService;
        this.mapNewPostRequestToPostEntityMapper = mapNewPostRequestToPostEntityMapper;
    }

    public PagedResult<PostResponse> findAllPosts(FindQuery findQuery) {
        // create Pageable instance
        Pageable pageable = PageUtils.createPageable(findQuery);

        Page<PostEntity> postsPage = postRepository.findAll(pageable);

        List<PostResponse> postResponseList = postsPage.getContent().stream()
                .map(post -> appConversionService.convert(post, PostResponse.class))
                .toList();

        return new PagedResult<>(postsPage, postResponseList);
    }

    public List<PostInfo> findAllPostsByAuthorEmail(String emailId) {
        return postRepository.findByAuthorEntity_EmailIgnoreCase(emailId);
    }

    public Optional<PostResponse> findPostById(Long id) {
        return postRepository.findById(id).map(post -> appConversionService.convert(post, PostResponse.class));
    }

    public PostResponse savePost(NewPostRequest newPostRequest) {
        return appConversionService.convert(createPost(newPostRequest), PostResponse.class);
    }

    @Transactional
    public void deletePostById(Long id) {
        postRepository.deleteById(id);
    }

    public Map<Long, List<PostInfo>> getPostByAuthorIdIn(List<Long> authorIds) {
        return this.postRepository.findByAuthorEntity_IdIn(authorIds).stream()
                .collect(Collectors.groupingBy(
                        postInfo -> postInfo.getAuthorEntity().getId()));
    }

    @Transactional
    public PostEntity createPost(NewPostRequest newPostRequest) {
        PostEntity postEntity = this.mapNewPostRequestToPostEntityMapper.convert(newPostRequest, tagRepository);
        postEntity.setAuthorEntity(this.authorRepository.getReferenceByEmail(newPostRequest.email()));
        return this.postRepository.save(postEntity);
    }

    @Transactional
    public Optional<PostResponse> updatePost(Long id, NewPostRequest newPostRequest) {
        return postRepository.findById(id).map(postEntity -> {
            mapNewPostRequestToPostEntityMapper.updatePostEntity(newPostRequest, postEntity, tagRepository);
            PostEntity updatedPostEntity = postRepository.save(postEntity);
            return appConversionService.convert(updatedPostEntity, PostResponse.class);
        });
    }

    public boolean existsPostById(Long id) {
        return postRepository.existsById(id);
    }

    public Window<PostResponse> findAllPosts(ScrollPosition scrollPosition, int limit) {
        var postWindow = postRepository.findAllBy(
                scrollPosition == null ? ScrollPosition.offset() : scrollPosition, Limit.of(limit), Sort.by("id"));
        return postWindow.map(post -> appConversionService.convert(post, PostResponse.class));
    }
}
