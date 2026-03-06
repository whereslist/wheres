import { PriceRange } from "./price-range.enum";
import { PriceDto } from "./price.dto";

/**
 * Data Transfer Object representing a review response.
 */
export interface ReviewResponseDto {
  id: string;
  rating: number;
  recommends: boolean | null;
  priceRange: PriceRange;
  averageSpent: PriceDto | null;
  commentary: string;
  createdAt: string;
  updatedAt: string;
  reviewer: {
    name: string;
    aliasName: string;
    avatarUrl: string | null;
  };
}
