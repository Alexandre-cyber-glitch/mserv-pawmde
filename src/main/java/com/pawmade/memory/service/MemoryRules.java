package com.pawmade.memory.service;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;

/**
 * "Il y a un an aujourd'hui" : quels jours du passé correspondent à
 * aujourd'hui. Fonctions pures, testées sans base de données.
 */
public final class MemoryRules {

    private MemoryRules() {
    }

    /**
     * Jours du mois à chercher. Normalement le jour même ; le 28 février
     * d'une année non bissextile, on reprend aussi les souvenirs du 29
     * (sinon ils ne reviendraient que tous les 4 ans).
     */
    public static List<Integer> daysOfMonth(LocalDate today) {
        if (today.getMonth() == Month.FEBRUARY && today.getDayOfMonth() == 28 && !today.isLeapYear()) {
            return List.of(28, 29);
        }
        return List.of(today.getDayOfMonth());
    }

    /** Ce jour du passé est-il un souvenir d'aujourd'hui ? (années précédentes seulement) */
    public static boolean matches(LocalDate day, LocalDate today) {
        return day != null
                && day.getYear() < today.getYear()
                && day.getMonth() == today.getMonth()
                && daysOfMonth(today).contains(day.getDayOfMonth());
    }

    /** "1 year ago today", "3 years ago today". */
    public static String title(int yearsAgo) {
        return yearsAgo == 1 ? "1 year ago today" : yearsAgo + " years ago today";
    }

    /** "3 photos · 1 journal entry". */
    public static String summary(int photos, int entries) {
        var parts = new java.util.ArrayList<String>();
        if (photos > 0) parts.add(photos + (photos == 1 ? " photo" : " photos"));
        if (entries > 0) parts.add(entries + (entries == 1 ? " journal entry" : " journal entries"));
        return String.join(" · ", parts);
    }
}
