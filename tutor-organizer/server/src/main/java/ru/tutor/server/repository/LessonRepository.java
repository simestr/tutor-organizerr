package ru.tutor.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.tutor.common.LessonStatus;
import ru.tutor.server.entity.Lesson;

import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    /** Есть ли занятия у ученика. */
    boolean existsByStudentId(Long studentId);

    /** Есть ли занятия по теме. */
    boolean existsByTopicId(Long topicId);

    /** Все занятия, кроме указанного статуса (нужно для проверки пересечений). */
    List<Lesson> findByStatusNot(LessonStatus status);
}
