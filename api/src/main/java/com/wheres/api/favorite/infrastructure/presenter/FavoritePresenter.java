package com.wheres.api.favorite.infrastructure.presenter;

import com.wheres.api.favorite.application.dto.FavoriteDTO;
import com.wheres.api.favorite.application.dto.FavoriteListDTO;
import com.wheres.api.favorite.application.dto.FavoriteOutput;
import com.wheres.api.favorite.domain.entity.Favorite;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import java.time.Duration;

import java.util.List;

@Component
public class FavoritePresenter {

    private final StorageGateway storageGateway;

    public FavoritePresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public FavoriteDTO toDTO(Favorite fav) {
        if (fav == null) return null;
        return new FavoriteDTO(fav.getId(), fav.getTargetType(), fav.getTargetId(), fav.getCreatedAt());
    }

    public FavoriteListDTO toListDTO(FavoriteOutput out) {
        if (out == null) return null;
        String photoUrl = out.photoUrl() != null ? out.photoUrl() : null;
        String securePhotoUrl = photoUrl != null ? generateSecurePhotoUrl(photoUrl) : null;
        return new FavoriteListDTO(out.type(), out.aliasName(), out.name(), securePhotoUrl, out.createdAt());
    }

    public List<FavoriteListDTO> toListDTO(List<FavoriteOutput> outputs) {
        if (outputs == null) return List.of();
        return outputs.stream().map(this::toListDTO).toList();
    }

    public Page<FavoriteDTO> toDTO(Page<Favorite> page) {
        return page.map(this::toDTO);
    }

    public Page<FavoriteListDTO> toListDTO(Page<FavoriteOutput> page) {
        return page.map(this::toListDTO);
    }

     private String generateSecurePhotoUrl(String photoPath) {
        return storageGateway.generateTemporaryAccessUrl(
                photoPath,
                Duration.ofMinutes(5)
        );
    }
}
