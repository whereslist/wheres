import { NewAddressDto } from '../../../address/data-access/model/new-address.dto';

export type ProductCondition = 'NEW' | 'USED';
export type ProductStatus = 'ACTIVE' | 'SOLD' | 'PAUSED';
export type ProductType = 'SALE' | 'RENT' | 'OFFER';
export type PriceUnit = 'TOTAL' | 'MONTHLY' | 'DAILY' | 'HOURLY';
export type DeliveryType = 'PICKUP' | 'DELIVERY' | 'BOTH';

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

export type OwnerAliasType = 'PERSON' | 'PLACE' | 'EVENT';

export interface ProductResponse {
  slug: string;
  ownerAliasName: string;
  ownerAliasType: OwnerAliasType;
  showSeller: boolean;
  title: string;
  description: string | null;
  additionalInfo: string | null;
  price: PriceDto | null;
  type: ProductType;
  priceUnit: PriceUnit;
  condition: ProductCondition;
  status: ProductStatus;
  placeAliasName: string | null;
  placeName: string | null;
  addressFormatted: string | null;
  address: AddressResponseDto | null;
  contactPhone: string | null;
  contactEmail: string | null;
  photoUrls: string[];
  listedOnProfile: boolean;
  createdAt: string;
  viewCount: number;
  negotiable: boolean;
  deliveryType?: DeliveryType;
  updatedAt?: string;
}

export interface CreateProductDto {
  title: string;
  description?: string;
  additionalInfo?: string;
  price?: PriceDto;
  type?: ProductType;
  priceUnit?: PriceUnit;
  condition: ProductCondition;
  placeId?: string;
  placeAliasName?: string;
  address?: NewAddressDto;
  contactPhone?: string;
  contactEmail?: string;
  showSeller: boolean;
  listedOnProfile: boolean;
  photoUrls: string[];
  negotiable?: boolean;
  deliveryType?: DeliveryType;
}

export interface UpdateProductDto {
  title?: string;
  description?: string;
  additionalInfo?: string;
  price?: PriceDto | null;
  type?: ProductType;
  priceUnit?: PriceUnit;
  condition?: ProductCondition;
  ownerAliasName?: string;
  placeId?: string;
  placeAliasName?: string;
  address?: NewAddressDto;
  contactPhone?: string;
  contactEmail?: string;
  showSeller?: boolean;
  listedOnProfile?: boolean;
  status?: ProductStatus;
  photoUrls?: string[];
  negotiable?: boolean;
  deliveryType?: DeliveryType;
}
