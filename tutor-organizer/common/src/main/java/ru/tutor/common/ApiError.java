package ru.tutor.common;

/** Ошибка, которую сервер отправляет клиенту: { "error": "текст" }. */
public record ApiError(String error) {
}
