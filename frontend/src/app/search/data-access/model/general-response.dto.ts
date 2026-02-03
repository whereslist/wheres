/** Represents the type of entity in search results */
export type EntityType = 'place' | 'event' | 'person';

/** Base search result with common fields */
export interface GeneralResponseDto {
  type: EntityType | string;
  aliasName: string;
  photoUrl: string;
  name: string;
  description: string;
}

/** Place-specific search result */
export interface PlaceSearchResultDto extends GeneralResponseDto {
  type: 'place';
  category?: string;
  address?: string;
  isOpen?: boolean;
  rating?: number;
  reviewCount?: number;
}

/** Event-specific search result */
export interface EventSearchResultDto extends GeneralResponseDto {
  type: 'event';
  startDate?: string;
  endDate?: string;
  placeName?: string;
  address?: string;
  isHappening?: boolean;
  isPast?: boolean;
}

/** Person-specific search result */
export interface PersonSearchResultDto extends GeneralResponseDto {
  type: 'person';
  followerCount?: number;
}

/** Union type for all entity search results */
export type SearchResultDto = PlaceSearchResultDto | EventSearchResultDto | PersonSearchResultDto | GeneralResponseDto;
