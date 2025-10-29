import {Component, Input} from "@angular/core";
import {NgClass} from "@angular/common";

@Component({
  selector: 'app-price-range',
  imports: [
    NgClass
  ],
  templateUrl: './profile-price-range.component.html',
  styleUrl: './profile-price-range.component.css'
})
export class ProfilePriceRangeComponent {
  @Input() data: any;
}
