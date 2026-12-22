package ru.tutor.common;

/** Данные ученика, которые передаются между клиентом и сервером. */
public record StudentDto(Long id, String fullName, String contact, String grade, String goal) {

    /** Так ученик выглядит в выпадающих списках. */
    @Override
    public String toString() {
        return fullName;
    }
}
