package com.pawmade.alert.service;

import com.pawmade.alert.constant.AlertStatus;

import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.ChronoUnit;

/** Règles de date des alertes : fonctions pures, testées sans base de données. */
public final class AlertRules {

    /** "Bientôt" = dans les 7 prochains jours. */
    public static final int SOON_DAYS = 7;

    private AlertRules() {
    }

    public static AlertStatus status(LocalDate dueOn, LocalDate today) {
        long days = ChronoUnit.DAYS.between(today, dueOn);
        if (days < 0) return AlertStatus.OVERDUE;
        if (days == 0) return AlertStatus.TODAY;
        if (days <= SOON_DAYS) return AlertStatus.SOON;
        return AlertStatus.LATER;
    }

    /**
     * Prochain anniversaire (aujourd'hui inclus). Né un 29 février : fêté le
     * 1er mars les années non bissextiles (comme l'appli). null si la
     * naissance est aujourd'hui ou dans le futur.
     */
    public static LocalDate nextBirthday(LocalDate birthDate, LocalDate today) {
        if (birthDate == null || !birthDate.isBefore(today)) return null;
        var next = birthdayIn(birthDate, today.getYear());
        return next.isBefore(today) ? birthdayIn(birthDate, today.getYear() + 1) : next;
    }

    /** Âge fêté à cet anniversaire. */
    public static int ageAt(LocalDate birthDate, LocalDate birthday) {
        return birthday.getYear() - birthDate.getYear();
    }

    private static LocalDate birthdayIn(LocalDate birthDate, int year) {
        if (birthDate.getMonth() == Month.FEBRUARY && birthDate.getDayOfMonth() == 29
                && !LocalDate.of(year, 1, 1).isLeapYear()) {
            return LocalDate.of(year, 3, 1);
        }
        return birthDate.withYear(year);
    }
}
