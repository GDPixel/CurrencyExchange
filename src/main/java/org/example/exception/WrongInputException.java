package org.example.exception;

public class WrongInputException extends RuntimeException{
    public WrongInputException(String message) {
        super("Ошибка ввода: " + message);
    }
}
