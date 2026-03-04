package ru.elizsir.dealershipSystem.domain.exceptions;

public class DomainValidationException extends RuntimeException{
    public DomainValidationException(String message) {
        super(message);
    }
}