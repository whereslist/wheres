import { NewAddressDto } from '../../../address/data-access/model/new-address.dto';
import { ContactInfoDto } from '../../../shared/data-access/contact-info.model';

export type AnnouncementType = 'LOOKING_FOR' | 'OFFERING' | 'LOST_AND_FOUND' | 'NEIGHBORHOOD';
export type AnnouncementStatus = 'ACTIVE' | 'RESOLVED' | 'EXPIRED';
export type OwnerAliasType = 'PERSON' | 'PLACE' | 'EVENT' | 'COMMUNITY';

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

export interface AnnouncementResponse {
    slug: string;
    ownerAliasName: string;
    ownerAliasType: OwnerAliasType;
    ownerPhotoUrl: string | null;
    showAuthor: boolean;
    title: string;
    description: string | null;
    announcementType: AnnouncementType;
    status: AnnouncementStatus;
    placeAliasName: string | null;
    placeName: string | null;
    addressFormatted: string | null;
    address: AddressResponseDto | null;
    contactInfo: ContactInfoDto | null;
    photoUrls: string[];
    listedOnProfile: boolean;
    expiresAt: string | null;
    createdAt: string;
    updatedAt: string | null;
    viewCount: number;
    neededFrom?: string | null;
    neededUntil?: string | null;
}

export interface AnnouncementSummary {
    slug: string;
    title: string;
    photoUrl: string | null;
    announcementType: AnnouncementType;
    status: AnnouncementStatus;
    addressFormatted: string | null;
    createdAt: string | null;
    neededFrom?: string | null;
    neededUntil?: string | null;
}

export type AnnouncementCardData = AnnouncementResponse | AnnouncementSummary;

export interface CreateAnnouncementDto {
    title: string;
    description?: string;
    announcementType: AnnouncementType;
    ownerAliasName?: string;
    placeId?: string;
    placeAliasName?: string;
    address?: NewAddressDto;
    contactInfo?: ContactInfoDto;
    showAuthor: boolean;
    listedOnProfile: boolean;
    expiresAt?: string;
    photoUrls: string[];
    neededFrom?: string;
    neededUntil?: string;
}

export interface UpdateAnnouncementDto {
    title?: string;
    description?: string;
    announcementType?: AnnouncementType;
    ownerAliasName?: string;
    placeId?: string;
    placeAliasName?: string;
    address?: NewAddressDto;
    contactInfo?: ContactInfoDto;
    showAuthor?: boolean;
    listedOnProfile?: boolean;
    expiresAt?: string;
    photoUrls?: string[];
    neededFrom?: string;
    neededUntil?: string;
}
