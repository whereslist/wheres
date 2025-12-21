package com.wheres.api.follow.domain.port;

import com.wheres.api.follow.domain.entity.TargetType;

import java.util.UUID;

public interface TargetResolverPort {
    UUID resolveId(TargetType type, String aliasName);
}
