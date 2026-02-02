import {OpeningHourResponse} from "../../opening-hour/data-access/model/opening-hour-response";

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

export interface PlaceResponse {
  profile: PlaceProfileDTO;
  aliasName: string;
  category: string;
  addressFormatted: string;
  isOpen: boolean;
  filter: PlaceFilterDTO;
  openingHours: Record<number, OpeningHourResponse[]>;
  isFollowing: boolean;
  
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
