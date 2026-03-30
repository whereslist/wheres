package com.wheres.api.topic.infrastructure.rest;

import com.wheres.api.topic.application.dto.CreateTopicRequestDTO;
import com.wheres.api.topic.application.dto.TopicResponseDTO;
import com.wheres.api.topic.application.usecase.CreateTopicUseCase;
import com.wheres.api.topic.application.usecase.ListTopicsUseCase;
import com.wheres.api.topic.application.usecase.TogglePinTopicUseCase;
import com.wheres.api.topic.domain.entity.Topic;
import com.wheres.api.topic.infrastructure.presenter.TopicPresenter;
import com.wheres.api.person.domain.repository.PersonRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class TopicController {

    private final ListTopicsUseCase listTopicsUseCase;
    private final CreateTopicUseCase createTopicUseCase;
    private final TogglePinTopicUseCase togglePinTopicUseCase;
    private final TopicPresenter topicPresenter;
    private final PersonRepository personRepository;

    public TopicController(
            ListTopicsUseCase listTopicsUseCase,
            CreateTopicUseCase createTopicUseCase,
            TogglePinTopicUseCase togglePinTopicUseCase,
            TopicPresenter topicPresenter,
            PersonRepository personRepository) {
        this.listTopicsUseCase = listTopicsUseCase;
        this.createTopicUseCase = createTopicUseCase;
        this.togglePinTopicUseCase = togglePinTopicUseCase;
        this.topicPresenter = topicPresenter;
        this.personRepository = personRepository;
    }

    @GetMapping("/public/channels/{channelSlug}/topics")
    public ResponseEntity<Page<TopicResponseDTO>> listTopics(
            @PathVariable String channelSlug,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var result = listTopicsUseCase.execute(channelSlug, PageRequest.of(page, size));
        return ResponseEntity.ok(topicPresenter.toResponsePage(result.topics(), result.photoMap()));
    }

    @PostMapping("/channels/{channelSlug}/topics")
    public ResponseEntity<TopicResponseDTO> createTopic(
            @PathVariable String channelSlug,
            @Valid @RequestBody CreateTopicRequestDTO dto) {
        Topic topic = createTopicUseCase.execute(channelSlug, dto);
        String rawPhotoUrl = personRepository.findByAccountId(topic.getAuthorAccountId())
                .map(p -> p.getPhotoUrl())
                .orElse(null);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(topicPresenter.toResponseDTO(topic, rawPhotoUrl));
    }

    @PostMapping("/topics/{topicSlug}/pin")
    public ResponseEntity<Map<String, Boolean>> togglePin(@PathVariable String topicSlug) {
        boolean pinned = togglePinTopicUseCase.execute(topicSlug);
        return ResponseEntity.ok(Map.of("pinned", pinned));
    }
}
