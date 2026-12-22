package ru.tutor.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.tutor.server.entity.Student;

/** Готовые методы работы с таблицей (найти, сохранить, удалить) даёт Spring Data. */
public interface StudentRepository extends JpaRepository<Student, Long> {
}
