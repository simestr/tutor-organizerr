package ru.tutor.server.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.tutor.common.LessonDto;
import ru.tutor.server.service.LessonService;

import java.util.List;

/** REST-адреса для работы с сущностью: GET, POST, PUT, DELETE по пути /api/lessons. */
@RestController
@RequestMapping("/api/lessons")
public class LessonController {

    private final LessonService service;

    public LessonController(LessonService service) {
        this.service = service;
    }

    @GetMapping
    public List<LessonDto> getAll() {
        return service.findAll();
    }

    @PostMapping
    public LessonDto create(@RequestBody LessonDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public LessonDto update(@PathVariable Long id, @RequestBody LessonDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
