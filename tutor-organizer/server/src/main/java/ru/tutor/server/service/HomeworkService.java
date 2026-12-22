package ru.tutor.server.service;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.tutor.common.HomeworkDto;
import ru.tutor.common.HomeworkStatus;
import ru.tutor.common.LessonDto;
import ru.tutor.server.entity.Homework;
import ru.tutor.server.entity.Lesson;
import ru.tutor.server.exception.BusinessException;
import ru.tutor.server.repository.HomeworkRepository;
import ru.tutor.server.repository.LessonRepository;

import java.time.LocalDate;
import java.util.List;

/** Логика работы с домашними заданиями. Их можно создавать, менять и удалять свободно. */
@Service
public class HomeworkService {

    private final HomeworkRepository homeworks;
    private final LessonRepository lessons;

    public HomeworkService(HomeworkRepository homeworks, LessonRepository lessons) {
        this.homeworks = homeworks;
        this.lessons = lessons;
    }

    /** При получении списка задания с прошедшим сроком автоматически получают статус "Просрочено". */
    @Transactional
    public List<HomeworkDto> findAll() {
        List<Homework> list = homeworks.findAll(Sort.by("deadline"));
        LocalDate today = LocalDate.now();
        for (Homework h : list) {
            if (h.getStatus() == HomeworkStatus.ASSIGNED && h.getDeadline().isBefore(today)) {
                h.setStatus(HomeworkStatus.OVERDUE);
            }
        }
        homeworks.saveAll(list);
        return list.stream().map(this::toDto).toList();
    }

    public HomeworkDto create(HomeworkDto dto) {
        return save(new Homework(), dto);
    }

    public HomeworkDto update(Long id, HomeworkDto dto) {
        Homework homework = homeworks.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Домашнее задание не найдено."));
        return save(homework, dto);
    }

    public void delete(Long id) {
        if (!homeworks.existsById(id)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "Домашнее задание не найдено.");
        }
        homeworks.deleteById(id);
    }

    private HomeworkDto save(Homework homework, HomeworkDto dto) {
        if (dto.lessonId() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Выберите занятие.");
        }
        if (dto.description() == null || dto.description().isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Опишите домашнее задание.");
        }
        if (dto.deadline() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Укажите срок сдачи.");
        }
        Lesson lesson = lessons.findById(dto.lessonId())
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "Занятие не найдено."));

        homework.setLesson(lesson);
        homework.setDescription(dto.description().trim());
        homework.setDeadline(dto.deadline());
        homework.setStatus(dto.status() == null ? HomeworkStatus.ASSIGNED : dto.status());
        homework.setGrade(dto.grade());
        return toDto(homeworks.save(homework));
    }

    private HomeworkDto toDto(Homework h) {
        Lesson l = h.getLesson();
        String info = LessonDto.describe(l.getDateTime(), l.getStudent().getFullName(), l.getTopic().getTitle());
        return new HomeworkDto(h.getId(), l.getId(), info, h.getDescription(), h.getDeadline(),
                h.getStatus(), h.getGrade());
    }
}
