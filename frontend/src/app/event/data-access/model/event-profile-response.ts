import { EventStatus } from './event-status.enum';
import { EventType } from './event-type.enum';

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

export interface ScheduleParticipant {
  name: string;
  aliasName?: string | null;
  photoUrl?: string | null;
}

export interface ScheduleItemResponse {
  name: string;
  description?: string | null;
  startDateTime?: string | null;
  endDateTime?: string | null;
  orderIndex?: number | null;
  participants?: ScheduleParticipant[];
  isLive?: boolean;
  isPast?: boolean;
}

export interface EventProfileResponse {
  profile: {
    name: string;
    description: string | null;
    photoUrl: string | null;
  };
  aliasName: string;
  startDate: string;
  endDate: string | null;
  eventType: EventType;
  status: EventStatus;
  capacity: number | null;
  confirmedCount: number;
  externalUrl: string | null;
  placeAliasName: string | null;
  placeName: string | null;
  addressFormatted: string | null;
  address?: AddressResponseDTO;
  timezone?: string | null;
  isPast: boolean;
  isFull: boolean;
  isHappening: boolean;
  isFollowing: boolean;
  isFavorite?: boolean;
  isConfirmed: boolean;
}
