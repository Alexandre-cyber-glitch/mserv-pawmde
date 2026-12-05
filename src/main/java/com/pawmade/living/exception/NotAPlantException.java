package com.pawmade.living.exception;

import com.pawmade.living.constant.Type;

/** Fonction réservée aux plantes (arrosage) demandée sur un animal. */
public class NotAPlantException extends RuntimeException {
    public NotAPlantException(Long livingId, Type type) {
        super("Living " + livingId + " is a " + type + ": this is only available for plants");
    }
}
