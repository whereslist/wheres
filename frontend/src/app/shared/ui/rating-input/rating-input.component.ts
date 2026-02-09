import { Component, Input, Output, EventEmitter } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { NgForOf } from '@angular/common';

@Component({
  selector: 'app-rating-input',
  standalone: true,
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
    console.log('RatingInputComponent: getStarIcon called for star', star, 'with rating', this.rating);
    if (this.hoverRating >= star) {
      return 'star';
    } else if (this.rating >= star) {
      return 'star';
    }
    return 'star_outline';
  }
}
