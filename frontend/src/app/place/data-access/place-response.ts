import { OpeningHourResponse } from "../../opening-hour/data-access/model/opening-hour-response";
import { ReviewSummaryDto } from "../../service/data-access/model/service.model";
import { ContactInfoDto } from "../../shared/data-access/contact-info.model";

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
  displayAddress?: string;
  latitude: number;
  longitude: number;
  number?: string;
  unitNumber?: string;
  country?: AddressCountryDTO;
  region?: AddressRegionDTO;
}

/**
 * Reference to a parent place (e.g., a store inside a mall)
 */
export interface ParentPlaceDTO {
  aliasName: string;
  name: string;
  addressFormatted?: string;
}

export interface PlaceResponse {
  profile: PlaceProfileDTO;
  aliasName: string;
  about?: string | null;
  category: string;
  addressFormatted: string;
  address?: AddressResponseDTO;
  isOpen: boolean;
  filter: PlaceFilterDTO;
  contactInfo?: ContactInfoDto;
  openingHours: Record<number, OpeningHourResponse[]>;
  isFollowing: boolean;
  isFavorite?: boolean;
  followersCount: number;
  reviewSummary?: ReviewSummaryDto;

  // Parent place relationship
  parentPlace?: ParentPlaceDTO;
  isAddressInherited: boolean;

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
  tags?: string[];
}
