package com.example.graphql.repositories;

import com.example.graphql.entities.PostEntity;
import com.example.graphql.projections.PostInfo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Window;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<PostEntity, Long> {
    @EntityGraph(attributePaths = {"authorEntity"})
    List<PostInfo> findByAuthorEntity_IdIn(List<Long> authorIdsList);

    List<PostInfo> findByAuthorEntity_EmailIgnoreCase(String email);

    @EntityGraph(attributePaths = {"details"})
    Window<PostEntity> findAllBy(ScrollPosition position, Limit limit, Sort sort);

    @EntityGraph(attributePaths = {"tags", "details", "authorEntity", "tags.tagEntity"})
    @Override
    Optional<PostEntity> findById(Long aLong);
}
