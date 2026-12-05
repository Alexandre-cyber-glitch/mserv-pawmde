package com.pawmade.alert.dto;

import java.util.List;

/**
 * Alertes triées (les plus urgentes d'abord) + compteurs pour la cloche :
 * rouge = overdue + today, caramel = soon.
 */
public record GetAlertsResponse(
        List<AlertResponse> alerts,
        int overdue,
        int today,
        int soon
) {
}
