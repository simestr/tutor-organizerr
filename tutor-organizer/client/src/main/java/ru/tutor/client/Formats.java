package ru.tutor.client;

import java.time.format.DateTimeFormatter;

/** Форматы дат, которые видит и вводит пользователь. */
public final class Formats {
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private Formats() {
    }
}
