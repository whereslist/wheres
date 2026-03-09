import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule, CurrencyPipe, DecimalPipe } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { GeneralResponseDto, ProductSearchResultDto } from '../../data-access/model/general-response.dto';
import { SearchCardBaseComponent } from '../search-card-base/search-card-base.component';

@Component({
  selector: 'app-product-search-card',
  imports: [
    CommonModule,
    CurrencyPipe,
    DecimalPipe,
    TranslateModule,
    MatIconModule,
    SearchCardBaseComponent
  ],
  templateUrl: './product-search-card.component.html',
  styleUrl: './product-search-card.component.css'
})
export class ProductSearchCardComponent {
  @Input() result!: ProductSearchResultDto | GeneralResponseDto;
  @Input() compact = false;
  @Input() showPreview = true;
  @Input() showEntityBadge = false;

  @Output() cardClick = new EventEmitter<GeneralResponseDto>();
  @Output() previewClick = new EventEmitter<GeneralResponseDto>();

  productColor = '#f57c00';

  get price(): number | undefined {
    return (this.result as GeneralResponseDto)?.price;
  }

  get currency(): string {
    return (this.result as GeneralResponseDto)?.currency || 'USD';
  }

  get condition(): string | undefined {
    return (this.result as GeneralResponseDto)?.condition;
  }

  get isSold(): boolean {
    return (this.result as GeneralResponseDto)?.productStatus === 'SOLD';
  }

  get isPaused(): boolean {
    return (this.result as GeneralResponseDto)?.productStatus === 'PAUSED';
  }

  get productCategory(): string | undefined {
    return (this.result as any)?.productCategory;
  }

  get productType(): string | undefined {
    return (this.result as any)?.productType;
  }

  get productPriceUnit(): string | undefined {
    return (this.result as any)?.productPriceUnit;
  }

  get bedrooms(): number | undefined {
    return (this.result as any)?.bedrooms;
  }

  get bathrooms(): number | undefined {
    return (this.result as any)?.bathrooms;
  }

  get areaM2(): number | undefined {
    return (this.result as any)?.areaM2;
  }

  get parkingSpots(): number | undefined {
    return (this.result as any)?.parkingSpots;
  }

  get vehicleYear(): number | undefined {
    return (this.result as any)?.vehicleYear;
  }

  get mileageKm(): number | undefined {
    return (this.result as any)?.mileageKm;
  }

  get isRealEstate(): boolean {
    return this.productCategory === 'REAL_ESTATE';
  }

  get isVehicle(): boolean {
    return this.productCategory === 'VEHICLES';
  }

  get showCondition(): boolean {
    return !!this.condition && !this.isRealEstate;
  }

  get conditionKey(): string {
    return 'product.condition.' + (this.condition?.toLowerCase() ?? 'used');
  }

  get productTypeKey(): string {
    return 'product.type.' + (this.productType?.toLowerCase() ?? 'sale');
  }

  get categoryKey(): string {
    const map: Record<string, string> = {
      'GENERAL': 'general',
      'ELECTRONICS': 'electronics',
      'VEHICLES': 'vehicles',
      'REAL_ESTATE': 'realEstate',
      'CLOTHING': 'clothing',
      'FURNITURE': 'furniture',
      'SPORTS': 'sports',
      'BOOKS_MEDIA': 'booksMedia',
      'TOOLS': 'tools',
      'FOOD': 'food'
    };
    return 'product.category.' + (map[this.productCategory ?? ''] ?? 'general');
  }

  get priceUnitSuffix(): string {
    switch (this.productPriceUnit) {
      case 'MONTHLY': return '/month';
      case 'DAILY': return '/day';
      case 'HOURLY': return '/hr';
      default: return '';
    }
  }

  get address(): string | undefined {
    return (this.result as GeneralResponseDto)?.address;
  }

  get showTypeBadge(): boolean {
    return !!this.productType && this.productType !== 'SALE';
  }

  onCardClick(result: GeneralResponseDto): void {
    this.cardClick.emit(result);
  }

  onPreviewClick(result: GeneralResponseDto): void {
    this.previewClick.emit(result);
  }
}
