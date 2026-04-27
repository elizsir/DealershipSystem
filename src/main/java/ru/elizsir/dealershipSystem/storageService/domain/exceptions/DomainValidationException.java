package ru.elizsir.dealershipSystem.storageService.domain.exceptions;

public class DomainValidationException extends RuntimeException{
    public DomainValidationException(String message) {
        super(message);
    }
}