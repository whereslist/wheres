import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { PlaceSearchResultDto, GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { SearchCardBaseComponent } from '../search-card-base/search-card-base.component';
import { TranslateModule, TranslateService } from "@ngx-translate/core";

/**
 * Place-specific search card with warm, location-focused aesthetic.
 * Uses orange/amber color scheme for places (Airbnb-inspired).
 */
@Component({
  selector: 'app-place-search-card',
  imports: [
    CommonModule,
    TranslateModule,
    MatIconModule,
    SearchCardBaseComponent
  ],
  templateUrl: './place-search-card.component.html',
  styleUrl: './place-search-card.component.css'
})
export class PlaceSearchCardComponent {
  @Input() result!: PlaceSearchResultDto | GeneralResponseDto;
  @Input() compact = false;
  @Input() showPreview = true;
  @Input() showEntityBadge = false;

  @Output() cardClick = new EventEmitter<GeneralResponseDto>();
  @Output() previewClick = new EventEmitter<GeneralResponseDto>();

  private translate = inject(TranslateService);

  // Laranja Wheres para lugares
  placeColor = '#f99c57';

  /**
   * Gets the category from result, supporting both PlaceSearchResultDto and GeneralResponseDto.
   * GeneralResponseDto now includes optional category field from backend.
   */
  get category(): string | undefined {
    return (this.result as GeneralResponseDto)?.category;
  }

  /**
   * Gets the address from result, supporting both PlaceSearchResultDto and GeneralResponseDto.
   * GeneralResponseDto now includes optional address field from backend.
   */
  get address(): string | undefined {
    return (this.result as GeneralResponseDto)?.address;
  }

  /**
   * Gets the rating from PlaceSearchResultDto.
   */
  get rating(): number | undefined {
    return (this.result as PlaceSearchResultDto)?.rating;
  }

  /**
   * Gets the review count from PlaceSearchResultDto.
   */
  get reviewCount(): number | undefined {
    return (this.result as PlaceSearchResultDto)?.reviewCount;
  }

  get priceRange(): string | undefined {
    return (this.result as GeneralResponseDto)?.priceRange;
  }

  /**
   * Gets the isOpen status from PlaceSearchResultDto.
   */
  get isOpen(): boolean | undefined {
    return (this.result as PlaceSearchResultDto)?.isOpen;
  }

  get placeTypeHint(): string | null {
    const r = this.result as GeneralResponseDto;
    if (!r) return null;
    const hints: string[] = [];
    if (r.isNature) hints.push(this.translate.instant('profile.header.nature'));
    if (r.isPublicSpace) hints.push(this.translate.instant('profile.header.publicSpace'));
    if (r.isMobile) hints.push(this.translate.instant('profile.header.mobile'));
    return hints.length > 0 ? hints.join(' · ') : null;
  }

  get tags(): string[] | undefined {
    return (this.result as GeneralResponseDto)?.tags;
  }

  private isPlaceResult(result: GeneralResponseDto): result is PlaceSearchResultDto {
    // Backend returns 'places' (index name), frontend uses 'place'
    return result && (result.type === 'place' || result.type === 'places');
  }

  onCardClick(result: GeneralResponseDto): void {
    this.cardClick.emit(result);
  }

  onPreviewClick(result: GeneralResponseDto): void {
    this.previewClick.emit(result);
  }

  getRatingStars(): number[] {
    const ratingValue = this.rating || 0;
    return Array(5).fill(0).map((_, i) => i < Math.floor(ratingValue) ? 1 : 0);
  }

  getFormattedRating(): string {
    const ratingValue = this.rating;
    return ratingValue ? ratingValue.toFixed(1) : '';
  }

  getPriceRangeSymbol(): string {
    switch (this.priceRange) {
      case 'CHEAP': return '$';
      case 'ECONOMICAL': return '$$';
      case 'MODERATE': return '$$$';
      case 'ELEVATED': return '$$$$';
      case 'EXPENSIVE': return '$$$$$';
      default: return '';
    }
  }
}
