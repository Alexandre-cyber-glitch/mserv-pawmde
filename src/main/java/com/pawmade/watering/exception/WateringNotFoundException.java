package com.pawmade.watering.exception;

public class WateringNotFoundException extends RuntimeException {
    public WateringNotFoundException(Long livingId, Long wateringId) {
        super("Watering " + wateringId + " not found for living " + livingId);
    }
}
