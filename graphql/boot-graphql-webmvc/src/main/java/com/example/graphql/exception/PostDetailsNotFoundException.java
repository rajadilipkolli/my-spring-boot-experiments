package com.example.graphql.exception;

import org.springframework.http.HttpStatus;

public class PostDetailsNotFoundException extends RestControllerException {

    public PostDetailsNotFoundException(Long id) {
        super("PostDetails: " + id + " was not found.", HttpStatus.NOT_FOUND);
    }
}
