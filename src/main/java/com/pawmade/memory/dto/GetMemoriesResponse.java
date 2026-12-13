package com.pawmade.memory.dto;

import com.pawmade.favorite.constant.FavoriteCategory;
import com.pawmade.favorite.constant.FavoriteSentiment;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Les souvenirs d'un jour : ce qui s'est passé à la même date les années
 * précédentes, la plus récente d'abord (il y a 1 an, puis 2 ans…).
 */
public record GetMemoriesResponse(
        LocalDate date,
        List<MemoryYear> years
) {

    /** Une année du passé, avec un bloc par living. */
    public record MemoryYear(
            int year,
            int yearsAgo,
            List<MemoryLiving> livings
    ) {
    }

    /**
     * Les souvenirs d'un living cette année-là.
     *
     * @param coverUrl photo à mettre en avant : la première photo du jour,
     *                 sinon une photo du journal, sinon l'avatar
     */
    public record MemoryLiving(
            Long livingId,
            String livingName,
            String coverUrl,
            List<MemoryPhoto> photos,
            List<MemoryEntry> entries
    ) {
    }

    public record MemoryPhoto(UUID id, String url, LocalDateTime takenAt) {
    }

    /** Une entrée du journal des préférences écrite ce jour-là. */
    public record MemoryEntry(
            Long id,
            FavoriteCategory category,
            FavoriteSentiment sentiment,
            String title,
            String note,
            LocalDate notedOn,
            List<String> photoUrls
    ) {
    }
}
