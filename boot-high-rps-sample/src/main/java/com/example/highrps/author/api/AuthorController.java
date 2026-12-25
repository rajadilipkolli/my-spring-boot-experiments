package com.example.highrps.author.api;

import com.example.highrps.author.command.AuthorCommandResult;
import com.example.highrps.author.command.AuthorCommandService;
import com.example.highrps.author.command.CreateAuthorCommand;
import com.example.highrps.author.command.UpdateAuthorCommand;
import com.example.highrps.author.dto.AuthorRequest;
import com.example.highrps.author.query.AuthorProjection;
import com.example.highrps.author.query.AuthorQuery;
import com.example.highrps.author.query.AuthorQueryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Validated
@RestController
@RequestMapping("/author")
public class AuthorController {

    private final AuthorCommandService authorCommandService;
    private final AuthorQueryService authorQueryService;

    public AuthorController(AuthorCommandService authorCommandService, AuthorQueryService authorQueryService) {
        this.authorCommandService = authorCommandService;
        this.authorQueryService = authorQueryService;
    }

    /**
     * Retrieves an author by email address.
     *
     * @param email the author's email address
     * @return the matching author
     */
    @GetMapping("/{email}")
    public ResponseEntity<AuthorProjection> getAuthorByEmail(@PathVariable String email) {
        AuthorProjection resp = authorQueryService.getAuthor(new AuthorQuery(email.toLowerCase(Locale.ROOT)));
        return ResponseEntity.ok(resp);
    }

    /**
     * Creates an author from the supplied request.
     *
     * @param newAuthorRequest the author details
     * @return a future containing the created author response
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public CompletableFuture<ResponseEntity<AuthorCommandResult>> createAuthor(
            @RequestBody @Valid AuthorRequest newAuthorRequest) {
        CreateAuthorCommand cmd = new CreateAuthorCommand(
                newAuthorRequest.email().toLowerCase(Locale.ROOT),
                newAuthorRequest.firstName(),
                newAuthorRequest.middleName(),
                newAuthorRequest.lastName(),
                newAuthorRequest.mobile(),
                LocalDateTime.now());
        var uriBuilder = ServletUriComponentsBuilder.fromCurrentRequest();
        return authorCommandService.createAuthor(cmd).thenApply(resp -> {
            URI location = uriBuilder
                    .path("/{email}")
                    .buildAndExpand(newAuthorRequest.email())
                    .toUri();
            return ResponseEntity.created(location).body(resp);
        });
    }

    /**
     * Updates the author identified by email.
     *
     * @param email the author's current email address
     * @param newAuthorRequest the replacement author details
     * @return a future containing the updated author response
     */
    @PutMapping(
            value = "/{email}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public CompletableFuture<ResponseEntity<AuthorCommandResult>> updateAuthor(
            @PathVariable String email, @RequestBody @Valid AuthorRequest newAuthorRequest) {
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        UpdateAuthorCommand cmd = new UpdateAuthorCommand(
                normalizedEmail,
                newAuthorRequest.firstName(),
                newAuthorRequest.middleName(),
                newAuthorRequest.lastName(),
                newAuthorRequest.mobile(),
                LocalDateTime.now());
        return authorCommandService.updateAuthor(cmd).thenApply(ResponseEntity::ok);
    }

    @DeleteMapping("/{email}")
    public CompletableFuture<ResponseEntity<Void>> deleteAuthor(@PathVariable @NotBlank String email) {
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        return authorCommandService
                .deleteAuthor(normalizedEmail)
                .thenApply(v -> ResponseEntity.noContent().build());
    }
}
