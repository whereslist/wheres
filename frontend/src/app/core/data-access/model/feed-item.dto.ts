export interface FeedItemDto {
  slug: string;
  type: 'PRODUCT' | 'SERVICE' | 'EVENT';
  title: string;
  subtitle: string | null;
  thumbnailUrl: string | null;
  ownerAliasName: string;
  ownerPhotoUrl: string | null;
  createdAt: string;
  price: number | null;
  currency: string | null;
}
