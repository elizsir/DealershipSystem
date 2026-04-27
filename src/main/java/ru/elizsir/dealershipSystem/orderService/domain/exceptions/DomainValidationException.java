package ru.elizsir.dealershipSystem.orderService.domain.exceptions;

public class DomainValidationException extends RuntimeException{
    public DomainValidationException(String message) {
        super(message);
    }
}