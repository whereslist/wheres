package com.wheres.api.post.infrastructure.persistence;

import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.repository.PostRepository;
import com.wheres.api.post.infrastructure.mapper.PostMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public class JpaPostRepository implements PostRepository {

    private final SpringDataPostRepository springDataPostRepository;
    private final PostMapper postMapper;

    public JpaPostRepository(
            SpringDataPostRepository springDataPostRepository,
            PostMapper postMapper) {
        this.springDataPostRepository = springDataPostRepository;
        this.postMapper = postMapper;
    }

    @Override
    public Post save(Post post) {
        PostEntity entity = postMapper.toEntity(post);
        setPhotos(entity, post.getPhotoUrls());
        setMentions(entity, post.getMentionedAliasNames());
        PostEntity saved = springDataPostRepository.save(entity);
        return postMapper.toDomain(saved);
    }

    @Override
    public Optional<Post> findBySlug(String slug) {
        return springDataPostRepository.findBySlug(slug)
                .map(postMapper::toDomain);
    }

    @Override
    public Page<Post> findByOwnerAccountId(UUID ownerAccountId, Pageable pageable) {
        return springDataPostRepository
                .findByOwnerAccountIdOrderByCreatedAtDesc(ownerAccountId, pageable)
                .map(postMapper::toDomain);
    }

    @Override
    public Page<Post> findActiveByOwnerAliasName(String ownerAliasName, Pageable pageable) {
        return springDataPostRepository
                .findActiveByOwnerAliasName(ownerAliasName, pageable)
                .map(postMapper::toDomain);
    }

    @Override
    public List<Post> findActiveByOwnerAliasNameIn(Set<String> aliasNames, int limit) {
        if (aliasNames == null || aliasNames.isEmpty()) return List.of();
        return springDataPostRepository.findActiveByOwnerAliasNameIn(aliasNames, Pageable.ofSize(limit))
                .stream()
                .map(postMapper::toDomain)
                .toList();
    }

    @Override
    public List<Post> findNearbyActive(double lat, double lon, double radiusKm, int maxAgeDays, int limit) {
        return springDataPostRepository.findNearbyActive(lat, lon, radiusKm, maxAgeDays, Pageable.ofSize(limit))
                .stream()
                .map(postMapper::toDomain)
                .toList();
    }

    @Override
    public List<Post> findAll() {
        return springDataPostRepository.findAll()
                .stream()
                .map(postMapper::toDomain)
                .toList();
    }

    @Override
    public void delete(Post post) {
        springDataPostRepository.findBySlug(post.getSlug())
                .ifPresent(springDataPostRepository::delete);
    }

    private void setPhotos(PostEntity entity, List<String> photoUrls) {
        if (entity.getPhotos() == null) {
            entity.setPhotos(new LinkedHashSet<>());
        }
        entity.getPhotos().clear();
        if (photoUrls == null) return;
        for (int i = 0; i < photoUrls.size(); i++) {
            PostPhotoEntity photo = new PostPhotoEntity();
            photo.setPost(entity);
            photo.setUrl(photoUrls.get(i));
            photo.setDisplayOrder(i);
            entity.getPhotos().add(photo);
        }
    }

    private void setMentions(PostEntity entity, List<String> mentionedAliasNames) {
        if (entity.getMentions() == null) {
            entity.setMentions(new LinkedHashSet<>());
        }
        entity.getMentions().clear();
        if (mentionedAliasNames == null) return;
        for (String aliasName : mentionedAliasNames) {
            PostMentionEntity mention = new PostMentionEntity();
            mention.setPost(entity);
            mention.setAliasName(aliasName);
            entity.getMentions().add(mention);
        }
    }
}
