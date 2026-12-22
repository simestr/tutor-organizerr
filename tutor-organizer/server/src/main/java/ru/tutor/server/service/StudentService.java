package ru.tutor.server.service;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import ru.tutor.common.StudentDto;
import ru.tutor.server.entity.Student;
import ru.tutor.server.exception.BusinessException;
import ru.tutor.server.repository.LessonRepository;
import ru.tutor.server.repository.StudentRepository;

import java.util.List;

/** Логика работы с учениками и проверка правил. */
@Service
public class StudentService {

    private final StudentRepository students;
    private final LessonRepository lessons;

    public StudentService(StudentRepository students, LessonRepository lessons) {
        this.students = students;
        this.lessons = lessons;
    }

    public List<StudentDto> findAll() {
        return students.findAll(Sort.by("fullName")).stream().map(this::toDto).toList();
    }

    public StudentDto create(StudentDto dto) {
        return save(new Student(), dto);
    }

    public StudentDto update(Long id, StudentDto dto) {
        return save(find(id), dto);
    }

    /** Правило: ученика нельзя удалить, если у него есть занятия. */
    public void delete(Long id) {
        Student student = find(id);
        if (lessons.existsByStudentId(id)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Нельзя удалить ученика: у него есть занятия.");
        }
        students.delete(student);
    }

    private Student find(Long id) {
        return students.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Ученик не найден."));
    }

    private StudentDto save(Student student, StudentDto dto) {
        if (isBlank(dto.fullName())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Укажите ФИО ученика.");
        }
        if (isBlank(dto.contact())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Укажите контакт ученика (телефон или Telegram).");
        }
        student.setFullName(dto.fullName().trim());
        student.setContact(dto.contact().trim());
        student.setGrade(dto.grade());
        student.setGoal(dto.goal());
        return toDto(students.save(student));
    }

    private StudentDto toDto(Student s) {
        return new StudentDto(s.getId(), s.getFullName(), s.getContact(), s.getGrade(), s.getGoal());
    }

    private boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
