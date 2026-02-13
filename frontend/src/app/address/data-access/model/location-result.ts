/**
 * Unified location result that can be either a Place or a geocoded Address.
 * Used by both create-place, create-event, and address editing components.
 */
export interface LocationResult {
  fullAddress: string;
  displaySecondary: string;
  isPlace: boolean;
  placeAliasName?: string;
  geocodingData?: any;
  latitude?: number;
  longitude?: number;
}
