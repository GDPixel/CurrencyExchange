package org.example.exception;

public class CurrencyAlreadyExistException extends RuntimeException {
    public CurrencyAlreadyExistException(String code) {
        super("Код валюты " + code + " уже существует");
    }
}
