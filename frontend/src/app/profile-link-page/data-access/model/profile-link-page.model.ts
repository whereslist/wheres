export type ProfileLinkItemType = 'EXTERNAL_LINK' | 'INTERNAL_ENTITY';

export type ProfileLinkEntityType =
    | 'PERSON'
    | 'SERVICE_PROVIDER'
    | 'PLACE'
    | 'EVENT'
    | 'PRODUCT'
    | 'SERVICE'
    | 'ANNOUNCEMENT'
    | 'ACTIVITY'
    | 'POST'
    | 'COMMUNITY';

export interface ProfileLinkPageItemDto {
    id?: string;
    type: ProfileLinkItemType;
    label: string;
    url?: string | null;
    entityType?: ProfileLinkEntityType | null;
    entityAliasOrSlug?: string | null;
    position?: number | null;
    isActive: boolean;
    destinationPath?: string | null;
}

export interface ProfileLinkPageDto {
    id?: string;
    aliasName: string;
    title?: string | null;
    subtitle?: string | null;
    isPublished: boolean;
    items: ProfileLinkPageItemDto[];
    updatedAt?: string | null;
}

export interface UpsertProfileLinkPageItemRequestDto {
    type: ProfileLinkItemType;
    label: string;
    url?: string | null;
    entityType?: ProfileLinkEntityType | null;
    entityAliasOrSlug?: string | null;
    position?: number | null;
    isActive?: boolean | null;
}

export interface UpsertProfileLinkPageRequestDto {
    title?: string | null;
    subtitle?: string | null;
    isPublished?: boolean | null;
    items: UpsertProfileLinkPageItemRequestDto[];
}
