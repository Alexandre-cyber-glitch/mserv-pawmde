package com.pawmade.photo.service;

import com.pawmade.living.exception.LivingNotFoundException;
import com.pawmade.living.repository.LivingRepository;
import com.pawmade.favorite.repository.FavoriteEntryRepository;
import com.pawmade.photo.builder.PhotoUrlBuilder;
import com.pawmade.photo.dto.GalleryPhotoResponse;
import com.pawmade.photo.dto.GetGalleryResponse;
import com.pawmade.photo.dto.GetPhotoPageResponse;
import com.pawmade.photo.dto.GetPhotoYearsResponse;
import com.pawmade.photo.dto.PhotoResponse;
import com.pawmade.photo.entity.PhotoEntity;
import com.pawmade.photo.exception.InvalidPhotoException;
import com.pawmade.photo.exception.PhotoNotFoundException;
import com.pawmade.photo.exception.StorageException;
import com.pawmade.photo.model.PhotoContent;
import com.pawmade.photo.repository.PhotoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static com.pawmade.photo.repository.PhotoSpecifications.livingIs;
import static com.pawmade.photo.repository.PhotoSpecifications.takenBefore;
import static com.pawmade.photo.repository.PhotoSpecifications.takenFrom;
import static com.pawmade.photo.utils.utils.detectType;
import static com.pawmade.photo.utils.utils.readDimensions;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhotoService {

    /** Taille maximale d'une page de la recherche "All photos". */
    static final int MAX_PAGE_SIZE = 100;

    /** Ordre des galeries : la photo la plus récente d'abord. */
    private static final Sort NEWEST_FIRST = Sort.by(
            Sort.Order.desc("takenAt"), Sort.Order.desc("createdAt"));

    private final PhotoRepository photoRepository;
    private final StorageService storageService;
    private final LivingRepository livingRepository;
    private final PhotoUrlBuilder photoUrlBuilder;
    private final FavoriteEntryRepository favoriteEntryRepository;

    @Transactional(readOnly = true)
    public PhotoContent loadContent(UUID id) {
        var photo = photoRepository.findById(id).orElseThrow(() -> new PhotoNotFoundException(id));
        var resource = storageService.load(photo.getStorageKey());
        var contentType = photo.getContentType();
        return new PhotoContent(resource, contentType);
    }

    /**
     * @param takenAt date de prise de vue lue dans la photo par l'appli (EXIF) ;
     *                null ou dans le futur -> date d'ajout.
     */
    @Transactional
    public PhotoResponse upload(Long livingId, MultipartFile file, LocalDateTime takenAt) {

        if (file == null || file.isEmpty()) {
            throw new InvalidPhotoException("File is empty");
        }
        var living = livingRepository.findById(livingId).orElseThrow(() -> new LivingNotFoundException(livingId));

        var type = detectType(file);
        var key = "photo/" + UUID.randomUUID() + "/original." + type.extension();
        var dimension = readDimensions(file);

        try (var in = file.getInputStream()) {
            storageService.store(key, in);
        } catch (IOException e) {
            throw new StorageException("Cannot read uploaded file", e);
        }

        try {
            var photo = new PhotoEntity();
            photo.setLiving(living);
            photo.setStorageKey(key);
            photo.setContentType(type.contentType());
            photo.setSizeBytes(file.getSize());
            if (takenAt != null && !takenAt.isAfter(LocalDateTime.now())) {
                photo.setTakenAt(takenAt);
            }

            if (dimension != null) {
                photo.setWidth(dimension[0]);
                photo.setHeight(dimension[1]);
            }
            photo = photoRepository.saveAndFlush(photo);
            return toResponse(photo);
        } catch (RuntimeException e) {
            storageService.delete(key);
            throw (e);
        }
    }

    /** Galerie d'un animal (toutes ses photos). */
    @Transactional(readOnly = true)
    public GetGalleryResponse findByLiving(Long livingId) {
        var living = livingRepository.findById(livingId).orElseThrow(() -> new LivingNotFoundException(livingId));
        var photos = photoRepository.findByLivingIdOrderByTakenAtDescCreatedAtDesc(living.getId())
                .stream()
                .map(this::toGalleryResponse)
                .toList();
        return new GetGalleryResponse(photos);
    }

    /**
     * Recherche "All photos" : filtres facultatifs, résultat paginé.
     *
     * @param from inclus, @param to exclu (ex. une année : 01/01/2026 -> 01/01/2027)
     */
    @Transactional(readOnly = true)
    public GetPhotoPageResponse search(Long livingId, LocalDateTime from, LocalDateTime to, int page, int size) {
        if (page < 0) throw new InvalidPhotoException("page: must be >= 0");
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidPhotoException("size: must be between 1 and " + MAX_PAGE_SIZE);
        }
        Specification<PhotoEntity> filters = Specification.allOf(
                livingIs(livingId), takenFrom(from), takenBefore(to));
        var result = photoRepository.findAll(filters, PageRequest.of(page, size, NEWEST_FIRST));
        return new GetPhotoPageResponse(
                result.map(this::toGalleryResponse).getContent(),
                result.getNumber(),
                result.getTotalPages(),
                result.getTotalElements());
    }

    @Transactional(readOnly = true)
    public GetPhotoYearsResponse years() {
        return new GetPhotoYearsResponse(photoRepository.findYears());
    }

    /**
     * Supprime une photo de la galerie d'un animal.
     * Si c'était son avatar ou sa cover, elle est d'abord détachée.
     * Le fichier n'est effacé du disque qu'une fois la suppression en base
     * validée (si la transaction échoue, la photo reste entière).
     */
    @Transactional
    public void delete(Long livingId, UUID photoId) {
        var photo = photoRepository.findById(photoId)
                .filter(p -> p.getLiving() != null && p.getLiving().getId().equals(livingId))
                .orElseThrow(() -> new PhotoNotFoundException(photoId));

        var living = photo.getLiving();
        if (isSame(living.getAvatarPhoto(), photo)) living.setAvatarPhoto(null);
        if (isSame(living.getCoverPhoto(), photo)) living.setCoverPhoto(null);
        // Les entrées du journal qui la montraient la perdent (elles restent).
        favoriteEntryRepository.unlinkPhoto(photoId);

        photoRepository.delete(photo);
        photoRepository.flush();
        deleteFilesAfterCommit(List.of(photo.getStorageKey()));
    }

    /**
     * Supprime toutes les photos d'un animal (appelé quand l'animal est
     * supprimé). L'avatar et la cover doivent déjà être détachés.
     */
    @Transactional
    public void deleteAllFor(Long livingId) {
        var photos = photoRepository.findByLivingIdOrderByTakenAtDescCreatedAtDesc(livingId);
        if (photos.isEmpty()) return;
        photoRepository.deleteAll(photos);
        photoRepository.flush();
        deleteFilesAfterCommit(photos.stream().map(PhotoEntity::getStorageKey).toList());
    }

    /**
     * Efface les fichiers du disque seulement une fois la suppression validée
     * en base : si la transaction échoue, les photos restent entières.
     * Un fichier qui ne s'efface pas est juste signalé dans les logs.
     */
    private void deleteFilesAfterCommit(List<String> keys) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                for (var key : keys) {
                    try {
                        storageService.delete(key);
                    } catch (RuntimeException e) {
                        log.warn("Photo supprimée en base mais fichier {} non effacé", key, e);
                    }
                }
            }
        });
    }

    private static boolean isSame(PhotoEntity a, PhotoEntity b) {
        return a != null && Objects.equals(a.getId(), b.getId());
    }

    private PhotoResponse toResponse(PhotoEntity p) {
        return new PhotoResponse(p.getId(), photoUrlBuilder.url(p), p.getContentType(),
                p.getSizeBytes(), p.getWidth(), p.getHeight(), p.getTakenAt(), p.getCreatedAt());
    }

    private GalleryPhotoResponse toGalleryResponse(PhotoEntity p) {
        var living = p.getLiving();
        return new GalleryPhotoResponse(p.getId(), photoUrlBuilder.url(p), p.getTakenAt(),
                p.getWidth(), p.getHeight(),
                living == null ? null : living.getId(),
                living == null ? null : living.getName());
    }
}
