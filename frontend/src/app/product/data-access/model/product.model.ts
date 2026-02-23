export type ProductCondition = 'NEW' | 'USED';
export type ProductStatus = 'ACTIVE' | 'SOLD' | 'PAUSED';

export interface ProductResponse {
  slug: string;
  ownerAliasName: string;
  showSeller: boolean;
  title: string;
  description: string | null;
  price: number | null;
  currency: string;
  condition: ProductCondition;
  status: ProductStatus;
  locationLabel: string | null;
  contactPhone: string | null;
  contactEmail: string | null;
  photoUrls: string[];
  listedOnProfile: boolean;
  createdAt: string;
}

export interface CreateProductDto {
  ownerAliasName: string;
  title: string;
  description?: string;
  price?: number;
  currency?: string;
  condition: ProductCondition;
  locationLabel?: string;
  contactPhone?: string;
  contactEmail?: string;
  showSeller: boolean;
  listedOnProfile: boolean;
  photoUrls: string[];
}

export interface UpdateProductDto {
  title?: string;
  description?: string;
  price?: number | null;
  currency?: string;
  condition?: ProductCondition;
  locationLabel?: string;
  contactPhone?: string;
  contactEmail?: string;
  showSeller?: boolean;
  listedOnProfile?: boolean;
  photoUrls?: string[];
}
