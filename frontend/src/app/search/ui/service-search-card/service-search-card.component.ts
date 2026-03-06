import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { GeneralResponseDto, ServiceSearchResultDto } from '../../data-access/model/general-response.dto';
import { SearchCardBaseComponent } from '../search-card-base/search-card-base.component';

@Component({
  selector: 'app-service-search-card',
  imports: [
    CommonModule,
    CurrencyPipe,
    TranslateModule,
    MatIconModule,
    SearchCardBaseComponent
  ],
  templateUrl: './service-search-card.component.html',
  styleUrl: './service-search-card.component.css'
})
export class ServiceSearchCardComponent {
  @Input() result!: ServiceSearchResultDto | GeneralResponseDto;
  @Input() compact = false;
  @Input() showPreview = true;
  @Input() showEntityBadge = false;

  @Output() cardClick = new EventEmitter<GeneralResponseDto>();
  @Output() previewClick = new EventEmitter<GeneralResponseDto>();

  serviceColor = '#4a90e2';

  get price(): number | undefined {
    return (this.result as GeneralResponseDto)?.price;
  }

  get currency(): string {
    return (this.result as GeneralResponseDto)?.currency || 'USD';
  }

  get priceUnit(): string | undefined {
    return (this.result as GeneralResponseDto)?.priceUnit;
  }

  get isPaused(): boolean {
    return (this.result as GeneralResponseDto)?.serviceStatus === 'PAUSED';
  }

  get serviceMode(): string | undefined {
    return (this.result as GeneralResponseDto)?.serviceMode;
  }

  get priceUnitKey(): string {
    return 'service.priceUnit.' + (this.priceUnit?.toLowerCase().replace('_', '') ?? 'total');
  }

  get rating(): number | undefined {
    return (this.result as GeneralResponseDto)?.rating;
  }

  onCardClick(result: GeneralResponseDto): void {
    this.cardClick.emit(result);
  }

  onPreviewClick(result: GeneralResponseDto): void {
    this.previewClick.emit(result);
  }
}
