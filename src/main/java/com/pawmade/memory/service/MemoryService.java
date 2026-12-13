package com.pawmade.memory.service;

import com.pawmade.favorite.entity.FavoriteEntryEntity;
import com.pawmade.favorite.repository.FavoriteEntryRepository;
import com.pawmade.living.entity.LivingEntity;
import com.pawmade.memory.dto.GetMemoriesResponse;
import com.pawmade.memory.dto.GetMemoriesResponse.MemoryEntry;
import com.pawmade.memory.dto.GetMemoriesResponse.MemoryLiving;
import com.pawmade.memory.dto.GetMemoriesResponse.MemoryPhoto;
import com.pawmade.memory.dto.GetMemoriesResponse.MemoryYear;
import com.pawmade.photo.builder.PhotoUrlBuilder;
import com.pawmade.photo.entity.PhotoEntity;
import com.pawmade.photo.repository.PhotoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * "Il y a un an aujourd'hui" : photos de la galerie (date de prise de vue)
 * et entrées du journal des préférences tombant le même jour, les années
 * précédentes. Rien n'est stocké : tout est recalculé à la demande.
 */
@Service
@RequiredArgsConstructor
public class MemoryService {

    private final PhotoRepository photoRepository;
    private final FavoriteEntryRepository favoriteEntryRepository;
    private final PhotoUrlBuilder photoUrlBuilder;

    @Transactional(readOnly = true)
    public GetMemoriesResponse find(LocalDate date) {
        var days = MemoryRules.daysOfMonth(date);
        var month = date.getMonthValue();
        return group(date,
                photoRepository.findOnDay(month, days, date.getYear()),
                favoriteEntryRepository.findOnDay(month, days, date.getYear()));
    }

    /** Regroupe par année (récente d'abord) puis par living (ordre alphabétique). */
    GetMemoriesResponse group(LocalDate date, List<PhotoEntity> photos, List<FavoriteEntryEntity> entries) {
        // année -> living -> ce qui s'est passé ; TreeMap inversé = année la plus récente d'abord.
        Map<Integer, Map<Long, Bucket>> byYear = new TreeMap<>(Comparator.reverseOrder());

        photos.stream()
                .filter(p -> p.getTakenAt() != null && MemoryRules.matches(p.getTakenAt().toLocalDate(), date))
                .sorted(Comparator.comparing(PhotoEntity::getTakenAt))
                .forEach(p -> bucket(byYear, p.getTakenAt().getYear(), p.getLiving()).photos.add(p));
        entries.stream()
                .filter(e -> MemoryRules.matches(e.getNotedOn(), date))
                .sorted(Comparator.comparing(FavoriteEntryEntity::getId))
                .forEach(e -> bucket(byYear, e.getNotedOn().getYear(), e.getLiving()).entries.add(e));

        var years = new ArrayList<MemoryYear>();
        byYear.forEach((year, livings) -> years.add(new MemoryYear(
                year,
                date.getYear() - year,
                livings.values().stream()
                        .sorted(Comparator.comparing(b -> b.living.getName(), Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                        .map(this::toResponse)
                        .toList())));
        return new GetMemoriesResponse(date, years);
    }

    private MemoryLiving toResponse(Bucket b) {
        var photos = b.photos.stream()
                .map(p -> new MemoryPhoto(p.getId(), photoUrlBuilder.url(p), p.getTakenAt()))
                .toList();
        var entries = b.entries.stream()
                .map(e -> new MemoryEntry(e.getId(), e.getCategory(), e.getSentiment(), e.getTitle(), e.getNote(),
                        e.getNotedOn(), e.getPhotos().stream().map(photoUrlBuilder::url).toList()))
                .toList();
        String cover = photos.isEmpty() ? null : photos.get(0).url();
        if (cover == null) {
            cover = entries.stream().flatMap(e -> e.photoUrls().stream()).findFirst()
                    .orElse(photoUrlBuilder.url(b.living.getAvatarPhoto()));
        }
        return new MemoryLiving(b.living.getId(), b.living.getName(), cover, photos, entries);
    }

    private static Bucket bucket(Map<Integer, Map<Long, Bucket>> byYear, int year, LivingEntity living) {
        return byYear.computeIfAbsent(year, y -> new LinkedHashMap<>())
                .computeIfAbsent(living.getId(), id -> new Bucket(living));
    }

    private static final class Bucket {
        final LivingEntity living;
        final List<PhotoEntity> photos = new ArrayList<>();
        final List<FavoriteEntryEntity> entries = new ArrayList<>();

        Bucket(LivingEntity living) {
            this.living = living;
        }
    }
}
