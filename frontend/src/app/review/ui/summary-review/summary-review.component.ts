import { Component, EventEmitter, Input, Output } from '@angular/core';
import { MatIconModule } from "@angular/material/icon";
import { DecimalPipe } from "@angular/common";
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-summary-review',
  imports: [
    MatIconModule,
    TranslateModule,
    DecimalPipe
  ],
  templateUrl: './summary-review.component.html',
  styleUrls: ['./summary-review.component.css']
})
export class SummaryReviewComponent {
  private _data: any;

  @Input()
  public set data(value: any) {
    this._data = value || {};
    if (!this._data.reviewSummary) {
      this._data.reviewSummary = { reviewsQuantity: 0, score: null };
    }
  }

  public get data(): any {
    return this._data;
  }
  @Input() compact = false;
  @Output() clicked = new EventEmitter<void>();

  public getStars(averageNote: number): string[] {
    const score = averageNote;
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

  public onClick(): void {
    this.clicked.emit();
  }
}
