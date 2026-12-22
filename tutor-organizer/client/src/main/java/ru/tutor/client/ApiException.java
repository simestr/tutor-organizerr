package ru.tutor.client;

/** Ошибка, которую нужно показать пользователю (от сервера или из-за неверного ввода). */
public class ApiException extends RuntimeException {
    public ApiException(String message) {
        super(message);
    }
}
