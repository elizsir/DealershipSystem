package ru.elizsir.presentation;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import ru.elizsir.domain.exceptions.DomainValidationException;
import ru.elizsir.domain.exceptions.IncompatibleComponentException;
import ru.elizsir.domain.exceptions.SearchException;

@ControllerAdvice
public class CustomAdvice {

    @ExceptionHandler(DomainValidationException.class)
    public ResponseEntity<String> handleDomainValidationException(DomainValidationException e){
        return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IncompatibleComponentException.class)
    public ResponseEntity<String> handleIncompatibleComponentException(IncompatibleComponentException e){
        return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(SearchException.class)
    public ResponseEntity<String> handleSearchException(SearchException e){
        return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
    }
}