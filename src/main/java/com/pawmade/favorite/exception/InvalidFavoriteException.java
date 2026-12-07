package com.pawmade.favorite.exception;

/** Requête incohérente (ex. une photo qui n'est pas dans la galerie de ce living). 400. */
public class InvalidFavoriteException extends RuntimeException {
    public InvalidFavoriteException(String message) {
        super(message);
    }
}
