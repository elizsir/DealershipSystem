package ru.elizsir.dealershipSystem.domain.exceptions;

public class IncompatibleComponentException extends RuntimeException{
    public IncompatibleComponentException(String message) {
        super(message);
    }
}