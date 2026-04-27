package ru.elizsir.dealershipSystem.orderService.domain.exceptions;

public class AddOrderException extends RuntimeException{
    public AddOrderException(String message) {
        super(message);
    }
}