package ru.tutor.common;

import java.time.LocalDate;

/** Данные домашнего задания. lessonInfo — готовое описание занятия для таблицы. */
public record HomeworkDto(Long id, Long lessonId, String lessonInfo, String description,
                          LocalDate deadline, HomeworkStatus status, String grade) {
}
