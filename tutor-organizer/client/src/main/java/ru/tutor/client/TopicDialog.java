package ru.tutor.client;

import ru.tutor.common.Difficulty;
import ru.tutor.common.TopicDto;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Component;

/** Окно добавления / изменения темы. */
public class TopicDialog extends FormDialog {

    private final ApiClient api;
    private final TopicDto topic;

    private final JTextField titleField = new JTextField(25);
    private final JTextField descriptionField = new JTextField();
    private final JTextField urlField = new JTextField();
    private final JComboBox<Difficulty> difficultyBox = new JComboBox<>(Difficulty.values());

    public TopicDialog(Component parent, ApiClient api, TopicDto topic) {
        super(parent, topic == null ? "Новая тема" : "Редактирование темы");
        this.api = api;
        this.topic = topic;

        addField("Название *", titleField);
        addField("Описание", descriptionField);
        addField("Ссылка на материалы", urlField);
        addField("Сложность", difficultyBox);

        if (topic != null) {
            titleField.setText(topic.title());
            descriptionField.setText(topic.description());
            urlField.setText(topic.materialUrl());
            difficultyBox.setSelectedItem(topic.difficulty());
        } else {
            difficultyBox.setSelectedItem(Difficulty.MEDIUM);
        }
    }

    @Override
    protected void save() {
        Long id = topic == null ? null : topic.id();
        TopicDto dto = new TopicDto(id, text(titleField), text(descriptionField), text(urlField),
                (Difficulty) difficultyBox.getSelectedItem());
        if (id == null) {
            api.create("/api/topics", dto);
        } else {
            api.update("/api/topics", id, dto);
        }
    }
}
