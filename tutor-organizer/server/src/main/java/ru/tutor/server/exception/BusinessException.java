package ru.tutor.server.exception;

import org.springframework.http.HttpStatus;

/** Нарушение бизнес-правила. Хранит текст для пользователя и HTTP-код (400, 404 или 409). */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
