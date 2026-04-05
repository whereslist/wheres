package com.wheres.api.activityDocument.domain.repository;

import com.wheres.api.activity.domain.entity.Activity;

import java.util.UUID;

public interface ActivityDocumentRepository {
    void save(Activity activity);

    void delete(UUID activityId);
}
