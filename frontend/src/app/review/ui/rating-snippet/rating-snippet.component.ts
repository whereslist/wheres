import { Component, Input, Output, EventEmitter } from '@angular/core';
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

  @Input() reviewSummary: {
    score: number | null;
    reviewsQuantity: number;
    recommendationPercentage?: number | null;
    ratingBreakdown?: Record<string, number>;
    priceRange?: string | null;
    priceRangeLabel?: string | null;
    priceRangeBreakdown?: Record<string, number>;
  } | null | undefined;

  constructor(private translate: TranslateService) { }

  private readonly priceRangeOrder = ['CHEAP', 'ECONOMICAL', 'MODERATE', 'ELEVATED', 'EXPENSIVE'];
  private readonly priceRangeIcons = ['$', '$$', '$$$', '$$$$', '$$$$$'];

  get breakdownRows(): { star: number; count: number; pct: number }[] {
    const breakdown = this.reviewSummary?.ratingBreakdown;
    if (!breakdown) return [];
    const max = Math.max(...Object.values(breakdown), 1);
    return [5, 4, 3, 2, 1].map(star => ({
      star,
      count: breakdown[String(star)] ?? 0,
      pct: ((breakdown[String(star)] ?? 0) / max) * 100
    }));
  }

  get priceBreakdownRows(): { key: string; icon: string; label: string; count: number; pct: number }[] {
    const breakdown = this.reviewSummary?.priceRangeBreakdown;
    if (!breakdown) return [];
    const max = Math.max(...Object.values(breakdown), 1);
    return this.priceRangeOrder.map((key, i) => ({
      key,
      icon: this.priceRangeIcons[i],
      label: this.translate.instant('review.priceRange.' + key.toLowerCase()),
      count: breakdown[key] ?? 0,
      pct: ((breakdown[key] ?? 0) / max) * 100
    }));
  }

  get hasPriceBreakdown(): boolean {
    return this.priceBreakdownRows.some(r => r.count > 0);
  }

  get priceRangeLabel(): string | null {
    return this.reviewSummary?.priceRangeLabel ?? null;
  }

  get dominantPriceRangeBadge(): { symbol: string; label: string; count: number; total: number } | null {
    const rows = this.priceBreakdownRows.filter(r => r.count > 0);
    if (!rows.length) return null;
    const dominant = rows.reduce((a, b) => b.count > a.count ? b : a);
    const total = rows.reduce((sum, r) => sum + r.count, 0);
    return { symbol: dominant.icon, label: dominant.label, count: dominant.count, total };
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
