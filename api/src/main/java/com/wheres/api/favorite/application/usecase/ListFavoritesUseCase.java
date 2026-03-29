package com.wheres.api.favorite.application.usecase;

import com.wheres.api.favorite.application.dto.FavoriteOutput;
import com.wheres.api.favorite.domain.entity.Favorite;
import com.wheres.api.favorite.domain.repository.FavoriteRepository;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Service
public class ListFavoritesUseCase {
    private final FavoriteRepository favoriteRepository;
    private final PersonRepository personRepository;
    private final PlaceRepository placeRepository;
    private final EventRepository eventRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final CommunityRepository communityRepository;

    public ListFavoritesUseCase(FavoriteRepository favoriteRepository,
                                PersonRepository personRepository,
                                PlaceRepository placeRepository,
                                EventRepository eventRepository,
                                ServiceProviderRepository serviceProviderRepository,
                                CommunityRepository communityRepository) {
        this.favoriteRepository = favoriteRepository;
        this.personRepository = personRepository;
        this.placeRepository = placeRepository;
        this.eventRepository = eventRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.communityRepository = communityRepository;
    }

    public Page<FavoriteOutput> execute(UUID followerId, int page, int size) {
        var pageReq = PageRequest.of(page, size);
        Page<Favorite> favorites = favoriteRepository.findByFollowerId(followerId, pageReq);

        Locale locale = LocaleContextHolder.getLocale();

        List<FavoriteOutput> outputs = favorites.stream().map(fav -> {
            return switch (fav.getTargetType()) {
                case PERSON -> personRepository.findById(fav.getTargetId())
                        .map(p -> new FavoriteOutput(fav.getId(), fav.getFollowerId(), TargetType.PERSON, fav.getTargetId(), p.getAliasName(), p.getName(), p.getPhotoUrl(), fav.getCreatedAt()))
                        .orElse(null);
                case PLACE -> placeRepository.findById(fav.getTargetId())
                        .map(p -> new FavoriteOutput(fav.getId(), fav.getFollowerId(), TargetType.PLACE, fav.getTargetId(), p.getAliasName(), p.getName(), p.getPhotoUrl(), fav.getCreatedAt()))
                        .orElse(null);
                case EVENT -> eventRepository.findById(fav.getTargetId())
                        .map(e -> new FavoriteOutput(fav.getId(), fav.getFollowerId(), TargetType.EVENT, fav.getTargetId(), e.getAliasName(), e.getName(), e.getPhotoUrl(), fav.getCreatedAt()))
                        .orElse(null);
                case SERVICE_PROVIDER -> serviceProviderRepository.findById(fav.getTargetId())
                        .map(p -> new FavoriteOutput(fav.getId(), fav.getFollowerId(), TargetType.SERVICE_PROVIDER, fav.getTargetId(), p.getAliasName(), p.getName(), p.getPhotoUrl(), fav.getCreatedAt()))
                        .orElse(null);
                case COMMUNITY -> communityRepository.findById(fav.getTargetId())
                        .map(c -> new FavoriteOutput(fav.getId(), fav.getFollowerId(), TargetType.COMMUNITY, fav.getTargetId(), c.getAliasName(), c.getName(), c.getPhotoUrl(), fav.getCreatedAt()))
                        .orElse(null);
            };
        }).filter(Objects::nonNull).toList();

        return new PageImpl<>(outputs, pageReq, favorites.getTotalElements());
    }
}
