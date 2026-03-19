package com.wheres.api.postDocument.application.listener;

import com.wheres.api.post.domain.event.PostSavedEvent;
import com.wheres.api.postDocument.application.usecase.IndexPostUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class PostEventListener {

    private static final Logger logger = LoggerFactory.getLogger(PostEventListener.class);

    private final IndexPostUseCase indexPostUseCase;

    public PostEventListener(IndexPostUseCase indexPostUseCase) {
        this.indexPostUseCase = indexPostUseCase;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePostSavedEvent(PostSavedEvent event) {
        try {
            indexPostUseCase.execute(event.post());
        } catch (Exception e) {
            logger.error("Failed to index post {} to Elasticsearch: {}", event.post().getId(), e.getMessage());
        }
    }
}
