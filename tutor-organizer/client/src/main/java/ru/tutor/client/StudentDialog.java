package ru.tutor.client;

import ru.tutor.common.StudentDto;

import javax.swing.JTextField;
import java.awt.Component;

/** Окно добавления / изменения ученика. */
public class StudentDialog extends FormDialog {

    private final ApiClient api;
    private final StudentDto student; // null, если добавляем нового

    private final JTextField nameField = new JTextField(25);
    private final JTextField contactField = new JTextField();
    private final JTextField gradeField = new JTextField();
    private final JTextField goalField = new JTextField();

    public StudentDialog(Component parent, ApiClient api, StudentDto student) {
        super(parent, student == null ? "Новый ученик" : "Редактирование ученика");
        this.api = api;
        this.student = student;

        addField("ФИО *", nameField);
        addField("Контакт (телефон или Telegram) *", contactField);
        addField("Класс или уровень", gradeField);
        addField("Цель занятий", goalField);

        if (student != null) {
            nameField.setText(student.fullName());
            contactField.setText(student.contact());
            gradeField.setText(student.grade());
            goalField.setText(student.goal());
        }
    }

    @Override
    protected void save() {
        Long id = student == null ? null : student.id();
        StudentDto dto = new StudentDto(id, text(nameField), text(contactField), text(gradeField), text(goalField));
        if (id == null) {
            api.create("/api/students", dto);
        } else {
            api.update("/api/students", id, dto);
        }
    }
}
