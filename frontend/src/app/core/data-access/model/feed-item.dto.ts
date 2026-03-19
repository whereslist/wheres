export interface FeedItemDto {
  slug: string;
  type: 'PRODUCT' | 'SERVICE' | 'EVENT' | 'PLACE' | 'REVIEW' | 'AGENDA_ITEM' | 'ANNOUNCEMENT' | 'COMMUNITY_ALERT' | 'POST';
  title: string;
  subtitle: string | null;
  thumbnailUrl: string | null;
  ownerAliasName: string;
  ownerPhotoUrl: string | null;
  createdAt: string;
  price: number | null;
  currency: string | null;
  rating: number | null;
  reviewedEntityType: string | null;
  scheduledDate: string | null;
  // Community evidence fields
  followerCount: number | null;
  recentEngagement: number | null;
  isLive: boolean | null;
  evidenceTag: string | null;
  evidenceDetail: string | null;
}

/** Response from /auth/feed/community/sections */
export interface CommunitySectionsDto {
  hero: FeedItemDto | null;
  sections: CommunitySectionDto[];
}

export interface CommunitySectionDto {
  key: string;
  items: FeedItemDto[];
}
