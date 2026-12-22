package ru.tutor.client;

import ru.tutor.common.LessonDto;

import java.util.List;

/** Вкладка «Занятия»: таблица и кнопки. */
public class LessonPanel extends TablePanel<LessonDto> {

    public LessonPanel(ApiClient api) {
        super(api, new String[]{"Дата и время", "Ученик", "Тема", "Минут", "Статус", "Заметка"});
    }

    @Override
    protected List<LessonDto> loadItems() {
        return api.getList("/api/lessons", LessonDto.class);
    }

    @Override
    protected Object[] toRow(LessonDto item) {
        return new Object[]{item.dateTime().format(Formats.DATE_TIME), item.studentName(), item.topicTitle(), item.durationMinutes(), item.status(), item.note()};
    }

    @Override
    protected void onAdd() {
        new LessonDialog(this, api, null).open();
    }

    @Override
    protected void onEdit(LessonDto item) {
        new LessonDialog(this, api, item).open();
    }

    @Override
    protected void onDelete(LessonDto item) {
        api.delete("/api/lessons", item.id());
    }
}
