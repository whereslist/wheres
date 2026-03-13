import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { TranslateModule } from '@ngx-translate/core';
import { GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { SearchCardBaseComponent } from '../search-card-base/search-card-base.component';

@Component({
  selector: 'app-service-provider-search-card',
  imports: [
    CommonModule,
    CurrencyPipe,
    TranslateModule,
    MatIconModule,
    SearchCardBaseComponent
  ],
  templateUrl: './service-provider-search-card.component.html',
  styleUrl: './service-provider-search-card.component.css'
})
export class ServiceProviderSearchCardComponent {
  @Input() result!: GeneralResponseDto;
  @Input() compact = false;
  @Input() showPreview = true;
  @Input() showEntityBadge = false;

  @Output() cardClick = new EventEmitter<GeneralResponseDto>();

  providerColor = '#2a9d8f';

  get category(): string | undefined {
    return this.result?.category;
  }

  get rating(): number | undefined {
    return this.result?.rating;
  }

  get startingPrice(): number | undefined {
    return this.result?.price;
  }

  get currency(): string {
    return this.result?.currency || 'BRL';
  }

  get reviewsCount(): number | undefined {
    return this.result?.reviewsCount;
  }

  get tags(): string[] | undefined {
    return this.result?.tags;
  }

  get availabilityNote(): string | undefined {
    return this.result?.availabilityNote;
  }

  onCardClick(result: GeneralResponseDto): void {
    this.cardClick.emit(result);
  }
}
