import {ChangeDetectionStrategy, Component, Inject} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {MAT_DIALOG_DATA, MatDialogModule} from "@angular/material/dialog";
import {OpeningHourListComponent} from "../opening-hour-list/opening-hour-list.component";
import {MatIconModule} from "@angular/material/icon";
import {ModalLayoutComponent} from "../../../layout/ui/modal-layout/modal-layout.component";
import {TranslateModule} from "@ngx-translate/core";

@Component({
    selector: 'app-opening-hours-modal',
  imports: [
    MatDialogModule,
    MatButtonModule,
    MatIconModule,
    OpeningHourListComponent,
    ModalLayoutComponent,
    TranslateModule
  ],
    templateUrl: './opening-hours-modal.component.html',
    styleUrl: './opening-hours-modal.component.css',
    changeDetection: ChangeDetectionStrategy.OnPush
})
export class OpeningHoursModalComponent {
  constructor(@Inject(MAT_DIALOG_DATA) public data: { openingHoursByDay: any }) {}
}
