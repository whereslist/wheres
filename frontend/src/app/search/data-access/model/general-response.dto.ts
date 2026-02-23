/** Represents the type of entity in search results */
export type EntityType = 'place' | 'event' | 'person' | 'product';
/** Represents the type as returned from backend (index names) */
export type BackendEntityType = 'places' | 'events' | 'persons' | 'products';

/** Base search result with common fields and optional entity-specific fields */
export interface GeneralResponseDto {
  type: EntityType | BackendEntityType | string;
  aliasName: string;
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
  condition?: string;
  productStatus?: string;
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
  condition?: string;
  productStatus?: string;
}

/** Union type for all entity search results */
export type SearchResultDto = PlaceSearchResultDto | EventSearchResultDto | PersonSearchResultDto | ProductSearchResultDto | GeneralResponseDto;
