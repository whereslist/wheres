import {Component, Input} from '@angular/core';
import {MatChipsModule} from "@angular/material/chips";
import {OpeningHourListComponent} from "../opening-hour-list/opening-hour-list.component";
import {MatTooltipModule} from "@angular/material/tooltip";

@Component({
  selector: 'is-open',
  standalone: true,
  imports: [
    MatChipsModule,
    MatTooltipModule,
    OpeningHourListComponent
  ],
  templateUrl: './is-open.component.html',
  styleUrl: './is-open.component.css'
})
export class IsOpenComponent {

  @Input() isOpen!: boolean;
}
