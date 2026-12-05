package com.pawmade.health.service;

import com.pawmade.health.dto.GetHealthResponse;
import com.pawmade.health.dto.HealthEventResponse;
import com.pawmade.health.dto.SaveHealthEventRequest;
import com.pawmade.health.dto.UpcomingCareResponse;
import com.pawmade.health.entity.HealthEventEntity;
import com.pawmade.health.exception.HealthEventNotFoundException;
import com.pawmade.health.exception.InvalidHealthEventException;
import com.pawmade.health.repository.HealthEventRepository;
import com.pawmade.living.entity.AnimalEntity;
import com.pawmade.living.service.AnimalFinder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class HealthService {

    private final AnimalFinder animalFinder;
    private final HealthEventRepository healthEventRepository;

    @Transactional(readOnly = true)
    public GetHealthResponse findAll(Long livingId) {
        var animal = animalFinder.findAnimal(livingId);
        var history = healthEventRepository.findByAnimalIdOrderByDoneOnDescIdDesc(animal.getId());
        return new GetHealthResponse(
                upcoming(history),
                history.stream().map(HealthEventResponse::from).toList());
    }

    @Transactional
    public HealthEventResponse add(Long livingId, SaveHealthEventRequest request) {
        var animal = animalFinder.findAnimal(livingId);
        var event = new HealthEventEntity(animal);
        apply(request, event);
        return HealthEventResponse.from(healthEventRepository.save(event));
    }

    @Transactional
    public HealthEventResponse update(Long livingId, Long eventId, SaveHealthEventRequest request) {
        var event = findOwnedEvent(livingId, eventId);
        apply(request, event);
        return HealthEventResponse.from(event);
    }

    @Transactional
    public void delete(Long livingId, Long eventId) {
        healthEventRepository.delete(findOwnedEvent(livingId, eventId));
    }

    /**
     * Rappels actifs : pour chaque soin (type + libellé, ex. VACCINE "Rage"),
     * seul le plus récent compte. Refaire un vermifuge "remplace" donc le
     * rappel du précédent, sans rien avoir à cocher.
     *
     * @param history soins du plus récent au plus ancien
     */
    public static List<UpcomingCareResponse> upcoming(List<HealthEventEntity> history) {
        var seen = new HashSet<String>();
        var result = new ArrayList<UpcomingCareResponse>();
        for (var event : history) {
            if (!seen.add(careKey(event))) continue; // un soin plus récent existe
            if (event.getNextDueOn() == null) continue;
            result.add(new UpcomingCareResponse(
                    event.getId(), event.getType(), event.getLabel(), event.getNextDueOn()));
        }
        result.sort(Comparator.comparing(UpcomingCareResponse::dueOn));
        return result;
    }

    /** "VACCINE|rage" : même type et même libellé (sans casse ni espaces) = même soin. */
    private static String careKey(HealthEventEntity event) {
        var label = event.getLabel() == null ? "" : event.getLabel().trim().toLowerCase(Locale.ROOT);
        return event.getType() + "|" + label;
    }

    private void apply(SaveHealthEventRequest request, HealthEventEntity event) {
        if (request.nextDueOn() != null && !request.nextDueOn().isAfter(request.doneOn())) {
            throw new InvalidHealthEventException("nextDueOn: must be after doneOn");
        }
        event.setType(request.type());
        event.setLabel(blankToNull(request.label()));
        event.setDoneOn(request.doneOn());
        event.setNextDueOn(request.nextDueOn());
        event.setNote(blankToNull(request.note()));
    }

    /** Le soin doit appartenir à CET animal (sinon 404, comme s'il n'existait pas). */
    private HealthEventEntity findOwnedEvent(Long livingId, Long eventId) {
        AnimalEntity animal = animalFinder.findAnimal(livingId);
        return healthEventRepository.findById(eventId)
                .filter(e -> e.getAnimal().getId().equals(animal.getId()))
                .orElseThrow(() -> new HealthEventNotFoundException(livingId, eventId));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    /** Supprime tous les soins d'un animal (appelé quand l'animal est supprimé). */
    @Transactional
    public void deleteAllFor(Long animalId) {
        healthEventRepository.deleteAllByAnimalId(animalId);
    }
}
