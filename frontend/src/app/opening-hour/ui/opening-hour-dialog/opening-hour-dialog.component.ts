import {ChangeDetectionStrategy, Component, Inject} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {MAT_DIALOG_DATA, MatDialogModule} from "@angular/material/dialog";
import {OpeningHourListComponent} from "../opening-hour-list/opening-hour-list.component";
import {MatIconModule} from "@angular/material/icon";

@Component({
    selector: 'app-opening-hour-dialog',
    imports: [
        MatDialogModule,
        MatButtonModule,
        MatIconModule,
        OpeningHourListComponent
    ],
    templateUrl: './opening-hour-dialog.component.html',
    styleUrl: './opening-hour-dialog.component.css',
    changeDetection: ChangeDetectionStrategy.OnPush
})
export class OpeningHourDialogComponent {
  constructor(@Inject(MAT_DIALOG_DATA) public data: { openingHoursByDay: any }) {}
}
