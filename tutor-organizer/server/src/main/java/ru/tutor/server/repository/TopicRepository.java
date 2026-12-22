package ru.tutor.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.tutor.server.entity.Topic;

/** Готовые методы работы с таблицей (найти, сохранить, удалить) даёт Spring Data. */
public interface TopicRepository extends JpaRepository<Topic, Long> {
}
