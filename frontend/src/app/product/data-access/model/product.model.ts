export type ProductCondition = 'NEW' | 'USED';
export type ProductStatus = 'ACTIVE' | 'SOLD' | 'PAUSED';

export interface PriceDto {
  price: number;
  currency: string;
}

export interface ProductResponse {
  slug: string;
  ownerAliasName: string;
  showSeller: boolean;
  title: string;
  description: string | null;
  price: PriceDto | null;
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
  price?: PriceDto;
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
  price?: PriceDto | null;
  condition?: ProductCondition;
  locationLabel?: string;
  contactPhone?: string;
  contactEmail?: string;
  showSeller?: boolean;
  listedOnProfile?: boolean;
  photoUrls?: string[];
}
