package ru.tutor.client;

import ru.tutor.common.StudentDto;

import java.util.List;

/** Вкладка «Ученики»: таблица и кнопки. */
public class StudentPanel extends TablePanel<StudentDto> {

    public StudentPanel(ApiClient api) {
        super(api, new String[]{"ФИО", "Контакт", "Класс / уровень", "Цель занятий"});
    }

    @Override
    protected List<StudentDto> loadItems() {
        return api.getList("/api/students", StudentDto.class);
    }

    @Override
    protected Object[] toRow(StudentDto item) {
        return new Object[]{item.fullName(), item.contact(), item.grade(), item.goal()};
    }

    @Override
    protected void onAdd() {
        new StudentDialog(this, api, null).open();
    }

    @Override
    protected void onEdit(StudentDto item) {
        new StudentDialog(this, api, item).open();
    }

    @Override
    protected void onDelete(StudentDto item) {
        api.delete("/api/students", item.id());
    }
}
