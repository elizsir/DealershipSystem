package ru.elizsir.dealershipSystem.domain.exceptions;

public class AddOrderException extends RuntimeException{
    public AddOrderException(String message) {
        super(message);
    }
}