import {Component, Input} from "@angular/core";
import {NgStyle} from "@angular/common";
import {MatChip} from "@angular/material/chips";

@Component({
  selector: 'app-review-price-range',
  imports: [
    MatChip,
    NgStyle
  ],
  templateUrl: './review-price-range.component.html',
  styleUrl: './review-price-range.component.css'
})
export class ReviewPriceRangeComponent {
  @Input() data: any;
}
