import { NewAddressDto } from '../../../address/data-access/model/new-address.dto';
import { ContactInfoDto } from '../../../shared/data-access/contact-info.model';

export type ProductCondition = 'NEW' | 'USED';
export type ProductStatus = 'ACTIVE' | 'SOLD' | 'PAUSED';
export type ProductType = 'SALE' | 'RENT' | 'OFFER';
export type PriceUnit = 'TOTAL' | 'MONTHLY' | 'DAILY' | 'HOURLY';
export type DeliveryType = 'PICKUP' | 'DELIVERY' | 'BOTH';
export type ProductCategory = 'GENERAL' | 'ELECTRONICS' | 'VEHICLES' | 'REAL_ESTATE' | 'CLOTHING' | 'FURNITURE' | 'SPORTS' | 'BOOKS_MEDIA' | 'TOOLS' | 'FOOD';
export type Furnished = 'FURNISHED' | 'UNFURNISHED' | 'SEMI_FURNISHED';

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

export type OwnerAliasType = 'PERSON' | 'PLACE' | 'EVENT' | 'COMMUNITY';

export interface ProductResponse {
  slug: string;
  ownerAliasName: string;
  ownerAliasType: OwnerAliasType;
  ownerPhotoUrl: string | null;
  showSeller: boolean;
  title: string;
  description: string | null;
  additionalInfo: string | null;
  price: PriceDto | null;
  type: ProductType;
  priceUnit: PriceUnit;
  category?: ProductCategory;
  condition: ProductCondition | null;
  status: ProductStatus;
  placeAliasName: string | null;
  placeName: string | null;
  addressFormatted: string | null;
  address: AddressResponseDto | null;
  contactInfo: ContactInfoDto | null;
  photoUrls: string[];
  listedOnProfile: boolean;
  createdAt: string;
  viewCount: number;
  negotiable: boolean;
  deliveryType?: DeliveryType;
  updatedAt?: string;
  bedrooms?: number;
  areaM2?: number;
  vehicleYear?: number;
  mileageKm?: number;
  bathrooms?: number;
  petFriendly?: boolean;
  furnished?: Furnished;
  parkingSpots?: number;
}

export interface ProductSummary {
  slug: string;
  title: string;
  photoUrl: string | null;
  price: PriceDto | null;
  priceUnit: PriceUnit;
  type: ProductType;
  condition: ProductCondition | null;
  status: ProductStatus;
  category?: ProductCategory;
  addressFormatted: string | null;
  deliveryType?: DeliveryType;
  negotiable: boolean;
  bedrooms?: number;
  bathrooms?: number;
  areaM2?: number;
  parkingSpots?: number;
  vehicleYear?: number;
  mileageKm?: number;
}

export type ProductCardData = ProductResponse | ProductSummary;

export interface CreateProductDto {
  title: string;
  description?: string;
  additionalInfo?: string;
  price?: PriceDto;
  type?: ProductType;
  priceUnit?: PriceUnit;
  category?: ProductCategory;
  condition?: ProductCondition;
  placeId?: string;
  placeAliasName?: string;
  address?: NewAddressDto;
  contactInfo?: ContactInfoDto;
  showSeller: boolean;
  listedOnProfile: boolean;
  photoUrls: string[];
  negotiable?: boolean;
  deliveryType?: DeliveryType;
  bedrooms?: number;
  areaM2?: number;
  vehicleYear?: number;
  mileageKm?: number;
  bathrooms?: number;
  petFriendly?: boolean;
  furnished?: Furnished;
  parkingSpots?: number;
}

export interface UpdateProductDto {
  title?: string;
  description?: string;
  additionalInfo?: string;
  price?: PriceDto | null;
  type?: ProductType;
  priceUnit?: PriceUnit;
  category?: ProductCategory;
  condition?: ProductCondition;
  ownerAliasName?: string;
  placeId?: string;
  placeAliasName?: string;
  address?: NewAddressDto;
  contactInfo?: ContactInfoDto;
  showSeller?: boolean;
  listedOnProfile?: boolean;
  status?: ProductStatus;
  photoUrls?: string[];
  negotiable?: boolean;
  deliveryType?: DeliveryType;
  bedrooms?: number;
  areaM2?: number;
  vehicleYear?: number;
  mileageKm?: number;
  bathrooms?: number;
  petFriendly?: boolean;
  furnished?: Furnished;
  parkingSpots?: number;
}
