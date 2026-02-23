import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { TranslateModule } from '@ngx-translate/core';
import { GeneralResponseDto } from '../../data-access/model/general-response.dto';

@Component({
  selector: 'app-product-search-card',
  imports: [CommonModule, CurrencyPipe, TranslateModule],
  templateUrl: './product-search-card.component.html',
  styleUrl: './product-search-card.component.css'
})
export class ProductSearchCardComponent {
  @Input() result!: GeneralResponseDto;
  @Output() cardClick = new EventEmitter<GeneralResponseDto>();

  get isSold(): boolean {
    return this.result?.productStatus === 'SOLD';
  }

  get conditionKey(): string {
    return 'product.condition.' + (this.result?.condition?.toLowerCase() ?? 'used');
  }
}
