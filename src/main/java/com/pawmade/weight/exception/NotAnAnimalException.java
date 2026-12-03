package com.pawmade.weight.exception;

import com.pawmade.living.constant.Type;

/** Suivi du poids demandé sur une plante. */
public class NotAnAnimalException extends RuntimeException {
    public NotAnAnimalException(Long livingId, Type type) {
        super("Living " + livingId + " is a " + type + ": weight tracking is only for animals");
    }
}
