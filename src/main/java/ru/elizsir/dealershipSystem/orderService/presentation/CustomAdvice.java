package ru.elizsir.dealershipSystem.orderService.presentation;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import ru.elizsir.dealershipSystem.orderService.domain.exceptions.*;

@ControllerAdvice
public class CustomAdvice {
    @ExceptionHandler(AddOrderException.class)
    public ResponseEntity<String> handleAddOrderException(AddOrderException e){
        return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
    }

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

    @ExceptionHandler(TestDriveBookingException.class)
    public ResponseEntity<String> handleTestDriveBookingException(TestDriveBookingException e){
        return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
    }
}