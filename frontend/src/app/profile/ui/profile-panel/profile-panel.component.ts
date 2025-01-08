import {Component, EventEmitter, Input, Output} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {MatExpansionModule} from "@angular/material/expansion";
import {CommonModule} from "@angular/common";

@Component({
  selector: 'profile-panel',
  standalone: true,
  imports: [
    CommonModule,
    MatExpansionModule,
    MatButtonModule
  ],
  templateUrl: './profile-panel.component.html',
  styleUrl: './profile-panel.component.css'
})
export class ProfilePanelsComponent {
  @Input() panels: string[] = [];
  @Input() activePanel: string | null = null;
  @Output() panelSelected = new EventEmitter<string>();

  panelOpenState = false;

  onPanelSelected(panel: string) {
    this.panelSelected.emit(panel);
  }
}
