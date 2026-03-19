package com.wheres.api.post.domain.event;

import com.wheres.api.post.domain.entity.Post;

public record PostSavedEvent(Post post) {}
