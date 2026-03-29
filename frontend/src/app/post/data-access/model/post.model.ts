import { NewAddressDto } from '../../../address/data-access/model/new-address.dto';

export type AudienceType = 'NEIGHBORHOOD' | 'FOLLOWERS';
export type PostStatus = 'ACTIVE' | 'DELETED';
export type OwnerAliasType = 'PERSON' | 'PLACE' | 'EVENT' | 'SERVICE_PROVIDER' | 'COMMUNITY';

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

export interface PostResponse {
    slug: string;
    ownerAliasName: string;
    ownerAliasType: OwnerAliasType;
    ownerPhotoUrl: string | null;
    content: string;
    audienceType: AudienceType;
    status: PostStatus;
    placeAliasName: string | null;
    placeName: string | null;
    addressFormatted: string | null;
    address: AddressResponseDto | null;
    photoUrls: string[];
    mentionedAliasNames: string[];
    viewCount: number;
    commentCount: number;
    reactionCount: number;
    likedByMe: boolean;
    createdAt: string;
    updatedAt: string | null;
}

export interface PostSummary {
    slug: string;
    ownerAliasName: string;
    ownerPhotoUrl: string | null;
    contentPreview: string;
    photoUrl: string | null;
    audienceType: AudienceType;
    commentCount: number;
    reactionCount: number;
    createdAt: string;
}

export interface CreatePostDto {
    content: string;
    audienceType?: AudienceType;
    placeId?: string;
    placeAliasName?: string;
    address?: NewAddressDto;
    photoUrls?: string[];
    mentionedAliasNames?: string[];
}

export interface UpdatePostDto {
    content?: string;
    audienceType?: AudienceType;
    placeId?: string;
    placeAliasName?: string;
    address?: NewAddressDto;
    photoUrls?: string[];
    mentionedAliasNames?: string[];
}

export interface CommentResponse {
    id: string;
    ownerAliasName: string;
    ownerAliasType: OwnerAliasType;
    ownerPhotoUrl: string | null;
    content: string;
    createdAt: string;
}

export interface CreateCommentDto {
    content: string;
}
