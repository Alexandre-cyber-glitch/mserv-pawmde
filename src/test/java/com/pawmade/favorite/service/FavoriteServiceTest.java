package com.pawmade.favorite.service;

import com.pawmade.favorite.constant.FavoriteCategory;
import com.pawmade.favorite.constant.FavoriteSentiment;
import com.pawmade.favorite.dto.SaveFavoriteRequest;
import com.pawmade.favorite.entity.FavoriteEntryEntity;
import com.pawmade.favorite.exception.FavoriteEntryNotFoundException;
import com.pawmade.favorite.exception.InvalidFavoriteException;
import com.pawmade.favorite.repository.FavoriteEntryRepository;
import com.pawmade.living.entity.DogEntity;
import com.pawmade.living.exception.LivingNotFoundException;
import com.pawmade.living.repository.LivingRepository;
import com.pawmade.photo.builder.PhotoUrlBuilder;
import com.pawmade.photo.entity.PhotoEntity;
import com.pawmade.photo.repository.PhotoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.pawmade.TestLivings.dog;
import static com.pawmade.TestLivings.photo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    @Mock
    FavoriteEntryRepository entryRepository;
    @Mock
    LivingRepository livingRepository;
    @Mock
    PhotoRepository photoRepository;

    FavoriteService service;
    DogEntity rex;

    @BeforeEach
    void setUp() {
        service = new FavoriteService(entryRepository, livingRepository, photoRepository, new PhotoUrlBuilder());
        rex = dog(1);
    }

    private static SaveFavoriteRequest request(String title, List<UUID> photoIds) {
        return new SaveFavoriteRequest(FavoriteCategory.TOY, FavoriteSentiment.LOVES, title,
                "  ", LocalDate.of(2026, 12, 5), photoIds);
    }

    private FavoriteEntryEntity entry(long id) {
        var e = new FavoriteEntryEntity();
        e.setId(id);
        e.setLiving(rex);
        e.setCategory(FavoriteCategory.TOY);
        e.setSentiment(FavoriteSentiment.LOVES);
        e.setTitle("Rope knot");
        e.setNotedOn(LocalDate.of(2026, 9, 20));
        return e;
    }

    private void saveReturnsWithId() {
        when(entryRepository.save(any())).thenAnswer(i -> {
            FavoriteEntryEntity e = i.getArgument(0);
            e.setId(7L);
            return e;
        });
    }

    @Test
    void createTrimsTextAndLinksPhotosInOrderWithoutDuplicates() {
        var a = photo(rex);
        var b = photo(rex);
        when(livingRepository.findById(1L)).thenReturn(Optional.of(rex));
        when(photoRepository.findAllById(anyIterable())).thenReturn(List.of(a, b));
        saveReturnsWithId();

        var response = service.create(1L, request("  Squeaky duck ", List.of(b.getId(), a.getId(), b.getId())));

        assertThat(response.id()).isEqualTo(7L);
        assertThat(response.title()).isEqualTo("Squeaky duck");
        assertThat(response.note()).isNull();
        assertThat(response.photos()).extracting(p -> p.id()).containsExactly(b.getId(), a.getId());
        assertThat(response.photos().get(0).url()).isEqualTo("/api/photos/" + b.getId() + "/content");
    }

    @Test
    void photoFromAnotherPetsGalleryIsRejected() {
        PhotoEntity foreign = photo(dog(2));
        when(livingRepository.findById(1L)).thenReturn(Optional.of(rex));
        when(photoRepository.findAllById(anyIterable())).thenReturn(List.of(foreign));

        assertThatThrownBy(() -> service.create(1L, request("Duck", List.of(foreign.getId()))))
                .isInstanceOf(InvalidFavoriteException.class)
                .hasMessageContaining(foreign.getId().toString());
        verify(entryRepository, never()).save(any());
    }

    @Test
    void unknownPhotoIsRejected() {
        var missing = UUID.randomUUID();
        when(livingRepository.findById(1L)).thenReturn(Optional.of(rex));
        when(photoRepository.findAllById(anyIterable())).thenReturn(List.of());

        assertThatThrownBy(() -> service.create(1L, request("Duck", List.of(missing))))
                .isInstanceOf(InvalidFavoriteException.class);
    }

    @Test
    void createForAnUnknownLivingIs404() {
        when(livingRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(1L, request("Duck", null)))
                .isInstanceOf(LivingNotFoundException.class);
    }

    @Test
    void updateReplacesThePhotos() {
        var existing = entry(3);
        existing.getPhotos().add(photo(rex));
        when(entryRepository.findByIdAndLivingId(3L, 1L)).thenReturn(Optional.of(existing));

        var response = service.update(1L, 3L, request("Yellow duck", List.of()));

        assertThat(response.title()).isEqualTo("Yellow duck");
        assertThat(existing.getPhotos()).isEmpty();
        verifyNoInteractions(photoRepository);
    }

    @Test
    void entryOfAnotherPetIs404() {
        when(entryRepository.findByIdAndLivingId(3L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(1L, 3L, request("Duck", null)))
                .isInstanceOf(FavoriteEntryNotFoundException.class);
        assertThatThrownBy(() -> service.delete(1L, 3L))
                .isInstanceOf(FavoriteEntryNotFoundException.class);
    }

    @Test
    void deleteRemovesOnlyTheEntry() {
        var existing = entry(3);
        when(entryRepository.findByIdAndLivingId(3L, 1L)).thenReturn(Optional.of(existing));

        service.delete(1L, 3L);

        verify(entryRepository).delete(existing);
        verifyNoInteractions(photoRepository);
    }

    @Test
    void journalOfUnknownLivingIs404() {
        when(livingRepository.existsById(9L)).thenReturn(false);

        assertThatThrownBy(() -> service.findByLiving(9L)).isInstanceOf(LivingNotFoundException.class);
    }

    @Test
    void journalComputesTheCurrentFavorites() {
        when(livingRepository.existsById(1L)).thenReturn(true);
        when(entryRepository.findByLivingIdOrderByNotedOnDescIdDesc(1L)).thenReturn(List.of(entry(3)));

        var response = service.findByLiving(1L);

        assertThat(response.entries()).hasSize(1);
        assertThat(response.current()).singleElement().extracting(c -> c.title()).isEqualTo("Rope knot");
    }

    @Test
    void deleteAllForRemovesTheWholeJournal() {
        var entries = List.of(entry(3), entry(4));
        when(entryRepository.findByLivingIdOrderByNotedOnDescIdDesc(1L)).thenReturn(entries);

        service.deleteAllFor(1L);

        verify(entryRepository).deleteAll(entries);
        verify(entryRepository).flush();
    }
}
