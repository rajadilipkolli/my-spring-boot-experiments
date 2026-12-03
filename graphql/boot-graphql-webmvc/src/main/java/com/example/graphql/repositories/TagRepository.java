package com.example.graphql.repositories;

import com.example.graphql.entities.TagEntity;
import java.util.Optional;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Window;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<@NonNull TagEntity, Long> {

    Optional<TagEntity> findByTagNameIgnoreCase(String tagName);

    void deleteByTagName(String tagName);

    Window<TagEntity> findAllBy(ScrollPosition position, Limit limit, Sort sort);
}
