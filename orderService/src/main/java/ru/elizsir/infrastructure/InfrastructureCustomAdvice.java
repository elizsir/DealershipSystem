package ru.elizsir.infrastructure;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import ru.elizsir.application.exceptions.ConversionException;
import ru.elizsir.domain.exceptions.*;
import ru.elizsir.infrastructure.grpc.exceptions.UnavailableException;
import ru.elizsir.infrastructure.kafka.exceptions.UnknownEventException;
import ru.elizsir.infrastructure.kafka.exceptions.UnknownOrderTypeException;

@ControllerAdvice
public class InfrastructureCustomAdvice {
    @ExceptionHandler(UnavailableException.class)
    public ResponseEntity<String> unavailableException(UnavailableException e){
        return new ResponseEntity<>(e.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(ConversionException.class)
    public ResponseEntity<String> conversionException(ConversionException e){
        return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UnknownEventException.class)
    public ResponseEntity<String> unknownEventException(UnknownEventException e){
        return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(UnknownOrderTypeException.class)
    public ResponseEntity<String> unknownOrderTypeExceptionException(UnknownOrderTypeException e){
        return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}