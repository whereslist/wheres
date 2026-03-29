package com.wheres.api.message.infrastructure.rest;

import com.wheres.api.message.application.dto.CreateMessageRequestDTO;
import com.wheres.api.message.application.dto.MessageResponseDTO;
import com.wheres.api.message.application.usecase.CreateMessageUseCase;
import com.wheres.api.message.application.usecase.DeleteMessageUseCase;
import com.wheres.api.message.application.usecase.ListMessagesUseCase;
import com.wheres.api.message.domain.entity.Message;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class MessageController {

    private final ListMessagesUseCase listMessagesUseCase;
    private final CreateMessageUseCase createMessageUseCase;
    private final DeleteMessageUseCase deleteMessageUseCase;

    public MessageController(
            ListMessagesUseCase listMessagesUseCase,
            CreateMessageUseCase createMessageUseCase,
            DeleteMessageUseCase deleteMessageUseCase) {
        this.listMessagesUseCase = listMessagesUseCase;
        this.createMessageUseCase = createMessageUseCase;
        this.deleteMessageUseCase = deleteMessageUseCase;
    }

    @GetMapping("/public/topics/{topicSlug}/messages")
    public ResponseEntity<Page<MessageResponseDTO>> listMessages(
            @PathVariable String topicSlug,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(listMessagesUseCase.execute(topicSlug, PageRequest.of(page, size)));
    }

    @PostMapping("/topics/{topicSlug}/messages")
    public ResponseEntity<MessageResponseDTO> createMessage(
            @PathVariable String topicSlug,
            @Valid @RequestBody CreateMessageRequestDTO dto) {
        Message message = createMessageUseCase.execute(topicSlug, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(new MessageResponseDTO(
                message.getId(), message.getAuthorAliasName(), null,
                message.getContent(), message.getCreatedAt()));
    }

    @DeleteMapping("/messages/{messageId}")
    public ResponseEntity<Void> deleteMessage(@PathVariable UUID messageId) {
        deleteMessageUseCase.execute(messageId);
        return ResponseEntity.ok().build();
    }
}
