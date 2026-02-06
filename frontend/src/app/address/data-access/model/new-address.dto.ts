export interface NewAddressDto {
  countryCode: string;
  latitude?: number;
  longitude?: number;
  regionCode?: string;
  postalCode?: string;
  districtName?: string;
  cityName?: string;
  localityName?: string;
  neighborhoodName?: string;
  streetName?: string;
  formattedAddress?: string;
  number?: string;
  unitNumber?: string;
}
