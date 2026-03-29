package com.wheres.api.topic.infrastructure.rest;

import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.topic.application.dto.CreateTopicRequestDTO;
import com.wheres.api.topic.application.dto.TopicResponseDTO;
import com.wheres.api.topic.application.usecase.CreateTopicUseCase;
import com.wheres.api.topic.application.usecase.ListTopicsUseCase;
import com.wheres.api.topic.application.usecase.TogglePinTopicUseCase;
import com.wheres.api.topic.domain.entity.Topic;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TopicController {

    private final ListTopicsUseCase listTopicsUseCase;
    private final CreateTopicUseCase createTopicUseCase;
    private final TogglePinTopicUseCase togglePinTopicUseCase;
    private final PersonRepository personRepository;
    private final StorageGateway storageGateway;

    public TopicController(
            ListTopicsUseCase listTopicsUseCase,
            CreateTopicUseCase createTopicUseCase,
            TogglePinTopicUseCase togglePinTopicUseCase,
            PersonRepository personRepository,
            StorageGateway storageGateway) {
        this.listTopicsUseCase = listTopicsUseCase;
        this.createTopicUseCase = createTopicUseCase;
        this.togglePinTopicUseCase = togglePinTopicUseCase;
        this.personRepository = personRepository;
        this.storageGateway = storageGateway;
    }

    @GetMapping("/public/channels/{channelSlug}/topics")
    public ResponseEntity<Page<TopicResponseDTO>> listTopics(
            @PathVariable String channelSlug,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(listTopicsUseCase.execute(channelSlug, PageRequest.of(page, size)));
    }

    @PostMapping("/channels/{channelSlug}/topics")
    public ResponseEntity<TopicResponseDTO> createTopic(
            @PathVariable String channelSlug,
            @Valid @RequestBody CreateTopicRequestDTO dto) {
        Topic topic = createTopicUseCase.execute(channelSlug, dto);
        String photoUrl = personRepository.findByAccountId(topic.getAuthorAccountId())
                .map(p -> p.getPhotoUrl())
                .orElse(null);
        if (photoUrl != null && !photoUrl.isBlank()
                && !photoUrl.startsWith("http://") && !photoUrl.startsWith("https://")) {
            photoUrl = storageGateway.generateTemporaryAccessUrl(photoUrl, Duration.ofMinutes(5));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(new TopicResponseDTO(
                topic.getSlug(), topic.getTitle(), topic.getAuthorAliasName(),
                photoUrl, topic.isPinned(), topic.getMessageCount(),
                topic.getLastActivityAt(), topic.getCreatedAt()));
    }

    @PostMapping("/topics/{topicSlug}/pin")
    public ResponseEntity<Map<String, Boolean>> togglePin(@PathVariable String topicSlug) {
        boolean pinned = togglePinTopicUseCase.execute(topicSlug);
        return ResponseEntity.ok(Map.of("pinned", pinned));
    }
}
