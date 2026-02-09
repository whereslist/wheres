import { Component, Input } from '@angular/core';
import { ReviewResponseDto } from '../../data-access/model/review-response.dto';
import { MatIconModule } from '@angular/material/icon';
import { RatingInputComponent } from '../../../shared/ui/rating-input/rating-input.component';
import { NgForOf, NgIf, DatePipe, CurrencyPipe } from '@angular/common'; // Added CurrencyPipe

@Component({
  selector: 'app-review-card',
  standalone: true,
  imports: [
    MatIconModule,
    RatingInputComponent,
    DatePipe,
    CurrencyPipe // Added CurrencyPipe
  ],
  templateUrl: './review-card.component.html',
  styleUrls: ['./review-card.component.css']
})
export class ReviewCardComponent {
  @Input() review!: ReviewResponseDto;

  getPriceRangeIcons(priceRange: string): string[] {
    const icons: string[] = [];
    switch (priceRange) {
      case 'CHEAP':
        icons.push('attach_money');
        break;
      case 'MODERATE':
        icons.push('attach_money', 'attach_money');
        break;
      case 'EXPENSIVE':
        icons.push('attach_money', 'attach_money', 'attach_money');
        break;
      case 'VERY_EXPENSIVE':
        icons.push('attach_money', 'attach_money', 'attach_money', 'attach_money');
        break;
      default:
        break;
    }
    return icons;
  }
}
