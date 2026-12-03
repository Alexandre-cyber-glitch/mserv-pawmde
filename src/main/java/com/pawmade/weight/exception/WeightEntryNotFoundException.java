package com.pawmade.weight.exception;

public class WeightEntryNotFoundException extends RuntimeException {
    public WeightEntryNotFoundException(Long livingId, Long entryId) {
        super("Weight entry " + entryId + " not found for living " + livingId);
    }
}
