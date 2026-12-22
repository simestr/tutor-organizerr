package ru.tutor.common;

/** Перечисление с русским названием: toString() возвращает текст для интерфейса. */
public enum Difficulty {
    EASY("Лёгкая"), MEDIUM("Средняя"), HARD("Сложная");

    private final String title;

    Difficulty(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}
