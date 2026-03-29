package com.wheres.api.favorite.infrastructure.rest;

import com.wheres.api.favorite.application.usecase.FavoriteUseCase;
import com.wheres.api.favorite.application.usecase.ListFavoritesUseCase;
import com.wheres.api.favorite.application.usecase.UnfavoriteUseCase;
import com.wheres.api.favorite.infrastructure.presenter.FavoritePresenter;
import com.wheres.api.favorite.application.dto.FavoriteDTO;
import com.wheres.api.favorite.application.dto.FavoriteListDTO;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/public/favorites")
public class FavoriteController {

    private final FavoriteUseCase favoriteUseCase;
    private final UnfavoriteUseCase unfavoriteUseCase;
    private final ListFavoritesUseCase listFavoritesUseCase;
    private final FavoritePresenter favoritePresenter;
    private final PersonRepository personRepository;
    private final PlaceRepository placeRepository;
    private final EventRepository eventRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final CommunityRepository communityRepository;

    public FavoriteController(FavoriteUseCase favoriteUseCase,
                              UnfavoriteUseCase unfavoriteUseCase,
                              ListFavoritesUseCase listFavoritesUseCase,
                              FavoritePresenter favoritePresenter,
                              PersonRepository personRepository,
                              PlaceRepository placeRepository,
                              EventRepository eventRepository,
                              ServiceProviderRepository serviceProviderRepository,
                              CommunityRepository communityRepository) {
        this.favoriteUseCase = favoriteUseCase;
        this.unfavoriteUseCase = unfavoriteUseCase;
        this.listFavoritesUseCase = listFavoritesUseCase;
        this.favoritePresenter = favoritePresenter;
        this.personRepository = personRepository;
        this.placeRepository = placeRepository;
        this.eventRepository = eventRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.communityRepository = communityRepository;
    }

    @PostMapping("/{targetType}/{aliasName}")
    public ResponseEntity<FavoriteDTO> favorite(@AuthenticationPrincipal(expression = "account.id") UUID userId,
                                                 @PathVariable("targetType") String targetType,
                                                 @PathVariable("aliasName") String aliasName) {
        TargetType t = TargetType.valueOf(targetType.toUpperCase());
        UUID targetId = resolveTargetId(t, aliasName);
        if (targetId == null) return ResponseEntity.badRequest().build();
        var created = favoriteUseCase.execute(userId, t, targetId);
        var dto = favoritePresenter.toDTO(created);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{targetType}/{aliasName}")
    public ResponseEntity<Void> unfavorite(@AuthenticationPrincipal(expression = "account.id") UUID userId,
                                           @PathVariable("targetType") String targetType,
                                           @PathVariable("aliasName") String aliasName) {
        TargetType t = TargetType.valueOf(targetType.toUpperCase());
        UUID targetId = resolveTargetId(t, aliasName);
        if (targetId == null) return ResponseEntity.badRequest().build();
        unfavoriteUseCase.execute(userId, t, targetId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<List<FavoriteListDTO>> myFavorites(@AuthenticationPrincipal(expression = "account.id") UUID userId,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "20") int size) {
        var result = listFavoritesUseCase.execute(userId, page, size);
        var dtoPage = favoritePresenter.toListDTO(result);
        return ResponseEntity.ok(dtoPage.getContent());
    }

    private UUID resolveTargetId(TargetType t, String aliasName) {
        return switch (t) {
            case PERSON -> personRepository.findIdByAliasName(aliasName).orElse(null);
            case PLACE -> placeRepository.findIdByAliasName(aliasName).orElse(null);
            case EVENT -> eventRepository.findIdByAliasName(aliasName).orElse(null);
            case SERVICE_PROVIDER -> serviceProviderRepository.findByAliasName(aliasName).map(p -> p.getId()).orElse(null);
            case COMMUNITY -> communityRepository.findByAliasName(aliasName).map(c -> c.getId()).orElse(null);
        };
    }
}
