import { Component, Input } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-rating-snippet',
  imports: [DecimalPipe, TranslateModule, MatIconModule],
  templateUrl: './rating-snippet.component.html',
  styleUrl: './rating-snippet.component.css'
})
export class RatingSnippetComponent {

  @Input() onBarClick?: (star: number) => void;
  @Input() onPriceBarClick?: (priceRange: string) => void;
  @Input() layout: 'column' | 'row' = 'column';

  @Input() reviewSummary: {
    score: number | null;
    reviewsQuantity: number;
    recommendationPercentage?: number | null;
    averageSpent?: { price: number; currency: string } | null;
    ratingBreakdown?: Record<string, number>;
    priceRange?: string | null;
    priceRangeLabel?: string | null;
    priceRangeBreakdown?: Record<string, number>;
  } | null | undefined;

  constructor(private translate: TranslateService) { }

  private readonly priceRangeOrder = ['CHEAP', 'ECONOMICAL', 'MODERATE', 'ELEVATED', 'EXPENSIVE'];
  private readonly priceRangeIcons = ['$', '$$', '$$$', '$$$$', '$$$$$'];

  private toSafeNumber(value: unknown): number {
    const normalized = Number(value ?? 0);
    return Number.isFinite(normalized) ? normalized : 0;
  }

  get breakdownRows(): { star: number; count: number; pct: number }[] {
    const breakdown = this.reviewSummary?.ratingBreakdown;
    if (!breakdown) return [];
    const max = Math.max(...[5, 4, 3, 2, 1].map(star => this.toSafeNumber(breakdown[String(star)])), 1);
    return [5, 4, 3, 2, 1].map(star => ({
      star,
      count: this.toSafeNumber(breakdown[String(star)]),
      pct: (this.toSafeNumber(breakdown[String(star)]) / max) * 100
    }));
  }

  get priceBreakdownRows(): { key: string; icon: string; label: string; count: number; pct: number }[] {
    const breakdown = this.reviewSummary?.priceRangeBreakdown;
    if (!breakdown) return [];
    const max = Math.max(...this.priceRangeOrder.map(key => this.toSafeNumber(breakdown[key])), 1);
    return this.priceRangeOrder.map((key, i) => ({
      key,
      icon: this.priceRangeIcons[i],
      label: this.translate.instant('review.priceRange.' + key.toLowerCase()),
      count: this.toSafeNumber(breakdown[key]),
      pct: (this.toSafeNumber(breakdown[key]) / max) * 100
    }));
  }

  get hasPriceBreakdown(): boolean {
    return this.priceBreakdownRows.some(r => r.count > 0);
  }

  get priceRangeLabel(): string | null {
    return this.reviewSummary?.priceRangeLabel ?? null;
  }

  get averageSpentLabel(): string | null {
    const averageSpent = this.reviewSummary?.averageSpent;
    if (!averageSpent || averageSpent.price == null || averageSpent.currency == null) {
      return null;
    }

    return new Intl.NumberFormat(undefined, {
      style: 'currency',
      currency: averageSpent.currency,
      minimumFractionDigits: 0,
      maximumFractionDigits: 0,
    }).format(averageSpent.price);
  }

  get totalPriceReporters(): number {
    return this.priceBreakdownRows.reduce((sum, r) => sum + r.count, 0);
  }

  get scoreLabel(): string | null {
    const score = this.reviewSummary?.score;
    return score != null ? score.toFixed(1) : null;
  }

  get starIcons(): string[] {
    const score = this.reviewSummary?.score ?? 0;
    // use floor instead of round so a 4.5 score doesn't show 5 full stars
    return [1, 2, 3, 4, 5].map(i => (i <= Math.floor(score) ? '★' : '☆'));
  }

  get hasData(): boolean {
    return this.breakdownRows.length > 0;
  }
}
