package com.example.graphql.model.request;

import jakarta.validation.constraints.NotBlank;

public record UpdatePostCommentRequest(
        @NotBlank(message = "CommentTitle must not be blank") String title,

        @NotBlank(message = "CommentContent must not be blank") String content,

        Boolean published) {}
