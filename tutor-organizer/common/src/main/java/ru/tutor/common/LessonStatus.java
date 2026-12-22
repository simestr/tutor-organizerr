package ru.tutor.common;

/** Перечисление с русским названием: toString() возвращает текст для интерфейса. */
public enum LessonStatus {
    PLANNED("Запланировано"), COMPLETED("Проведено"), CANCELLED("Отменено");

    private final String title;

    LessonStatus(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}
