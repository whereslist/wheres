package com.wheres.api.activityDocument.infrastructure.mapper;

import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activityDocument.domain.entity.ActivityDocument;
import com.wheres.api.address.domain.entity.Address;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;
import org.springframework.stereotype.Component;

@Component
public class ActivityDocumentMapper {

    public ActivityDocument toDocument(Activity activity) {
        if (activity == null) {
            return null;
        }

        ActivityDocument document = new ActivityDocument();
        document.setId(activity.getId());
        document.setSlug(activity.getSlug());
        document.setName(activity.getTitle());
        document.setDescription(activity.getDescription());
        document.setPhotoUrl(extractFirstPhoto(activity));
        document.setNextOccurrence(activity.getNextOccurrence());
        document.setPlaceName(activity.getPlaceName());
        document.setAddress(activity.getAddressFormatted());
        document.setStatus(activity.getStatus() != null ? activity.getStatus().name() : null);
        document.setParticipantCount((long) activity.getParticipantCount());
        document.setTags(activity.getTags() != null ? activity.getTags() : java.util.List.of());
        document.setLocation(mapLocation(activity));
        return document;
    }

    private String extractFirstPhoto(Activity activity) {
        if (activity.getPhotoUrls() == null || activity.getPhotoUrls().isEmpty()) {
            return null;
        }
        return activity.getPhotoUrls().get(0);
    }

    private GeoPoint mapLocation(Activity activity) {
        Address address = activity.getEffectiveAddress();
        if (address == null || address.getLatitude() == null || address.getLongitude() == null) {
            return null;
        }
        return new GeoPoint(address.getLatitude().doubleValue(), address.getLongitude().doubleValue());
    }
}
