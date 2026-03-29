package com.wheres.api.message.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.message.domain.entity.Message;
import com.wheres.api.message.domain.repository.MessageRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DeleteMessageUseCase {

    private final MessageRepository messageRepository;
    private final AccountGateway accountGateway;

    public DeleteMessageUseCase(MessageRepository messageRepository, AccountGateway accountGateway) {
        this.messageRepository = messageRepository;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public void execute(UUID messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RecordNotFoundException("message " + messageId));

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        if (!message.getAuthorAccountId().equals(accountId)) {
            throw new AccessForbiddenException();
        }

        messageRepository.deleteById(messageId);
    }
}
