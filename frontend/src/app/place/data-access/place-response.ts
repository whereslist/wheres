import { OpeningHourResponse } from "../../opening-hour/data-access/model/opening-hour-response";

export interface PlaceProfileDTO {
  name: string;
  description: string;
  photoUrl?: string;
}

export interface PlaceFilterDTO {
  isCommercial: boolean;
  isMobile: boolean;
  isNature: boolean;
  isResidence: boolean;
  isPublicSpace: boolean;
}

export interface AddressCountryDTO {
  countryCode: string;
  countryCodeAlpha2: string;
  name: string;
}

export interface AddressRegionDTO {
  regionShortCode: string;
  name: string;
}

export interface AddressResponseDTO {
  id: number;
  formattedAddress: string;
  latitude: number;
  longitude: number;
  number?: string;
  unitNumber?: string;
  country?: AddressCountryDTO;
  region?: AddressRegionDTO;
}

export interface PlaceResponse {
  profile: PlaceProfileDTO;
  aliasName: string;
  category: string;
  addressFormatted: string;
  address?: AddressResponseDTO;
  isOpen: boolean;
  filter: PlaceFilterDTO;
  openingHours: Record<number, OpeningHourResponse[]>;
  isFollowing: boolean;
  followersCount: number;

  // Convenience getters for backwards compatibility
  name?: string;
  description?: string;
  photoUrl?: string;
  isCommercial?: boolean;
  isMobile?: boolean;
  isNature?: boolean;
  isResidence?: boolean;
  isPublicSpace?: boolean;
  openingHoursByDay?: Record<number, OpeningHourResponse[]>;
}
