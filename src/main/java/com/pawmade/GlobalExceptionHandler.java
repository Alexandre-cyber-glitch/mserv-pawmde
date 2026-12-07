package com.pawmade;

import com.pawmade.living.exception.LivingNotFoundException;
import com.pawmade.living.exception.LivingTypeMismatchException;
import com.pawmade.photo.exception.InvalidPhotoException;
import com.pawmade.photo.exception.PhotoNotFoundException;
import com.pawmade.photo.exception.StorageException;
import com.pawmade.expense.exception.ExpenseNotFoundException;
import com.pawmade.favorite.exception.FavoriteEntryNotFoundException;
import com.pawmade.favorite.exception.InvalidFavoriteException;
import com.pawmade.health.exception.HealthEventNotFoundException;
import com.pawmade.health.exception.InvalidHealthEventException;
import com.pawmade.living.exception.NotAPlantException;
import com.pawmade.living.exception.NotAnAnimalException;
import com.pawmade.watering.exception.WateringNotFoundException;
import com.pawmade.weight.exception.WeightEntryNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(LivingNotFoundException.class)
    public ProblemDetail handleNotFound(LivingNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(LivingTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(LivingTypeMismatchException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(PhotoNotFoundException.class)
    public ProblemDetail handlePhotoNotFound(PhotoNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(StorageException.class)
    public ProblemDetail handleStorage(StorageException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    @ExceptionHandler(InvalidPhotoException.class)
    public ProblemDetail handleInvalidPhoto(InvalidPhotoException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /**
     * JSON illisible : syntaxe cassée, "type" absent ou inconnu,
     * date au mauvais format, enum inconnu (ex. "breed": "CHAT")…
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadable(HttpMessageNotReadableException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Invalid request body: check the JSON format and the \"type\" field (DOG or PLANT)");
    }

    /**
     * @Valid en échec : on liste les champs fautifs, ex. "name: must not be blank".
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        var detail = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining(", "));
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
    }

    @ExceptionHandler(WeightEntryNotFoundException.class)
    public ProblemDetail handleWeightEntryNotFound(WeightEntryNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(NotAnAnimalException.class)
    public ProblemDetail handleNotAnAnimal(NotAnAnimalException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(HealthEventNotFoundException.class)
    public ProblemDetail handleHealthEventNotFound(HealthEventNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(InvalidHealthEventException.class)
    public ProblemDetail handleInvalidHealthEvent(InvalidHealthEventException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(NotAPlantException.class)
    public ProblemDetail handleNotAPlant(NotAPlantException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(WateringNotFoundException.class)
    public ProblemDetail handleWateringNotFound(WateringNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ExpenseNotFoundException.class)
    public ProblemDetail handleExpenseNotFound(ExpenseNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(FavoriteEntryNotFoundException.class)
    public ProblemDetail handleFavoriteNotFound(FavoriteEntryNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(InvalidFavoriteException.class)
    public ProblemDetail handleInvalidFavorite(InvalidFavoriteException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail handleTooLarge(MaxUploadSizeExceededException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONTENT_TOO_LARGE, "File too large (max 10 MB)");
    }
}
