package com.pawmade.alert.dto;

import com.pawmade.alert.constant.AlertAction;
import com.pawmade.alert.constant.AlertStatus;
import com.pawmade.alert.constant.AlertType;
import com.pawmade.health.constant.HealthCareType;

import java.time.LocalDate;

/**
 * Une alerte calculée (rien n'est stocké).
 *
 * @param key           identifiant stable : "HEALTH:42", "WATERING:7", "BIRTHDAY:1:2027"
 * @param title         ex. "Deworming", "Vaccine · Rabies", "Water", "Birthday"
 * @param detail        précision facultative : "Not tracked yet", "Turns 3"…
 * @param healthEventId careType, careLabel : pour RENEW_CARE (préremplir le soin)
 */
public record AlertResponse(
        String key,
        AlertType type,
        AlertStatus status,
        LocalDate dueOn,
        Long livingId,
        String livingName,
        String avatarUrl,
        String title,
        String detail,
        AlertAction action,
        Long healthEventId,
        HealthCareType careType,
        String careLabel
) {
}
