package com.pawmade.health.exception;

public class HealthEventNotFoundException extends RuntimeException {
    public HealthEventNotFoundException(Long livingId, Long eventId) {
        super("Health event " + eventId + " not found for living " + livingId);
    }
}
