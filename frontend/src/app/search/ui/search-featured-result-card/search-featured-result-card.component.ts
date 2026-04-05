import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import { TranslateService } from '@ngx-translate/core';
import { getEntityColor, getEntityGradient } from '../../../shared/util/entity-style.util';

/**
 * Featured/hero search result card for the primary result.
 * Neighborhood-forward design: no CTA buttons, social signals, warm palette.
 */
@Component({
  selector: 'app-search-featured-result-card',
  imports: [
    CommonModule,
    AvatarComponent
  ],
  templateUrl: './search-featured-result-card.component.html',
  styleUrl: './search-featured-result-card.component.css'
})
export class SearchFeaturedResultCardComponent {

  @Input() result!: GeneralResponseDto | undefined;
  @Output() cardClick = new EventEmitter<GeneralResponseDto>();

  protected translate = inject(TranslateService);

  onClick(): void {
    if (this.result) {
      this.cardClick.emit(this.result);
    }
  }

  hasAliasName(): boolean {
    return !!this.result?.aliasName;
  }

  getEntityColor(): string {
    return getEntityColor(this.result?.type);
  }

  getPlaceholderGradient(): string {
    return getEntityGradient(this.result?.type);
  }

  getEntityLabel(): string {
    const type = this.result?.type?.toLowerCase();
    const normalizedMap: Record<string, string> = {
      places: 'place',
      events: 'event',
      activities: 'activity',
      persons: 'person',
      products: 'product',
      services: 'service',
      announcements: 'announcement',
      service_providers: 'service_provider'
    };
    const normalized = type ? (normalizedMap[type] || type) : '';
    if (!normalized) return '';
    return this.translate.instant('search.card.type.' + normalized);
  }

  getContextLine(): string {
    const r = this.result;
    if (!r) return '';
    const type = r.type?.toLowerCase();

    if (type === 'place' || type === 'places') {
      const parts: string[] = [];
      if (r.isOpen !== undefined) {
        parts.push(r.isOpen
          ? this.translate.instant('search.card.open')
          : this.translate.instant('search.card.closed'));
      }
      if (r.rating) {
        parts.push(`★ ${r.rating.toFixed(1)}`);
      }
      return parts.join(' · ');
    }

    if (type === 'event' || type === 'events') {
      if (r.isHappening) {
        return this.translate.instant('profile.header.happeningNow');
      }
      if (r.startDate) {
        return this.formatDate(r.startDate);
      }
    }

    if (type === 'person' || type === 'persons') {
      if (r.followerCount) {
        return `${r.followerCount} ${this.translate.instant('search.card.followers')}`;
      }
    }

    if (type === 'service' || type === 'services') {
      if (r.price && r.currency) {
        const unit = r.priceUnit ? ` / ${r.priceUnit.toLowerCase()}` : '';
        return `${r.currency} ${r.price}${unit}`;
      }
      if (r.rating) return `★ ${r.rating.toFixed(1)}`;
    }

    if (type === 'product' || type === 'products') {
      if (r.price && r.currency) {
        const cond = r.condition ? ` · ${r.condition}` : '';
        return `${r.currency} ${r.price}${cond}`;
      }
    }

    if (type === 'service_provider') {
      if (r.rating) return `★ ${r.rating.toFixed(1)}`;
    }

    return '';
  }

  private formatDate(dateStr: string): string {
    let date: Date;
    date = new Date(dateStr.includes('T') ? dateStr : dateStr.replace(' ', 'T'));
    if (isNaN(date.getTime())) return dateStr;
    const lang = this.translate.currentLang || 'en';
    const locale = lang === 'pt' ? 'pt-BR' : 'en-US';
    return date.toLocaleDateString(locale, { day: 'numeric', month: 'short', hour: '2-digit', minute: '2-digit' });
  }
}
