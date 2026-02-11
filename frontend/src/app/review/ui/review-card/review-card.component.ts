import { Component, inject, Input } from '@angular/core';
import { ReviewResponseDto } from '../../data-access/model/review-response.dto';
import { RatingInputComponent } from '../../../shared/ui/rating-input/rating-input.component';
import { DatePipe, CurrencyPipe } from '@angular/common';
import { AvatarComponent } from '../../../core/ui/avatar/avatar.component';
import { Router } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-review-card',
  imports: [
    RatingInputComponent,
    DatePipe,
    CurrencyPipe,
    AvatarComponent,
    TranslateModule
  ],
  templateUrl: './review-card.component.html',
  styleUrls: ['./review-card.component.css']
})
export class ReviewCardComponent {
  @Input() review!: ReviewResponseDto;

  private router = inject(Router);

  getPriceRangeLabel(priceRange: string): string {
    switch (priceRange) {
      case 'CHEAP': return '$';
      case 'ECONOMICAL': return '$$';
      case 'MODERATE': return '$$$';
      case 'ELEVATED': return '$$$$';
      case 'EXPENSIVE': return '$$$$$';
      default: return '';
    }
  }

  navigateToReviewer(): void {
    if (this.review?.reviewer?.aliasName) {
      this.router.navigate(['/user', this.review.reviewer.aliasName]);
    } else {
      // Optionally handle missing aliasName
      console.error('Reviewer aliasName is missing');
    }
  }
}
