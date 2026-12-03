package com.pawmade.living.exception;

import com.pawmade.living.constant.Type;

/** Fonction réservée aux animaux (poids, santé) demandée sur une plante. */
public class NotAnAnimalException extends RuntimeException {
    public NotAnAnimalException(Long livingId, Type type) {
        super("Living " + livingId + " is a " + type + ": this is only available for animals");
    }
}
