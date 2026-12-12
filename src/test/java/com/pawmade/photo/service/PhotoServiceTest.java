package com.pawmade.photo.service;

import com.pawmade.favorite.repository.FavoriteEntryRepository;
import com.pawmade.living.exception.LivingNotFoundException;
import com.pawmade.living.repository.LivingRepository;
import com.pawmade.photo.builder.PhotoUrlBuilder;
import com.pawmade.photo.entity.PhotoEntity;
import com.pawmade.photo.exception.InvalidPhotoException;
import com.pawmade.photo.exception.PhotoNotFoundException;
import com.pawmade.photo.repository.PhotoRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.Optional;

import static com.pawmade.TestLivings.dog;
import static com.pawmade.TestLivings.photo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PhotoServiceTest {

    @Mock
    PhotoRepository photoRepository;
    @Mock
    StorageService storageService;
    @Mock
    LivingRepository livingRepository;
    @Mock
    PhotoUrlBuilder photoUrlBuilder;
    @Mock
    FavoriteEntryRepository favoriteEntryRepository;
    @InjectMocks
    PhotoService service;

    /** Simule une transaction : les fichiers ne s'effacent qu'au "commit". */
    @BeforeEach
    void startTransaction() {
        TransactionSynchronizationManager.initSynchronization();
    }

    @AfterEach
    void endTransaction() {
        TransactionSynchronizationManager.clearSynchronization();
    }

    private static void commit() {
        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
    }

    @Test
    void deleteDetachesAvatarUnlinksJournalAndRemovesFileOnlyAfterCommit() {
        var rex = dog(1);
        var photo = photo(rex);
        rex.setAvatarPhoto(photo);
        when(photoRepository.findById(photo.getId())).thenReturn(Optional.of(photo));

        service.delete(1L, photo.getId());

        assertThat(rex.getAvatarPhoto()).isNull();
        verify(favoriteEntryRepository).unlinkPhoto(photo.getId());
        verify(photoRepository).delete(photo);
        verify(storageService, never()).delete(anyString()); // pas encore validé

        commit();
        verify(storageService).delete(photo.getStorageKey());
    }

    @Test
    void cannotDeleteAnotherLivingsPhoto() {
        var photo = photo(dog(2));
        when(photoRepository.findById(photo.getId())).thenReturn(Optional.of(photo));

        assertThatThrownBy(() -> service.delete(1L, photo.getId())).isInstanceOf(PhotoNotFoundException.class);
        verify(photoRepository, never()).delete(any(PhotoEntity.class));
        verifyNoInteractions(favoriteEntryRepository);
    }

    @Test
    void fileThatCannotBeErasedDoesNotFailTheDeletion() {
        var rex = dog(1);
        var photo = photo(rex);
        when(photoRepository.findById(photo.getId())).thenReturn(Optional.of(photo));
        doThrow(new RuntimeException("disk")).when(storageService).delete(anyString());

        service.delete(1L, photo.getId());
        commit(); // ne lève rien : juste un warning dans les logs

        verify(storageService).delete(photo.getStorageKey());
    }

    @Test
    void deleteAllForRemovesEveryFileAfterCommit() {
        var rex = dog(1);
        var a = photo(rex);
        var b = photo(rex);
        when(photoRepository.findByLivingIdOrderByTakenAtDescCreatedAtDesc(1L)).thenReturn(List.of(a, b));

        service.deleteAllFor(1L);
        commit();

        verify(photoRepository).deleteAll(List.of(a, b));
        verify(storageService).delete(a.getStorageKey());
        verify(storageService).delete(b.getStorageKey());
    }

    @Test
    void searchValidatesPaging() {
        assertThatThrownBy(() -> service.search(null, null, null, -1, 20))
                .isInstanceOf(InvalidPhotoException.class);
        assertThatThrownBy(() -> service.search(null, null, null, 0, 0))
                .isInstanceOf(InvalidPhotoException.class);
        assertThatThrownBy(() -> service.search(null, null, null, 0, PhotoService.MAX_PAGE_SIZE + 1))
                .isInstanceOf(InvalidPhotoException.class);
        verifyNoInteractions(photoRepository);
    }

    @Test
    void emptyUploadIsRejectedBeforeAnything() {
        var empty = new MockMultipartFile("file", "a.jpg", "image/jpeg", new byte[0]);

        assertThatThrownBy(() -> service.upload(1L, empty, null)).isInstanceOf(InvalidPhotoException.class);
        verifyNoInteractions(storageService, livingRepository);
    }

    @Test
    void uploadForAnUnknownLivingIs404() {
        var file = new MockMultipartFile("file", "a.jpg", "image/jpeg", new byte[]{1, 2, 3});
        when(livingRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.upload(9L, file, null)).isInstanceOf(LivingNotFoundException.class);
        verifyNoInteractions(storageService);
    }
}
