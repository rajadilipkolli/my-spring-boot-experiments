package com.example.graphql.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdatePostCommentRequest(
        @NotBlank(message = "CommentTitle must not be blank") String title,

        @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "CommentContent must not be blank")
        String content,

        Boolean published) {}
