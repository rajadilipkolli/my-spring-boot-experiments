package com.example.graphql.services;

import com.example.graphql.config.logging.Loggable;
import com.example.graphql.entities.PostDetailsEntity;
import com.example.graphql.model.request.PostDetailsRequest;
import com.example.graphql.model.response.PostDetailsResponse;
import com.example.graphql.repositories.PostDetailsRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.core.convert.ConversionService;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Window;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@Loggable
public class PostDetailsService {

    private final PostDetailsRepository postDetailsRepository;
    private final ConversionService appConversionService;

    public PostDetailsService(PostDetailsRepository postDetailsRepository, ConversionService appConversionService) {
        this.postDetailsRepository = postDetailsRepository;
        this.appConversionService = appConversionService;
    }

    public List<PostDetailsResponse> findAllPostDetails() {
        return postDetailsRepository.findAllDetails().stream()
                .map(postDetailsInfo -> appConversionService.convert(postDetailsInfo, PostDetailsResponse.class))
                .toList();
    }

    public Optional<PostDetailsResponse> findPostDetailsById(Long id) {
        return postDetailsRepository
                .findByDetailsId(id)
                .map(postDetailsInfo -> appConversionService.convert(postDetailsInfo, PostDetailsResponse.class));
    }

    public Optional<PostDetailsEntity> findDetailsById(Long id) {
        return postDetailsRepository.findById(id);
    }

    @Transactional
    public Optional<PostDetailsResponse> updatePostDetails(
            PostDetailsEntity postDetailsObj, PostDetailsRequest postDetailsRequest) {
        postDetailsObj.setDetailsKey(postDetailsRequest.detailsKey());
        if (postDetailsRequest.createdBy() != null) {
            postDetailsObj.setCreatedBy(postDetailsRequest.createdBy());
        }
        PostDetailsEntity persistedDetails = postDetailsRepository.save(postDetailsObj);
        return Optional.ofNullable(appConversionService.convert(persistedDetails, PostDetailsResponse.class));
    }

    public long countPostDetails() {
        return postDetailsRepository.count();
    }

    public Window<PostDetailsResponse> findAllPostDetails(ScrollPosition scrollPosition, int limit) {
        var detailsWindow = postDetailsRepository.findAllBy(
                scrollPosition == null ? ScrollPosition.offset() : scrollPosition, Limit.of(limit), Sort.by("id"));
        return detailsWindow.map(details -> appConversionService.convert(details, PostDetailsResponse.class));
    }
}
