export interface FeedItemDto {
  slug: string;
  type: 'PRODUCT' | 'SERVICE' | 'EVENT' | 'PLACE' | 'REVIEW' | 'AGENDA_ITEM' | 'ANNOUNCEMENT' | 'NEIGHBORHOOD_ALERT' | 'POST' | 'ACTIVITY';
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
  // Neighborhood evidence fields
  followerCount: number | null;
  recentEngagement: number | null;
  isLive: boolean | null;
  evidenceTag: string | null;
  evidenceDetail: string | null;
}

/** Response from /auth/feed/neighborhood/sections */
export interface NeighborhoodSectionsDto {
  hero: FeedItemDto | null;
  sections: NeighborhoodSectionDto[];
}

export interface NeighborhoodSectionDto {
  key: string;
  items: FeedItemDto[];
}

/** Response from /auth/feed/discover */
export interface DiscoveryFeedDto {
  sections: DiscoverySectionDto[];
}

export interface DiscoverySectionDto {
  key: string;
  items: FeedItemDto[];
}
