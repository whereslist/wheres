import { NewAddressDto } from '../../../address/data-access/model/new-address.dto';
import { ContactInfoDto } from '../../../shared/data-access/contact-info.model';

export type ServiceStatus = 'ACTIVE' | 'PAUSED';
export type ServicePriceUnit = 'TOTAL' | 'HOURLY' | 'DAILY' | 'MONTHLY' | 'PER_SESSION';
export type OwnerAliasType = 'PERSON' | 'PLACE' | 'EVENT' | 'SERVICE_PROVIDER' | 'COMMUNITY';
export type ServiceMode = 'REMOTE' | 'ON_SITE' | 'BOTH';

export interface ReviewSummaryDto {
  reviewsQuantity: number;
  score: number | null;
  recommendationPercentage: number | null;
  averageSpent: { price: number; currency: string } | null;
  priceRange: string | null;
  priceRangeLabel: string | null;
  ratingBreakdown?: Record<string, number>;
  priceRangeBreakdown?: Record<string, number>;
}

export interface PriceDto {
  price: number;
  currency: string;
}

export interface AddressResponseDto {
  id: number;
  formattedAddress: string | null;
  displayAddress?: string | null;
  latitude: number | null;
  longitude: number | null;
  number: string | null;
  unitNumber: string | null;
  country: { countryCode: string; countryCodeAlpha2: string; name: string } | null;
  region: { regionShortCode: string; name: string } | null;
}

export interface ServiceResponse {
  slug: string;
  ownerAliasName: string;
  ownerAliasType: OwnerAliasType;
  ownerPhotoUrl: string | null;
  showProvider: boolean;
  title: string;
  description: string | null;
  additionalInfo: string | null;
  price: PriceDto | null;
  priceUnit: ServicePriceUnit;
  status: ServiceStatus;
  mode: string;
  categoryId?: string;
  categoryName?: string;
  placeAliasName: string | null;
  placeName: string | null;
  addressFormatted: string | null;
  address: AddressResponseDto | null;
  contactInfo: ContactInfoDto | null;
  photoUrls: string[];
  listedOnProfile: boolean;
  createdAt: string;
  updatedAt?: string;
  experienceYears?: number;
  sessionDurationMinutes?: number;
  negotiable: boolean;
  availabilityNote?: string | null;
  availabilityRules?: AvailabilityRuleDto[];
  reviewSummary?: ReviewSummaryDto;
}

export interface ServiceSummary {
  slug: string;
  title: string;
  photoUrl: string | null;
  price: PriceDto | null;
  priceUnit: ServicePriceUnit;
  mode: string;
  status: ServiceStatus;
  addressFormatted: string | null;
  experienceYears?: number;
  availabilityNote?: string | null;
  availabilityRules?: AvailabilityRuleDto[];
  reviewScore?: number | null;
  reviewCount?: number;
}

export type ServiceCardData = ServiceResponse | ServiceSummary;

export interface AvailabilityRuleDto {
  id?: string;
  dayOfWeek: string;
  startTime: string;
  endTime: string;
}

export interface CreateServiceDto {
  title: string;
  description?: string;
  additionalInfo?: string;
  price?: PriceDto;
  priceUnit?: ServicePriceUnit;
  mode: ServiceMode;
  categoryId?: string;
  ownerAliasName?: string;
  placeId?: string;
  placeAliasName?: string;
  address?: NewAddressDto;
  contactInfo?: ContactInfoDto;
  showProvider: boolean;
  listedOnProfile: boolean;
  photoUrls: string[];
  negotiable?: boolean;
  experienceYears?: number;
  sessionDurationMinutes?: number;
  availabilityNote?: string;
  availabilityRules?: AvailabilityRuleDto[];
}

export interface UpdateServiceDto {
  title?: string;
  description?: string;
  additionalInfo?: string;
  price?: PriceDto | null;
  priceUnit?: ServicePriceUnit;
  mode?: ServiceMode;
  status?: ServiceStatus;
  categoryId?: string;
  ownerAliasName?: string;
  placeId?: string;
  placeAliasName?: string;
  address?: NewAddressDto;
  contactInfo?: ContactInfoDto;
  showProvider?: boolean;
  listedOnProfile?: boolean;
  photoUrls?: string[];
  experienceYears?: number;
  sessionDurationMinutes?: number;
  negotiable?: boolean;
  availabilityNote?: string;
  availabilityRules?: AvailabilityRuleDto[];
}
