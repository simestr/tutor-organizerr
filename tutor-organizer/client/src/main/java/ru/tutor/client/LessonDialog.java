package ru.tutor.client;

import ru.tutor.common.LessonDto;
import ru.tutor.common.LessonStatus;
import ru.tutor.common.StudentDto;
import ru.tutor.common.TopicDto;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Component;
import java.time.LocalDateTime;
import java.util.List;

/** Окно добавления / изменения занятия. */
public class LessonDialog extends FormDialog {

    private final ApiClient api;
    private final LessonDto lesson;

    private final JComboBox<StudentDto> studentBox;
    private final JComboBox<TopicDto> topicBox;
    private final JTextField dateTimeField = new JTextField(20);
    private final JTextField durationField = new JTextField("60");
    private final JComboBox<LessonStatus> statusBox = new JComboBox<>(LessonStatus.values());
    private final JTextField noteField = new JTextField();

    public LessonDialog(Component parent, ApiClient api, LessonDto lesson) {
        super(parent, lesson == null ? "Новое занятие" : "Редактирование занятия");
        this.api = api;
        this.lesson = lesson;

        // Списки для выпадающих меню берём с сервера
        List<StudentDto> students = api.getList("/api/students", StudentDto.class);
        List<TopicDto> topics = api.getList("/api/topics", TopicDto.class);
        studentBox = new JComboBox<>(students.toArray(new StudentDto[0]));
        topicBox = new JComboBox<>(topics.toArray(new TopicDto[0]));

        addField("Ученик *", studentBox);
        addField("Тема *", topicBox);
        addField("Дата и время * (дд.мм.гггг чч:мм)", dateTimeField);
        addField("Длительность, минут *", durationField);
        addField("Статус", statusBox);
        addField("Заметка после урока", noteField);

        if (lesson != null) {
            for (StudentDto s : students) {
                if (s.id().equals(lesson.studentId())) {
                    studentBox.setSelectedItem(s);
                }
            }
            for (TopicDto t : topics) {
                if (t.id().equals(lesson.topicId())) {
                    topicBox.setSelectedItem(t);
                }
            }
            dateTimeField.setText(lesson.dateTime().format(Formats.DATE_TIME));
            durationField.setText(String.valueOf(lesson.durationMinutes()));
            statusBox.setSelectedItem(lesson.status());
            noteField.setText(lesson.note());
        } else {
            // по умолчанию — ближайший целый час
            LocalDateTime next = LocalDateTime.now().plusHours(1).withMinute(0).withSecond(0).withNano(0);
            dateTimeField.setText(next.format(Formats.DATE_TIME));
            statusBox.setSelectedItem(LessonStatus.PLANNED);
        }
    }

    @Override
    protected void save() {
        StudentDto student = (StudentDto) studentBox.getSelectedItem();
        TopicDto topic = (TopicDto) topicBox.getSelectedItem();
        if (student == null) {
            throw new ApiException("Сначала добавьте ученика на вкладке «Ученики».");
        }
        if (topic == null) {
            throw new ApiException("Сначала добавьте тему на вкладке «Темы».");
        }
        LocalDateTime dateTime = LocalDateTime.parse(text(dateTimeField), Formats.DATE_TIME);
        int duration = Integer.parseInt(text(durationField));

        Long id = lesson == null ? null : lesson.id();
        LessonDto dto = new LessonDto(id, student.id(), student.fullName(), topic.id(), topic.title(),
                dateTime, duration, (LessonStatus) statusBox.getSelectedItem(), text(noteField));
        if (id == null) {
            api.create("/api/lessons", dto);
        } else {
            api.update("/api/lessons", id, dto);
        }
    }
}
