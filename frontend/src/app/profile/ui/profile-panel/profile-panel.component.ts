import {Component, EventEmitter, Input, Output} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {MatExpansionModule} from "@angular/material/expansion";
import {CommonModule} from "@angular/common";
import {Panel} from "../../data-access/profile-panel.enum";

@Component({
    selector: 'app-profile-panel',
    imports: [
        CommonModule,
        MatExpansionModule,
        MatButtonModule
    ],
    templateUrl: './profile-panel.component.html',
    styleUrl: './profile-panel.component.css'
})
export class ProfilePanelsComponent {
  @Input() panels: Panel[] = [];
  @Input() activePanel: Panel | null = null;
  @Output() panelSelected = new EventEmitter<Panel>();

  panelOpenState = false;

  onPanelSelected(panel: Panel) {
    this.panelSelected.emit(panel);
  }
}
