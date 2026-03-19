import { EntityType } from './general-response.dto';

/** Filter configuration for search operations */
export interface SearchFilter {
  entityType?: EntityType;
  query?: string;
  category?: string;
  location?: string;
  dateFrom?: Date;
  dateTo?: Date;
  isOpen?: boolean;
  minRating?: number;      // 0-10
  priceRange?: PriceRange;
  isCommercial?: boolean;
  isNature?: boolean;
  isPublicSpace?: boolean;
  sortBy?: SearchSortOption;
  // Event-specific filters
  eventType?: 'ONLINE' | 'PRESENTIAL' | 'HYBRID';
  timeFilter?: 'upcoming' | 'past';
  // Product-specific filters
  productType?: 'SALE' | 'RENT' | 'OFFER';
  condition?: 'NEW' | 'USED';
  // Service-specific filters
  serviceMode?: 'REMOTE' | 'ON_SITE' | 'BOTH';
  // Announcement-specific filters
  announcementType?: 'LOOKING_FOR' | 'OFFERING' | 'LOST_AND_FOUND' | 'NEIGHBORHOOD';
  // Price range (literal value, currency-specific)
  minPrice?: number;
  maxPrice?: number;
  currency?: string;
  // Geo proximity filtering
  lat?: number;
  lon?: number;
  radiusKm?: number;
}

/** Price range options for filtering */
export type PriceRange = 'CHEAP' | 'ECONOMICAL' | 'MODERATE' | 'ELEVATED' | 'EXPENSIVE';

/** Available sort options for search results */
export type SearchSortOption = 'relevance' | 'price_asc' | 'price_desc' | 'rating_desc' | 'newest';

/** Filter chip for UI display */
export interface FilterChip {
  key: keyof SearchFilter;
  label: string;
  value: string | boolean | Date;
  removable: boolean;
}
