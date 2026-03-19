package com.wheres.api.post.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.post.application.dto.CreatePostRequestDTO;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.event.PostSavedEvent;
import com.wheres.api.post.domain.model.AudienceType;
import com.wheres.api.post.domain.repository.PostRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CreatePostUseCase {

    private final PostRepository postRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;
    private final PlaceRepository placeRepository;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;
    private final PersonRepository personRepository;

    public CreatePostUseCase(
            PostRepository postRepository,
            AccountGateway accountGateway,
            ApplicationEventPublisher eventPublisher,
            PlaceRepository placeRepository,
            FindOrCreateAddressUseCase findOrCreateAddressUseCase,
            PersonRepository personRepository) {
        this.postRepository = postRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
        this.placeRepository = placeRepository;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
        this.personRepository = personRepository;
    }

    public Post execute(CreatePostRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Post payload is required");
        }

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Person person = personRepository.findByAccountId(accountId)
                .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId));
        Alias ownerAlias = person.getAlias();

        String slug = generateSlug(UUID.randomUUID().toString());

        boolean placeReferenceProvided = dto.placeId() != null
                || (dto.placeAliasName() != null && !dto.placeAliasName().isBlank());

        Place place = null;
        if (dto.placeId() != null) {
            place = placeRepository.findById(dto.placeId()).orElse(null);
        } else if (dto.placeAliasName() != null && !dto.placeAliasName().isBlank()) {
            place = placeRepository.findByAliasName(dto.placeAliasName()).orElse(null);
        }
        if (placeReferenceProvided && place == null) {
            throw new IllegalArgumentException("Selected place was not found");
        }

        Address address = null;
        if (place == null && dto.address() != null) {
            address = findOrCreateAddressUseCase.execute(dto.address());
        }

        Post post = new Post(
                null,
                slug,
                accountId,
                ownerAlias,
                dto.content(),
                dto.audienceType() != null ? dto.audienceType() : AudienceType.NEIGHBORHOOD,
                null,
                place,
                address,
                dto.photoUrls(),
                dto.mentionedAliasNames(),
                null,
                null,
                0L,
                0L,
                0L
        );

        Post saved = postRepository.save(post);
        eventPublisher.publishEvent(new PostSavedEvent(saved));
        return saved;
    }

    private String generateSlug(String uuid) {
        return "post-" + uuid.substring(0, 12);
    }
}
