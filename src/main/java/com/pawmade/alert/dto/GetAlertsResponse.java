package com.pawmade.alert.dto;

import java.util.List;

/**
 * Alertes triées (les plus urgentes d'abord) + compteurs pour la cloche :
 * rouge = overdue + today, caramel = soon.
 * Les souvenirs ne sont pas des rappels : ils ne comptent ni dans overdue ni
 * dans today, ils ont leur propre compteur [memories].
 */
public record GetAlertsResponse(
        List<AlertResponse> alerts,
        int overdue,
        int today,
        int soon,
        int memories
) {
}
