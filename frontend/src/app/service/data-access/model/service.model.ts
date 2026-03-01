import { NewAddressDto } from '../../../address/data-access/model/new-address.dto';

export type ServiceStatus = 'ACTIVE' | 'PAUSED';
export type ServicePriceUnit = 'TOTAL' | 'HOURLY' | 'DAILY' | 'MONTHLY' | 'PER_SESSION';
export type OwnerAliasType = 'PERSON' | 'PLACE' | 'EVENT';
export type ServiceMode = 'REMOTE' | 'ON_SITE' | 'BOTH';

export interface PriceDto {
  price: number;
  currency: string;
}

export interface AddressResponseDto {
  id: number;
  formattedAddress: string | null;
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
  showProvider: boolean;
  title: string;
  description: string | null;
  additionalInfo: string | null;
  price: PriceDto | null;
  priceUnit: ServicePriceUnit;
  status: ServiceStatus;
  mode: string;
  placeAliasName: string | null;
  placeName: string | null;
  addressFormatted: string | null;
  address: AddressResponseDto | null;
  contactPhone: string | null;
  contactEmail: string | null;
  photoUrls: string[];
  listedOnProfile: boolean;
  createdAt: string;
  updatedAt?: string;
  experienceYears?: number;
  sessionDurationMinutes?: number;
  negotiable: boolean;
}

export interface CreateServiceDto {
  title: string;
  description?: string;
  additionalInfo?: string;
  price?: PriceDto;
  priceUnit?: ServicePriceUnit;
  mode: ServiceMode;
  ownerAliasName?: string;
  placeId?: string;
  placeAliasName?: string;
  address?: NewAddressDto;
  contactPhone?: string;
  contactEmail?: string;
  showProvider: boolean;
  listedOnProfile: boolean;
  photoUrls: string[];
  negotiable?: boolean;
  experienceYears?: number;
  sessionDurationMinutes?: number;
}

export interface UpdateServiceDto {
  title?: string;
  description?: string;
  additionalInfo?: string;
  price?: PriceDto | null;
  priceUnit?: ServicePriceUnit;
  mode?: ServiceMode;
  status?: ServiceStatus;
  ownerAliasName?: string;
  placeId?: string;
  placeAliasName?: string;
  address?: NewAddressDto;
  contactPhone?: string;
  contactEmail?: string;
  showProvider?: boolean;
  listedOnProfile?: boolean;
  photoUrls?: string[];
  experienceYears?: number;
  sessionDurationMinutes?: number;
  negotiable?: boolean;
}
