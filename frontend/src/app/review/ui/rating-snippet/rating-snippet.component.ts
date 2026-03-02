import { Component, Input } from '@angular/core';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-rating-snippet',
  imports: [TranslateModule],
  templateUrl: './rating-snippet.component.html',
  styleUrl: './rating-snippet.component.css'
})
export class RatingSnippetComponent {

  @Input() reviewSummary: {
    score: number | null;
    reviewsQuantity: number;
    ratingBreakdown?: Record<string, number>;
  } | null | undefined;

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

  get scoreLabel(): string | null {
    const score = this.reviewSummary?.score;
    return score != null ? score.toFixed(1) : null;
  }

  get starIcons(): string[] {
    const score = this.reviewSummary?.score ?? 0;
    return [1, 2, 3, 4, 5].map(i => (i <= Math.round(score) ? '★' : '☆'));
  }

  get hasData(): boolean {
    return this.breakdownRows.length > 0;
  }
}
