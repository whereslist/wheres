export type ActivityStatus = 'ACTIVE' | 'PAUSED' | 'CANCELLED';
export type SkillLevel = 'ALL' | 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED';
export type RecurrenceType = 'WEEKLY' | 'BIWEEKLY' | 'MONTHLY_FIRST' | 'MONTHLY_LAST';
export type OwnerAliasType = 'PERSON' | 'PLACE' | 'EVENT' | 'SERVICE_PROVIDER' | 'COMMUNITY';

export interface ActivitySchedule {
  dayOfWeek: number; // 1=Sun..7=Sat (Wheres convention)
  startTime: string; // HH:mm
  endTime: string | null;
  recurrenceType: RecurrenceType;
}

export interface ActivityAddressResponse {
  id: number;
  formattedAddress: string;
  displayAddress?: string;
  latitude: number;
  longitude: number;
  number: string | null;
  unitNumber: string | null;
  country: { countryCode: string; countryCodeAlpha2: string; name: string } | null;
  region: { regionShortCode: string; name: string } | null;
}

export interface ActivityResponse {
  slug: string;
  ownerAliasName: string;
  ownerAliasType: OwnerAliasType;
  ownerPhotoUrl: string | null;
  title: string;
  description: string | null;
  placeAliasName: string | null;
  placeName: string | null;
  addressFormatted: string | null;
  address: ActivityAddressResponse | null;
  categoryName: string | null;
  schedules: ActivitySchedule[];
  free: boolean;
  price: number | null;
  currency: string | null;
  skillLevel: SkillLevel;
  capacity: number | null;
  status: ActivityStatus;
  photoUrls: string[];
  tags: string[];
  participantCount: number;
  nextOccurrence: string | null;
  happeningNow: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface NewAddressDto {
  countryCode: string;
  latitude: number;
  longitude: number;
  formattedAddress: string;
  displayAddress?: string;
  regionCode?: string;
  streetName?: string;
  number?: string;
}

export interface CreateActivityDto {
  title: string;
  description?: string;
  ownerAliasName?: string;
  placeAliasName?: string;
  address?: NewAddressDto;
  categoryId?: string;
  schedules: ActivitySchedule[];
  free: boolean;
  price?: number;
  currency?: string;
  capacity?: number;
  tags?: string[];
}

export interface UpdateActivityDto {
  title?: string;
  description?: string;
  ownerAliasName?: string;
  placeAliasName?: string;
  address?: NewAddressDto;
  categoryId?: string;
  schedules?: ActivitySchedule[];
  free?: boolean;
  price?: number;
  currency?: string;
  skillLevel?: SkillLevel;
  capacity?: number;
  tags?: string[];
  status?: ActivityStatus;
}

export interface ActivitySummary {
  slug: string;
  title: string;
  ownerAliasName: string;
  placeAliasName: string | null;
  placeName: string | null;
  addressFormatted: string | null;
  free: boolean;
  price: number | null;
  currency: string | null;
  photoUrl: string | null;
  participantCount: number;
  nextOccurrence: string | null;
  happeningNow: boolean;
  schedules: ActivitySchedule[];
}
