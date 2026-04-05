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
  displayAddress?: string;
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

  // ── Hierarchy fields ──────────────────────────────────────────────────────
  /** Alias of the linked child event. Null for plain text schedule items. */
  childEventAliasName?: string | null;
  /** Resolved display name of the child event. */
  childEventName?: string | null;
  /** Secure temporary photo URL of the child event. */
  childEventPhotoUrl?: string | null;

  // ── Location override ─────────────────────────────────────────────────────
  /** Free-text location label for this specific schedule item. */
  locationName?: string | null;
  /** Full address of the linked child event (resolved server-side). */
  location?: AddressResponseDTO | null;
}

export type VinculationMode = 'OPEN' | 'STAFF_ONLY' | 'MODERATED';

export interface EventParticipant {
  name: string;
  aliasName?: string | null;
  photoUrl?: string | null;
}

export interface EventProfileResponse {
  profile: {
    name: string;
    description: string | null;
    photoUrl: string | null;
  };
  aliasName: string;
  about?: string | null;
  ownerAliasName?: string | null;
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
  followersCount: number;
  isConfirmed: boolean;

  // ── Hierarchy fields ──────────────────────────────────────────────────────
  /** Alias of the parent event. Null for top-level events. */
  parentAliasName?: string | null;
  /** Resolved display name of the parent event. */
  parentName?: string | null;
  /** How this event handles incoming child event link requests. */
  vinculationMode?: VinculationMode;
  /** Whether the parent has approved this event's link. */
  parentApproved?: boolean;

  // ── Featured participants ─────────────────────────────────────────────────
  /** Up to 5 unique participants drawn from schedule items, for avatar circles. */
  featuredParticipants?: ScheduleParticipant[];
  tags?: string[];
}
