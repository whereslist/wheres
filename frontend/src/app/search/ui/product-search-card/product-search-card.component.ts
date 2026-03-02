import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { GeneralResponseDto, ProductSearchResultDto } from '../../data-access/model/general-response.dto';
import { SearchCardBaseComponent } from '../search-card-base/search-card-base.component';

@Component({
  selector: 'app-product-search-card',
  imports: [
    CommonModule,
    CurrencyPipe,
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

  get conditionKey(): string {
    return 'product.condition.' + (this.condition?.toLowerCase() ?? 'used');
  }

  onCardClick(result: GeneralResponseDto): void {
    this.cardClick.emit(result);
  }

  onPreviewClick(result: GeneralResponseDto): void {
    this.previewClick.emit(result);
  }
}
