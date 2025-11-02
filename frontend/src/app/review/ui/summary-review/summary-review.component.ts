import {Component, Input} from '@angular/core';
import {MatIconModule} from "@angular/material/icon";
import {DecimalPipe} from "@angular/common";

@Component({
  selector: 'app-profile-summary-review',
  imports: [
    MatIconModule,
    DecimalPipe
  ],
  templateUrl: './profile-summary-review.component.html',
  styleUrl: './profile-summary-review.component.css'
})
export class ProfileSummaryReviewComponent {
  @Input() data: any;

  public getStars(averageNote: number): string[] {
    const score = averageNote / 2;
    const stars = [];
    for (let i = 1; i <= 5; i++) {
      if (i <= score) {
        stars.push('star');
      } else if (i - 0.5 <= score) {
        stars.push('star_half');
      } else {
        stars.push('star_outline');
      }
    }
    return stars;
  }
}
