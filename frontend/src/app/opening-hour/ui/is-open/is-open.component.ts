import {Component, inject, Input} from '@angular/core';
import {MatChipsModule} from "@angular/material/chips";
import {MatTooltipModule} from "@angular/material/tooltip";
import {MatDialog} from "@angular/material/dialog";
import {NgStyle} from "@angular/common";
import {OpeningHourDialogComponent} from "../opening-hour-dialog/opening-hour-dialog.component";

@Component({
    selector: 'is-open',
    imports: [
        MatChipsModule,
        MatTooltipModule,
        OpeningHourDialogComponent,
        NgStyle
    ],
    templateUrl: './is-open.component.html',
    styleUrl: './is-open.component.css'
})
export class IsOpenComponent {

  @Input() isOpen!: boolean;
  @Input() openingHoursByDay!: any;

  readonly dialog = inject(MatDialog);

  openDialog() {
    this.dialog.open(OpeningHourDialogComponent, {
      data: { openingHoursByDay: this.openingHoursByDay },
      backdropClass: 'mat-dialog-container'
    });
  }
}
