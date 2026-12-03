package com.example.graphql.model.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;

public record PostDetailsResponse(@JsonIgnore Long id, String detailsKey, LocalDateTime createdAt, String createdBy) {}
