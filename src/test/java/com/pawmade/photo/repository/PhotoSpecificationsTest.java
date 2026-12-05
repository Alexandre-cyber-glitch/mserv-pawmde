package com.pawmade.photo.repository;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.springframework.data.jpa.domain.Specification.allOf;

/**
 * Spring Data JPA 4 refuse les Specification null : un filtre absent doit
 * renvoyer unrestricted(), sinon "All photos" sans filtre plante (500).
 */
class PhotoSpecificationsTest {

    @Test
    void un_filtre_absent_ne_renvoie_jamais_null() {
        assertThat(PhotoSpecifications.livingIs(null)).isNotNull();
        assertThat(PhotoSpecifications.takenFrom(null)).isNotNull();
        assertThat(PhotoSpecifications.takenBefore(null)).isNotNull();
    }

    @Test
    void on_peut_combiner_filtres_presents_et_absents() {
        assertThatCode(() -> allOf(
                PhotoSpecifications.livingIs(1L),
                PhotoSpecifications.takenFrom(null),
                PhotoSpecifications.takenBefore(LocalDateTime.now())))
                .doesNotThrowAnyException();
    }
}
