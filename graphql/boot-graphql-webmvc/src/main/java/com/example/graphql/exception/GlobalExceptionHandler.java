package com.example.graphql.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ProblemDetail onException(
            MethodArgumentNotValidException methodArgumentNotValidException, HttpServletRequest request) {
        ProblemDetail problemDetail =
                ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(400), "Invalid request content.");
        problemDetail.setInstance(URI.create(request.getRequestURI()));
        problemDetail.setTitle("Constraint Violation");
        problemDetail.setType(URI.create("https://api.graphql-webmvc.com/errors/validation"));
        List<ApiValidationError> validationErrorsList = methodArgumentNotValidException.getAllErrors().stream()
                .map(objectError -> {
                    FieldError fieldError = (FieldError) objectError;
                    return new ApiValidationError(
                            fieldError.getObjectName(),
                            fieldError.getField(),
                            fieldError.getRejectedValue(),
                            Objects.requireNonNull(fieldError.getDefaultMessage(), ""));
                })
                .sorted(Comparator.comparing(ApiValidationError::field))
                .toList();
        problemDetail.setProperty("violations", validationErrorsList);
        return problemDetail;
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail onException(Exception exception, HttpServletRequest request) {
        if (exception instanceof RestControllerException restControllerException) {
            ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                    restControllerException.getHttpStatus(), restControllerException.getMessage());
            problemDetail.setInstance(URI.create(request.getRequestURI()));
            problemDetail.setType(URI.create("https://api.graphql-webmvc.com/errors/not-found"));
            return problemDetail;
        } else {
            ProblemDetail problemDetail =
                    ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(500), exception.getMessage());
            problemDetail.setInstance(URI.create(request.getRequestURI()));
            problemDetail.setType(URI.create("https://api.graphql-webmvc.com/errors/internal-server-error"));
            return problemDetail;
        }
    }

    record ApiValidationError(String object, String field, Object rejectedValue, String message) {}
}
