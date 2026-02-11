import {Component, EventEmitter, Input, Output} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {MatExpansionModule} from "@angular/material/expansion";
import {CommonModule} from "@angular/common";
import {ProfileTooth} from "../../data-access/model/profile-tooth.enum";
import {TranslateModule} from "@ngx-translate/core";

@Component({
    selector: 'app-profile-teeth',
    imports: [
        CommonModule,
        MatExpansionModule,
        MatButtonModule,
        TranslateModule
    ],
    templateUrl: './profile-teeth.component.html',
    styleUrl: './profile-teeth.component.css'
})
export class ProfileTeethComponent {
  @Input() panels: ProfileTooth[] = [];
  @Input() activePanel: ProfileTooth | null = null;
  @Output() panelSelected = new EventEmitter<ProfileTooth>();

  panelOpenState = false;

  onPanelSelected(panel: ProfileTooth) {
    this.panelSelected.emit(panel);
  }
}
