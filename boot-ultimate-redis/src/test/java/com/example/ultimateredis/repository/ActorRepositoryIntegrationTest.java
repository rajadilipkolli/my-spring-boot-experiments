package com.example.ultimateredis.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.ultimateredis.common.AbstractIntegrationTest;
import com.example.ultimateredis.model.Actor;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ActorRepositoryIntegrationTest extends AbstractIntegrationTest {

    @BeforeEach
    void setUp() {
        actorRepository.deleteAll();
    }

    @Test
    void saveFindByIdDerivedQueriesAndDelete() {
        Actor saved = actorRepository.save(new Actor().setName("Keanu").setAge(59));

        Optional<Actor> foundById = actorRepository.findById(saved.getId());
        assertThat(foundById).isPresent();
        assertThat(foundById.get().getName()).isEqualTo("Keanu");
        assertThat(foundById.get().getAge()).isEqualTo(59);

        assertThat(actorRepository.findByName("Keanu")).isPresent();
        assertThat(actorRepository.findByNameAndAge("Keanu", 59)).isPresent();

        actorRepository.deleteById(saved.getId());
        assertThat(actorRepository.findById(saved.getId())).isEmpty();
    }
}
