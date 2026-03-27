import { AddressResponseDTO } from '../../../place/data-access/place-response';
import { NewAddressDto } from '../../../address/data-access/model/new-address.dto';
import { PriceDto } from '../../../shared/data-access/price.model';
import { ContactInfoDto } from '../../../shared/data-access/contact-info.model';

export interface ServiceProviderProfileResponse {
  aliasName: string;
  name: string;
  description: string | null;
  tags: string[];
  galleryUrls: string[];
  photoUrl: string | null;
  contactInfo: ContactInfoDto | null;
  address: AddressResponseDTO | null;
  about: string | null;
  availabilityNote: string | null;
  responseTimeNote: string | null;
  categoryName: string | null;
  experienceYears: number | null;
  languages: string[];
  socialLinks: Record<string, string>;
  verified: boolean;
  reviewSummary: {
    reviewsQuantity: number;
    score: number | null;
    recommendationPercentage: number | null;
  } | null;
  isFollowing: boolean;
  isFavorite: boolean;
  followersCount: number;
  createdAt: string;
  startingPrice?: PriceDto | null;
}


export interface CreateServiceProviderDto {
  name: string;
  description?: string;
  categoryId: string;
  tags?: string[];
  photoUrl?: string;
  contactInfo?: ContactInfoDto;
  address: NewAddressDto;
  startingPrice?: PriceDto;
}


export interface UpdateServiceProviderDto {
  name?: string;
  description?: string;
  about?: string;
  tags?: string[];
  photoUrl?: string;
  contactInfo?: ContactInfoDto;
  address?: any;
  galleryUrls?: string[];
  categoryId?: string;
  experienceYears?: number;
  languages?: string[];
  availabilityNote?: string;
  responseTimeNote?: string;
  startingPrice?: PriceDto;
}
