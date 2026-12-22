package ru.tutor.client;

import ru.tutor.common.TopicDto;

import java.util.List;

/** Вкладка «Темы»: таблица и кнопки. */
public class TopicPanel extends TablePanel<TopicDto> {

    public TopicPanel(ApiClient api) {
        super(api, new String[]{"Название", "Описание", "Ссылка на материалы", "Сложность"});
    }

    @Override
    protected List<TopicDto> loadItems() {
        return api.getList("/api/topics", TopicDto.class);
    }

    @Override
    protected Object[] toRow(TopicDto item) {
        return new Object[]{item.title(), item.description(), item.materialUrl(), item.difficulty()};
    }

    @Override
    protected void onAdd() {
        new TopicDialog(this, api, null).open();
    }

    @Override
    protected void onEdit(TopicDto item) {
        new TopicDialog(this, api, item).open();
    }

    @Override
    protected void onDelete(TopicDto item) {
        api.delete("/api/topics", item.id());
    }
}
