package ru.tutor.common;

/** Перечисление с русским названием: toString() возвращает текст для интерфейса. */
public enum PaymentMethod {
    CASH("Наличные"), TRANSFER("Перевод");

    private final String title;

    PaymentMethod(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}
