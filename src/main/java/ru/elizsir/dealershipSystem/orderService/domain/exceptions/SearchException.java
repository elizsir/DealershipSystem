package ru.elizsir.dealershipSystem.orderService.domain.exceptions;

public class SearchException extends RuntimeException{
    public SearchException(String message) {
        super(message);
    }
}