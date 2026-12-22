package ru.tutor.common;

/** Перечисление с русским названием: toString() возвращает текст для интерфейса. */
public enum HomeworkStatus {
    ASSIGNED("Задано"), DONE("Выполнено"), OVERDUE("Просрочено");

    private final String title;

    HomeworkStatus(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}
