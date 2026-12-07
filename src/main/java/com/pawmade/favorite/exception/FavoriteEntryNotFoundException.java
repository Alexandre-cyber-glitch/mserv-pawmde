package com.pawmade.favorite.exception;

public class FavoriteEntryNotFoundException extends RuntimeException {
    public FavoriteEntryNotFoundException(Long id) {
        super("Favorite entry " + id + " not found");
    }
}
