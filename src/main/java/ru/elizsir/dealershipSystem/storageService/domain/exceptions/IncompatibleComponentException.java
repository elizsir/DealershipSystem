package ru.elizsir.dealershipSystem.storageService.domain.exceptions;

public class IncompatibleComponentException extends RuntimeException{
    public IncompatibleComponentException(String message) {
        super(message);
    }
}