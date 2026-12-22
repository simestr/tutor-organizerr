package ru.tutor.common;

/** Данные темы (материала). */
public record TopicDto(Long id, String title, String description, String materialUrl, Difficulty difficulty) {

    @Override
    public String toString() {
        return title;
    }
}
