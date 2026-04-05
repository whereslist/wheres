package com.wheres.api.activity.domain.event;

import com.wheres.api.activity.domain.entity.Activity;

public record ActivityDeletedEvent(Activity activity) {
}
