package ru.elizsir.dealershipSystem.orderService.domain.exceptions;

public class IncompatibleComponentException extends RuntimeException{
    public IncompatibleComponentException(String message) {
        super(message);
    }
}