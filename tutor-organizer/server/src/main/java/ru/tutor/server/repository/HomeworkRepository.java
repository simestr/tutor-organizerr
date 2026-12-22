package ru.tutor.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.tutor.server.entity.Homework;

/** Готовые методы работы с таблицей (найти, сохранить, удалить) даёт Spring Data. */
public interface HomeworkRepository extends JpaRepository<Homework, Long> {

    /** Есть ли хотя бы одна запись, привязанная к занятию. */
    boolean existsByLessonId(Long lessonId);
}
