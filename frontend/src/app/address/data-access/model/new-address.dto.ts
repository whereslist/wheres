export interface NewAddressDto {
  countryCode: string;
  latitude: number;
  longitude: number;
  regionCode?: string;
  postalCode?: string;
  districtName?: string;
  cityName?: string;
  localityName?: string;
  neighborhoodName?: string;
  streetName?: string;
  /**
   * Human-friendly label shown in UI.
   */
  displayAddress?: string;
  /**
   * Canonical geocoded address returned by Mapbox.
   */
  formattedAddress: string;
  number?: string;
  unitNumber?: string;
}
