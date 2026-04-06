import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { GeneralResponseDto } from '../../data-access/model/general-response.dto';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { getEntityColor, getEntityGradient } from '../../../shared/util/entity-style.util';

/**
 * Featured/hero search result card for the primary result.
 * Neighborhood-forward design: no CTA buttons, social signals, warm palette.
 */
@Component({
  selector: 'app-search-featured-result-card',
  imports: [
    CommonModule,
    TranslateModule,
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
    const normalized = this.getNormalizedType();
    if (!normalized) return '';
    return this.translate.instant('search.card.type.' + normalized);
  }

  getOwnerLine(): string {
    const alias = this.result?.aliasName;
    if (!alias) return '';
    return `${this.translate.instant('search.card.by')} &${alias}`;
  }

  getFeaturedFacts(): string[] {
    const r = this.result;
    if (!r) return [];

    const type = this.getNormalizedType();
    const facts: string[] = [];

    if (type === 'place') {
      if (r.isOpen !== undefined) {
        facts.push(r.isOpen
          ? this.translate.instant('search.card.openNow')
          : this.translate.instant('search.card.closed'));
      }
      if (r.category) facts.push(r.category);
      if (r.rating) facts.push(`★ ${r.rating.toFixed(1)}`);
      if (r.address) facts.push(r.address);
    }

    if (type === 'event') {
      if (r.isHappening) facts.push(this.translate.instant('profile.header.happeningNow'));
      if (r.startDate) facts.push(this.formatDate(r.startDate));
      if (r.placeName) facts.push(r.placeName);
      if (r.eventType) facts.push(this.formatValue(r.eventType));
    }

    if (type === 'person') {
      if (r.followerCount) facts.push(`${r.followerCount} ${this.translate.instant('search.card.followers')}`);
      if (r.followingCount) facts.push(`${r.followingCount} ${this.translate.instant('search.card.following')}`);
    }

    if (type === 'service') {
      const price = this.getPriceLine();
      if (price) facts.push(price);
      if (r.serviceMode) facts.push(this.formatValue(r.serviceMode));
      if (r.rating) facts.push(`★ ${r.rating.toFixed(1)}`);
    }

    if (type === 'product') {
      const price = this.getPriceLine();
      if (price) facts.push(price);
      if (r.condition) facts.push(this.formatValue(r.condition));
      if (r.productType) facts.push(this.formatValue(r.productType));
      if (r.productStatus) facts.push(this.formatValue(r.productStatus));
    }

    if (type === 'announcement') {
      if (r.announcementType) facts.push(this.formatValue(r.announcementType));
      if (r.announcementStatus) facts.push(this.formatValue(r.announcementStatus));
      if (r.announcementExpiresAt) facts.push(this.formatDate(r.announcementExpiresAt));
    }

    if (type === 'activity') {
      if (r.placeName) facts.push(r.placeName);
      if (r.address) facts.push(r.address);
      if (r.startDate) facts.push(this.formatDate(r.startDate));
    }

    if (type === 'service_provider') {
      if (r.rating) facts.push(`★ ${r.rating.toFixed(1)}`);
      if (r.reviewsCount) facts.push(`${r.reviewsCount} ${this.translate.instant('search.providers.reviews')}`);
      if (r.tags?.length) facts.push(...r.tags.slice(0, 2));
    }

    return facts.filter(Boolean).slice(0, 4);
  }

  getPriceLine(): string {
    const r = this.result;
    if (!r?.price || !r.currency) return '';
    const formatted = this.formatCurrency(r.price, r.currency);
    if (r.priceUnit) {
      return `${formatted} / ${this.formatValue(r.priceUnit)}`;
    }
    return formatted;
  }

  getContextLine(): string {
    const r = this.result;
    if (!r) return '';
    const type = this.getNormalizedType();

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

  private formatCurrency(price: number, currencyCode: string): string {
    const lang = this.translate.currentLang || 'en';
    const locale = lang === 'pt' ? 'pt-BR' : 'en-US';
    try {
      return new Intl.NumberFormat(locale, { style: 'currency', currency: currencyCode }).format(price);
    } catch {
      return `${currencyCode} ${price}`;
    }
  }

  private formatValue(value: string): string {
    return value
      .toLowerCase()
      .replace(/_/g, ' ')
      .replace(/\b\w/g, c => c.toUpperCase());
  }

  private getNormalizedType(): string {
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
    return type ? (normalizedMap[type] || type) : '';
  }
}
