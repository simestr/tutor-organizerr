package ru.tutor.server.service;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import ru.tutor.common.LessonDto;
import ru.tutor.common.LessonStatus;
import ru.tutor.server.entity.Lesson;
import ru.tutor.server.entity.Student;
import ru.tutor.server.entity.Topic;
import ru.tutor.server.exception.BusinessException;
import ru.tutor.server.repository.HomeworkRepository;
import ru.tutor.server.repository.LessonRepository;
import ru.tutor.server.repository.PaymentRepository;
import ru.tutor.server.repository.StudentRepository;
import ru.tutor.server.repository.TopicRepository;

import java.time.LocalDateTime;
import java.util.List;

/** Логика работы с занятиями: самые важные правила находятся здесь. */
@Service
public class LessonService {

    private final LessonRepository lessons;
    private final StudentRepository students;
    private final TopicRepository topics;
    private final HomeworkRepository homeworks;
    private final PaymentRepository payments;

    public LessonService(LessonRepository lessons, StudentRepository students, TopicRepository topics,
                         HomeworkRepository homeworks, PaymentRepository payments) {
        this.lessons = lessons;
        this.students = students;
        this.topics = topics;
        this.homeworks = homeworks;
        this.payments = payments;
    }

    public List<LessonDto> findAll() {
        return lessons.findAll(Sort.by("dateTime")).stream().map(this::toDto).toList();
    }

    public LessonDto create(LessonDto dto) {
        return save(new Lesson(), dto);
    }

    public LessonDto update(Long id, LessonDto dto) {
        Lesson lesson = find(id);
        // Правило: отменённое занятие редактировать нельзя
        if (lesson.getStatus() == LessonStatus.CANCELLED) {
            throw new BusinessException(HttpStatus.CONFLICT, "Нельзя редактировать отменённое занятие.");
        }
        return save(lesson, dto);
    }

    /** Правило: занятие нельзя удалить, если у него есть домашка или оплата. */
    public void delete(Long id) {
        Lesson lesson = find(id);
        if (homeworks.existsByLessonId(id)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Нельзя удалить занятие: к нему привязано домашнее задание.");
        }
        if (payments.existsByLessonId(id)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Нельзя удалить занятие: к нему привязана оплата.");
        }
        lessons.delete(lesson);
    }

    private Lesson find(Long id) {
        return lessons.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Занятие не найдено."));
    }

    /** Проверяет данные и сохраняет занятие (и для создания, и для изменения). */
    private LessonDto save(Lesson lesson, LessonDto dto) {
        if (dto.studentId() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Выберите ученика.");
        }
        if (dto.topicId() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Выберите тему.");
        }
        if (dto.dateTime() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Укажите дату и время занятия.");
        }
        if (dto.durationMinutes() == null || dto.durationMinutes() <= 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Длительность занятия должна быть больше нуля.");
        }

        Student student = students.findById(dto.studentId())
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "Ученик не найден."));
        Topic topic = topics.findById(dto.topicId())
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "Тема не найдена."));

        LessonStatus status = dto.status() == null ? LessonStatus.PLANNED : dto.status();

        // Правило: неотменённые занятия не должны пересекаться по времени
        if (status != LessonStatus.CANCELLED) {
            checkOverlap(lesson.getId(), dto.dateTime(), dto.durationMinutes());
        }

        lesson.setStudent(student);
        lesson.setTopic(topic);
        lesson.setDateTime(dto.dateTime());
        lesson.setDurationMinutes(dto.durationMinutes());
        lesson.setStatus(status);
        lesson.setNote(dto.note());
        return toDto(lessons.save(lesson));
    }

    /** Два занятия пересекаются, если каждое начинается раньше, чем заканчивается другое. */
    private void checkOverlap(Long selfId, LocalDateTime start, int minutes) {
        LocalDateTime end = start.plusMinutes(minutes);
        for (Lesson other : lessons.findByStatusNot(LessonStatus.CANCELLED)) {
            if (other.getId().equals(selfId)) {
                continue; // само занятие с собой не сравниваем
            }
            LocalDateTime otherStart = other.getDateTime();
            LocalDateTime otherEnd = otherStart.plusMinutes(other.getDurationMinutes());
            if (start.isBefore(otherEnd) && otherStart.isBefore(end)) {
                throw new BusinessException(HttpStatus.CONFLICT, "Это время занято другим занятием: "
                        + LessonDto.describe(otherStart, other.getStudent().getFullName(), other.getTopic().getTitle()));
            }
        }
    }

    private LessonDto toDto(Lesson l) {
        return new LessonDto(l.getId(), l.getStudent().getId(), l.getStudent().getFullName(),
                l.getTopic().getId(), l.getTopic().getTitle(), l.getDateTime(),
                l.getDurationMinutes(), l.getStatus(), l.getNote());
    }
}
