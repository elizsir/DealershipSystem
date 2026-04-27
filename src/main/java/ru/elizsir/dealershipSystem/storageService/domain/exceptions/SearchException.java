package ru.elizsir.dealershipSystem.storageService.domain.exceptions;

public class SearchException extends RuntimeException{
    public SearchException(String message) {
        super(message);
    }
}