package com.wheres.api.post.domain.repository;

import com.wheres.api.post.domain.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface PostRepository {

    Post save(Post post);

    Optional<Post> findBySlug(String slug);

    Page<Post> findByOwnerAccountId(UUID ownerAccountId, Pageable pageable);

    Page<Post> findActiveByOwnerAliasName(String ownerAliasName, Pageable pageable);

    List<Post> findActiveByOwnerAliasNameIn(Set<String> aliasNames, int limit);

    List<Post> findNearbyActive(double lat, double lon, double radiusKm, int maxAgeDays, int limit);

    List<Post> findAll();

    void delete(Post post);
}
