package ru.elizsir.infrastructure.kafka.exceptions;

public class UnknownOrderTypeException extends RuntimeException {
    public UnknownOrderTypeException(String message) {
        super(message);
    }
}
