package com.pawmade.favorite.service;

import com.pawmade.favorite.dto.FavoriteEntryResponse;
import com.pawmade.favorite.dto.FavoriteEntryResponse.EntryPhoto;
import com.pawmade.favorite.dto.GetFavoritesResponse;
import com.pawmade.favorite.dto.SaveFavoriteRequest;
import com.pawmade.favorite.entity.FavoriteEntryEntity;
import com.pawmade.favorite.exception.FavoriteEntryNotFoundException;
import com.pawmade.favorite.exception.InvalidFavoriteException;
import com.pawmade.favorite.repository.FavoriteEntryRepository;
import com.pawmade.living.exception.LivingNotFoundException;
import com.pawmade.living.repository.LivingRepository;
import com.pawmade.photo.builder.PhotoUrlBuilder;
import com.pawmade.photo.entity.PhotoEntity;
import com.pawmade.photo.repository.PhotoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteEntryRepository entryRepository;
    private final LivingRepository livingRepository;
    private final PhotoRepository photoRepository;
    private final PhotoUrlBuilder photoUrlBuilder;

    @Transactional(readOnly = true)
    public GetFavoritesResponse findByLiving(Long livingId) {
        requireLiving(livingId);
        var entries = entryRepository.findByLivingIdOrderByNotedOnDescIdDesc(livingId)
                .stream().map(this::toResponse).toList();
        return FavoriteJournal.compute(entries, LocalDate.now());
    }

    @Transactional
    public FavoriteEntryResponse create(Long livingId, SaveFavoriteRequest request) {
        var entry = new FavoriteEntryEntity();
        entry.setLiving(livingRepository.findById(livingId)
                .orElseThrow(() -> new LivingNotFoundException(livingId)));
        apply(livingId, request, entry);
        return toResponse(entryRepository.save(entry));
    }

    @Transactional
    public FavoriteEntryResponse update(Long livingId, Long id, SaveFavoriteRequest request) {
        var entry = find(livingId, id);
        apply(livingId, request, entry);
        return toResponse(entry);
    }

    /** Supprime l'entrée ; ses photos restent dans la galerie. */
    @Transactional
    public void delete(Long livingId, Long id) {
        entryRepository.delete(find(livingId, id));
    }

    /** Tout le journal d'un living (appelé quand il est supprimé, avant ses photos). */
    @Transactional
    public void deleteAllFor(Long livingId) {
        entryRepository.deleteAll(entryRepository.findByLivingIdOrderByNotedOnDescIdDesc(livingId));
        entryRepository.flush();
    }

    private FavoriteEntryEntity find(Long livingId, Long id) {
        return entryRepository.findByIdAndLivingId(id, livingId)
                .orElseThrow(() -> new FavoriteEntryNotFoundException(id));
    }

    private void requireLiving(Long livingId) {
        if (!livingRepository.existsById(livingId)) throw new LivingNotFoundException(livingId);
    }

    private void apply(Long livingId, SaveFavoriteRequest request, FavoriteEntryEntity entry) {
        entry.setCategory(request.category());
        entry.setSentiment(request.sentiment());
        entry.setTitle(request.title().trim());
        entry.setNote(request.note() == null || request.note().isBlank() ? null : request.note().trim());
        entry.setNotedOn(request.notedOn());
        entry.getPhotos().clear();
        entry.getPhotos().addAll(photos(livingId, request.photoIds()));
    }

    /** Les photos demandées, dans l'ordre, sans doublon ; toutes doivent être dans la galerie du living. */
    private List<PhotoEntity> photos(Long livingId, List<UUID> photoIds) {
        if (photoIds == null || photoIds.isEmpty()) return List.of();
        var ids = List.copyOf(new LinkedHashSet<>(photoIds));
        Map<UUID, PhotoEntity> found = photoRepository.findAllById(ids).stream()
                .filter(p -> p.getLiving() != null && p.getLiving().getId().equals(livingId))
                .collect(Collectors.toMap(PhotoEntity::getId, Function.identity()));
        var missing = ids.stream().filter(id -> !found.containsKey(id)).toList();
        if (!missing.isEmpty()) {
            throw new InvalidFavoriteException("photoIds: not in this pet's gallery: " + missing);
        }
        return ids.stream().map(found::get).toList();
    }

    private FavoriteEntryResponse toResponse(FavoriteEntryEntity e) {
        return new FavoriteEntryResponse(e.getId(), e.getLiving().getId(), e.getCategory(), e.getSentiment(),
                e.getTitle(), e.getNote(), e.getNotedOn(),
                e.getPhotos().stream().map(p -> new EntryPhoto(p.getId(), photoUrlBuilder.url(p))).toList());
    }
}
