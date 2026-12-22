package ru.tutor.server.service;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import ru.tutor.common.Difficulty;
import ru.tutor.common.TopicDto;
import ru.tutor.server.entity.Topic;
import ru.tutor.server.exception.BusinessException;
import ru.tutor.server.repository.LessonRepository;
import ru.tutor.server.repository.TopicRepository;

import java.util.List;

/** Логика работы с темами. */
@Service
public class TopicService {

    private final TopicRepository topics;
    private final LessonRepository lessons;

    public TopicService(TopicRepository topics, LessonRepository lessons) {
        this.topics = topics;
        this.lessons = lessons;
    }

    public List<TopicDto> findAll() {
        return topics.findAll(Sort.by("title")).stream().map(this::toDto).toList();
    }

    public TopicDto create(TopicDto dto) {
        return save(new Topic(), dto);
    }

    public TopicDto update(Long id, TopicDto dto) {
        return save(find(id), dto);
    }

    /** Правило: тему нельзя удалить, если она используется в занятиях. */
    public void delete(Long id) {
        Topic topic = find(id);
        if (lessons.existsByTopicId(id)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Нельзя удалить тему: она используется в занятиях.");
        }
        topics.delete(topic);
    }

    private Topic find(Long id) {
        return topics.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Тема не найдена."));
    }

    private TopicDto save(Topic topic, TopicDto dto) {
        if (dto.title() == null || dto.title().isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Укажите название темы.");
        }
        topic.setTitle(dto.title().trim());
        topic.setDescription(dto.description());
        topic.setMaterialUrl(dto.materialUrl());
        topic.setDifficulty(dto.difficulty() == null ? Difficulty.MEDIUM : dto.difficulty());
        return toDto(topics.save(topic));
    }

    private TopicDto toDto(Topic t) {
        return new TopicDto(t.getId(), t.getTitle(), t.getDescription(), t.getMaterialUrl(), t.getDifficulty());
    }
}
