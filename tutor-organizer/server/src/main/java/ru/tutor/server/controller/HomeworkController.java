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
import ru.tutor.common.HomeworkDto;
import ru.tutor.server.service.HomeworkService;

import java.util.List;

/** REST-адреса для работы с сущностью: GET, POST, PUT, DELETE по пути /api/homework. */
@RestController
@RequestMapping("/api/homework")
public class HomeworkController {

    private final HomeworkService service;

    public HomeworkController(HomeworkService service) {
        this.service = service;
    }

    @GetMapping
    public List<HomeworkDto> getAll() {
        return service.findAll();
    }

    @PostMapping
    public HomeworkDto create(@RequestBody HomeworkDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public HomeworkDto update(@PathVariable Long id, @RequestBody HomeworkDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
