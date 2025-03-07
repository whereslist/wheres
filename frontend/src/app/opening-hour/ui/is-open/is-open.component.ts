import {Component, inject, Input} from '@angular/core';
import {MatChipsModule} from "@angular/material/chips";
import {OpeningHourListComponent} from "../opening-hour-list/opening-hour-list.component";
import {MatTooltipModule} from "@angular/material/tooltip";
import {MatDialog} from "@angular/material/dialog";
import {NgStyle} from "@angular/common";

@Component({
  selector: 'is-open',
  standalone: true,
  imports: [
    MatChipsModule,
    MatTooltipModule,
    OpeningHourListComponent,
    NgStyle
  ],
  templateUrl: './is-open.component.html',
  styleUrl: './is-open.component.css'
})
export class IsOpenComponent {

  @Input() isOpen!: boolean;

  readonly dialog = inject(MatDialog);

  openDialog() {
    this.dialog.open(OpeningHourListComponent);
  }
}
