package com.pawmade.alert.service;

import com.pawmade.alert.constant.AlertAction;
import com.pawmade.alert.constant.AlertStatus;
import com.pawmade.alert.constant.AlertType;
import com.pawmade.alert.dto.AlertResponse;
import com.pawmade.alert.dto.GetAlertsResponse;
import com.pawmade.health.entity.HealthEventEntity;
import com.pawmade.health.repository.HealthEventRepository;
import com.pawmade.health.service.HealthService;
import com.pawmade.living.entity.AnimalEntity;
import com.pawmade.living.entity.LivingEntity;
import com.pawmade.living.entity.PlantEntity;
import com.pawmade.living.repository.LivingRepository;
import com.pawmade.photo.builder.PhotoUrlBuilder;
import com.pawmade.watering.service.WateringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * Calcule les alertes de tous les livings, à la volée : rien n'est stocké.
 * Les données (rappels de santé, arrosages, naissances) sont la seule
 * source de vérité : refaire un soin ou arroser fait disparaître l'alerte.
 */
@Service
@RequiredArgsConstructor
public class AlertService {

    /** Horizon maximal accepté (jours). */
    static final int MAX_DAYS = 365;

    private final LivingRepository livingRepository;
    private final HealthEventRepository healthEventRepository;
    private final WateringService wateringService;
    private final PhotoUrlBuilder photoUrlBuilder;

    /** @param days horizon : alertes en retard + celles des [days] prochains jours. */
    @Transactional(readOnly = true)
    public GetAlertsResponse findAll(int days) {
        return build(
                livingRepository.findAll(),
                animal -> healthEventRepository.findByAnimalIdOrderByDoneOnDescIdDesc(animal.getId()),
                plant -> wateringService.lastWateredOn(plant).orElse(null),
                LocalDate.now(),
                days);
    }

    /**
     * Le calcul lui-même, sans accès direct à la base (les données arrivent par
     * les fonctions) : c'est ce qui le rend testable unitairement.
     */
    GetAlertsResponse build(List<? extends LivingEntity> livings,
                            Function<AnimalEntity, List<HealthEventEntity>> healthHistory,
                            Function<PlantEntity, LocalDate> lastWatering,
                            LocalDate today,
                            int days) {
        var limit = today.plusDays(Math.max(1, Math.min(days, MAX_DAYS)));
        var alerts = new ArrayList<AlertResponse>();

        for (var living : livings) {
            var avatar = photoUrlBuilder.url(living.getAvatarPhoto());

            if (living instanceof AnimalEntity animal) {
                // Santé : les rappels actifs (même règle que le carnet).
                for (var care : HealthService.upcoming(healthHistory.apply(animal))) {
                    alerts.add(new AlertResponse(
                            "HEALTH:" + care.eventId(), AlertType.HEALTH,
                            AlertRules.status(care.dueOn(), today), care.dueOn(),
                            living.getId(), living.getName(), avatar,
                            care.label() == null ? care.type().label() : care.type().label() + " · " + care.label(),
                            null, AlertAction.RENEW_CARE,
                            care.eventId(), care.type(), care.label()));
                }
                // Anniversaire : simple information.
                var birthday = AlertRules.nextBirthday(animal.getBirthDate(), today);
                if (birthday != null) {
                    alerts.add(new AlertResponse(
                            "BIRTHDAY:" + living.getId() + ":" + birthday.getYear(), AlertType.BIRTHDAY,
                            AlertRules.status(birthday, today), birthday,
                            living.getId(), living.getName(), avatar,
                            "Birthday", "Turns " + AlertRules.ageAt(animal.getBirthDate(), birthday),
                            AlertAction.NONE, null, null, null));
                }
            }

            if (living instanceof PlantEntity plant) {
                var last = lastWatering.apply(plant);
                var due = WateringService.nextDueOn(last, plant.getWateringFrequencyDays(), today);
                if (due != null) {
                    alerts.add(new AlertResponse(
                            "WATERING:" + living.getId(), AlertType.WATERING,
                            AlertRules.status(due, today), due,
                            living.getId(), living.getName(), avatar,
                            "Water", last == null ? "Not tracked yet" : "Every " + plant.getWateringFrequencyDays() + " days",
                            AlertAction.WATER, null, null, null));
                }
            }
        }

        var visible = alerts.stream()
                .filter(a -> !a.dueOn().isAfter(limit))
                .sorted(Comparator.comparing(AlertResponse::dueOn)
                        .thenComparing(AlertResponse::type)
                        .thenComparing(AlertResponse::livingName, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        return new GetAlertsResponse(
                visible,
                count(visible, AlertStatus.OVERDUE),
                count(visible, AlertStatus.TODAY),
                count(visible, AlertStatus.SOON));
    }

    private static int count(List<AlertResponse> alerts, AlertStatus status) {
        return (int) alerts.stream().filter(a -> a.status() == status).count();
    }
}
