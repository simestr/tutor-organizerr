package ru.tutor.client;

import ru.tutor.common.HomeworkDto;
import ru.tutor.common.HomeworkStatus;
import ru.tutor.common.LessonDto;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Component;
import java.time.LocalDate;
import java.util.List;

/** Окно добавления / изменения домашнего задания. */
public class HomeworkDialog extends FormDialog {

    private final ApiClient api;
    private final HomeworkDto homework;

    private final JComboBox<LessonDto> lessonBox;
    private final JTextField descriptionField = new JTextField(30);
    private final JTextField deadlineField = new JTextField();
    private final JComboBox<HomeworkStatus> statusBox = new JComboBox<>(HomeworkStatus.values());
    private final JTextField gradeField = new JTextField();

    public HomeworkDialog(Component parent, ApiClient api, HomeworkDto homework) {
        super(parent, homework == null ? "Новое домашнее задание" : "Редактирование домашнего задания");
        this.api = api;
        this.homework = homework;

        List<LessonDto> lessons = api.getList("/api/lessons", LessonDto.class);
        lessonBox = new JComboBox<>(lessons.toArray(new LessonDto[0]));

        addField("Занятие *", lessonBox);
        addField("Задание *", descriptionField);
        addField("Срок сдачи * (дд.мм.гггг)", deadlineField);
        addField("Статус", statusBox);
        addField("Оценка или комментарий", gradeField);

        if (homework != null) {
            for (LessonDto l : lessons) {
                if (l.id().equals(homework.lessonId())) {
                    lessonBox.setSelectedItem(l);
                }
            }
            descriptionField.setText(homework.description());
            deadlineField.setText(homework.deadline().format(Formats.DATE));
            statusBox.setSelectedItem(homework.status());
            gradeField.setText(homework.grade());
        } else {
            deadlineField.setText(LocalDate.now().plusDays(7).format(Formats.DATE));
            statusBox.setSelectedItem(HomeworkStatus.ASSIGNED);
        }
    }

    @Override
    protected void save() {
        LessonDto lesson = (LessonDto) lessonBox.getSelectedItem();
        if (lesson == null) {
            throw new ApiException("Сначала добавьте занятие на вкладке «Занятия».");
        }
        LocalDate deadline = LocalDate.parse(text(deadlineField), Formats.DATE);

        Long id = homework == null ? null : homework.id();
        HomeworkDto dto = new HomeworkDto(id, lesson.id(), null, text(descriptionField), deadline,
                (HomeworkStatus) statusBox.getSelectedItem(), text(gradeField));
        if (id == null) {
            api.create("/api/homework", dto);
        } else {
            api.update("/api/homework", id, dto);
        }
    }
}
