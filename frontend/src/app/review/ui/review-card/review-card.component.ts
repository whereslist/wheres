import { Component, inject, Input } from '@angular/core';
import { ReviewResponseDto } from '../../data-access/model/review-response.dto';
import { RatingInputComponent } from '../../../shared/ui/rating-input/rating-input.component';
import { DatePipe, CurrencyPipe } from '@angular/common';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import { Router } from '@angular/router';
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-review-card',
  imports: [
    RatingInputComponent,
    DatePipe,
    CurrencyPipe,
    AvatarComponent,
    TranslateModule,
    MatIconModule
  ],
  templateUrl: './review-card.component.html',
  styleUrls: ['./review-card.component.css']
})
export class ReviewCardComponent {
  @Input() review!: ReviewResponseDto;

  private router = inject(Router);
  private translate = inject(TranslateService);

  private readonly priceRangeSymbols: Record<string, string> = {
    'CHEAP': '$',
    'ECONOMICAL': '$$',
    'MODERATE': '$$$',
    'ELEVATED': '$$$$',
    'EXPENSIVE': '$$$$$'
  };

  getPriceRangeLabel(priceRange: string): string {
    if (!priceRange) return '';
    const key = 'review.priceRange.' + priceRange.toLowerCase();
    return this.translate.instant(key);
  }

  getPriceRangeSymbols(priceRange: string): string {
    if (!priceRange) return '';
    return this.priceRangeSymbols[priceRange.toUpperCase()] || '';
  }

  navigateToReviewer(): void {
    if (this.review?.reviewer?.aliasName) {
      this.router.navigate(['/', this.review.reviewer.aliasName]);
    } else {
      console.error('Reviewer aliasName is missing');
    }
  }
}
