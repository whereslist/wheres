import { Component, Input, Output, EventEmitter, inject } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { NgForOf } from '@angular/common';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-rating-input',
  imports: [
    MatIconModule
  ],
  templateUrl: './rating-input.component.html',
  styleUrls: ['./rating-input.component.css']
})
export class RatingInputComponent {
  @Input() rating: number = 0;
  @Input() readonly: boolean = false; // Add readonly input
  @Output() ratingChange = new EventEmitter<number>();

  hoverRating: number = 0;
  stars: number[] = [1, 2, 3, 4, 5];

  private translate = inject(TranslateService);

  setRating(value: number): void {
    if (this.readonly) {
      return;
    }
    this.rating = value;
    this.ratingChange.emit(this.rating);
  }

  hoverStar(value: number): void {
    if (this.readonly) {
      return;
    }
    this.hoverRating = value;
  }

  leaveStars(): void {
    this.hoverRating = 0;
  }

  getStarIcon(star: number): string {
    if (this.hoverRating >= star) {
      return 'star';
    } else if (this.rating >= star) {
      return 'star';
    } else if (this.rating >= star - 0.5) {
      return 'star_half';
    }
    return 'star_outline';
  }

  getLabel(value: number): string {
    if (!value || value <= 0) return '';
    const rounded = Math.round(value);
    switch (rounded) {
      case 1:
        return this.translate.instant('rating.veryBad');
      case 2:
        return this.translate.instant('rating.bad');
      case 3:
        return this.translate.instant('rating.regular');
      case 4:
        return this.translate.instant('rating.veryGood');
      case 5:
        return this.translate.instant('rating.excellent');
      default:
        return '';
    }
  }
}
