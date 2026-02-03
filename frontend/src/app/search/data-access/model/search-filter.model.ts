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
  sortBy?: SearchSortOption;
}

/** Available sort options for search results */
export type SearchSortOption = 'relevance' | 'name' | 'rating' | 'date' | 'distance';

/** Filter chip for UI display */
export interface FilterChip {
  key: keyof SearchFilter;
  label: string;
  value: string | boolean | Date;
  removable: boolean;
}
