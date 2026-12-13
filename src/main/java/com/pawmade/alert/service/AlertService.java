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
import com.pawmade.memory.dto.GetMemoriesResponse.MemoryYear;
import com.pawmade.memory.service.MemoryRules;
import com.pawmade.memory.service.MemoryService;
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
 * Les données (rappels de santé, arrosages, naissances, souvenirs) sont la seule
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
    private final MemoryService memoryService;

    /** @param days horizon : alertes en retard + celles des [days] prochains jours. */
    @Transactional(readOnly = true)
    public GetAlertsResponse findAll(int days) {
        var today = LocalDate.now();
        return build(
                livingRepository.findAll(),
                animal -> healthEventRepository.findByAnimalIdOrderByDoneOnDescIdDesc(animal.getId()),
                plant -> wateringService.lastWateredOn(plant).orElse(null),
                memoryService.find(today).years(),
                today,
                days);
    }

    /**
     * Le calcul lui-même, sans accès direct à la base (les données arrivent par
     * les fonctions) : c'est ce qui le rend testable unitairement.
     */
    GetAlertsResponse build(List<? extends LivingEntity> livings,
                            Function<AnimalEntity, List<HealthEventEntity>> healthHistory,
                            Function<PlantEntity, LocalDate> lastWatering,
                            List<MemoryYear> memories,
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

        // Souvenirs : une alerte par living et par année passée, aujourd'hui seulement.
        for (var year : memories) {
            for (var m : year.livings()) {
                alerts.add(new AlertResponse(
                        "MEMORY:" + m.livingId() + ":" + year.year(), AlertType.MEMORY,
                        AlertStatus.TODAY, today,
                        m.livingId(), m.livingName(), m.coverUrl(),
                        MemoryRules.title(year.yearsAgo()), MemoryRules.summary(m.photos().size(), m.entries().size()),
                        AlertAction.OPEN_MEMORIES, null, null, null));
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
                count(visible, AlertStatus.SOON),
                (int) visible.stream().filter(a -> a.type() == AlertType.MEMORY).count());
    }

    private static int count(List<AlertResponse> alerts, AlertStatus status) {
        return (int) alerts.stream().filter(a -> a.type() != AlertType.MEMORY && a.status() == status).count();
    }
}
