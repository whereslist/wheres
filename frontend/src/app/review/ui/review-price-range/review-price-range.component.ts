import {Component, Input} from "@angular/core";
import {LowerCasePipe, NgClass, NgStyle} from "@angular/common";
import {MatChip, MatChipSet} from "@angular/material/chips";

@Component({
  selector: 'app-price-range',
  imports: [
    NgClass,
    LowerCasePipe,
    MatChip,
    MatChipSet,
    NgStyle
  ],
  templateUrl: './profile-price-range.component.html',
  styleUrl: './profile-price-range.component.css'
})
export class ProfilePriceRangeComponent {
  @Input() data: any;
}
