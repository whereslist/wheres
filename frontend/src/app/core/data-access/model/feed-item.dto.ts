export interface FeedItemDto {
  slug: string;
  type: 'PRODUCT' | 'SERVICE' | 'EVENT' | 'REVIEW' | 'AGENDA_ITEM';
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
}
