package ru.tutor.common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Данные занятия. Имя ученика и название темы сервер добавляет сам, чтобы клиенту было удобно показывать таблицу. */
public record LessonDto(Long id, Long studentId, String studentName, Long topicId, String topicTitle,
                        LocalDateTime dateTime, Integer durationMinutes, LessonStatus status, String note) {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    /** Короткое описание занятия: "22.12.2026 16:00 — Иван Петров (Массивы)". */
    public static String describe(LocalDateTime dateTime, String studentName, String topicTitle) {
        String time = dateTime == null ? "" : dateTime.format(FORMAT);
        return time + " — " + studentName + " (" + topicTitle + ")";
    }

    @Override
    public String toString() {
        return describe(dateTime, studentName, topicTitle);
    }
}
