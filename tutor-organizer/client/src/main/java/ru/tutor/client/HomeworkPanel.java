package ru.tutor.client;

import ru.tutor.common.HomeworkDto;

import java.util.List;

/** Вкладка «Домашние задания»: таблица и кнопки. */
public class HomeworkPanel extends TablePanel<HomeworkDto> {

    public HomeworkPanel(ApiClient api) {
        super(api, new String[]{"Занятие", "Задание", "Срок сдачи", "Статус", "Оценка / комментарий"});
    }

    @Override
    protected List<HomeworkDto> loadItems() {
        return api.getList("/api/homework", HomeworkDto.class);
    }

    @Override
    protected Object[] toRow(HomeworkDto item) {
        return new Object[]{item.lessonInfo(), item.description(), item.deadline().format(Formats.DATE), item.status(), item.grade()};
    }

    @Override
    protected void onAdd() {
        new HomeworkDialog(this, api, null).open();
    }

    @Override
    protected void onEdit(HomeworkDto item) {
        new HomeworkDialog(this, api, item).open();
    }

    @Override
    protected void onDelete(HomeworkDto item) {
        api.delete("/api/homework", item.id());
    }
}
