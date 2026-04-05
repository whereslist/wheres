/** Represents the type of entity in search results */
export type EntityType = 'place' | 'event' | 'activity' | 'person' | 'product' | 'service' | 'announcement' | 'service_provider';
/** Represents the type as returned from backend (index names) */
export type BackendEntityType = 'places' | 'events' | 'activities' | 'persons' | 'products' | 'services' | 'announcements' | 'service_providers';

/** Base search result with common fields and optional entity-specific fields */
export interface GeneralResponseDto {
  type: EntityType | BackendEntityType | string;
  aliasName?: string;
  slug?: string;
  photoUrl: string;
  name: string;
  description: string;

  // Place-specific fields (optional, returned by backend for places)
  category?: string;
  address?: string;
  isOpen?: boolean;
  rating?: number;
  priceRange?: string;
  isCommercial?: boolean;
  isNature?: boolean;
  isPublicSpace?: boolean;
  isMobile?: boolean;
  isResidence?: boolean;

  // Event-specific fields (optional, returned by backend for events)
  startDate?: string;
  eventType?: string;
  placeName?: string;
  isHappening?: boolean;

  // Person-specific fields (optional, returned by backend for persons)
  followerCount?: number;
  followingCount?: number;

  // Product-specific fields (optional, returned by backend for products)
  price?: number;
  currency?: string;
  condition?: string;
  productStatus?: string;
  productCategory?: string;
  productType?: string;
  productPriceUnit?: string;
  bedrooms?: number;
  areaM2?: number;
  vehicleYear?: number;
  mileageKm?: number;
  bathrooms?: number;
  petFriendly?: boolean;
  furnished?: string;
  parkingSpots?: number;

  // Service-specific fields (optional, returned by backend for services)
  priceUnit?: string;
  serviceStatus?: string;
  serviceMode?: string;
  availabilityRules?: AvailabilityRuleSummaryDto[];

  // Announcement-specific fields (optional, returned by backend for announcements)
  announcementType?: string;
  announcementStatus?: string;
  announcementExpiresAt?: string;
  announcementCreatedAt?: string;

  // ServiceProvider-specific fields (optional, returned by backend for service_providers)
  reviewsCount?: number;
  tags?: string[];
  availabilityNote?: string;
}

export interface AvailabilityRuleSummaryDto {
  dayOfWeek: string;
  startTime: string;
  endTime: string;
}

/** Place-specific search result */
export interface PlaceSearchResultDto extends GeneralResponseDto {
  type: 'place' | 'places';
  category?: string;
  address?: string;
  isOpen?: boolean;
  rating?: number;
  priceRange?: string;
  reviewCount?: number;
}

/** Event-specific search result */
export interface EventSearchResultDto extends GeneralResponseDto {
  type: 'event' | 'events';
  startDate?: string;
  endDate?: string;
  placeName?: string;
  address?: string;
  isHappening?: boolean;
  isPast?: boolean;
}

/** Activity-specific search result */
export interface ActivitySearchResultDto extends GeneralResponseDto {
  type: 'activity' | 'activities';
}

/** Person-specific search result */
export interface PersonSearchResultDto extends GeneralResponseDto {
  type: 'person' | 'persons';
  followerCount?: number;
  followingCount?: number;
}

/** Product-specific search result */
export interface ProductSearchResultDto extends GeneralResponseDto {
  type: 'product' | 'products';
  price?: number;
  currency?: string;
  condition?: string;
  productStatus?: string;
  productCategory?: string;
  productType?: string;
  productPriceUnit?: string;
  bedrooms?: number;
  areaM2?: number;
  vehicleYear?: number;
  mileageKm?: number;
  bathrooms?: number;
  petFriendly?: boolean;
  furnished?: string;
  parkingSpots?: number;
}

/** Service-specific search result */
export interface ServiceSearchResultDto extends GeneralResponseDto {
  type: 'service' | 'services';
  price?: number;
  currency?: string;
  priceUnit?: string;
  serviceStatus?: string;
  serviceMode?: string;
  rating?: number;
}

/** Announcement-specific search result */
export interface AnnouncementSearchResultDto extends GeneralResponseDto {
  type: 'announcement' | 'announcements';
  announcementType?: string;
  announcementStatus?: string;
  announcementExpiresAt?: string;
  announcementCreatedAt?: string;
}

/** Service-provider-specific search result */
export interface ServiceProviderSearchResultDto extends GeneralResponseDto {
  type: 'service_provider' | 'service_providers';
  rating?: number;
}

/** Union type for all entity search results */
export type SearchResultDto = PlaceSearchResultDto | EventSearchResultDto | ActivitySearchResultDto | PersonSearchResultDto | ProductSearchResultDto | ServiceSearchResultDto | AnnouncementSearchResultDto | ServiceProviderSearchResultDto | GeneralResponseDto;
