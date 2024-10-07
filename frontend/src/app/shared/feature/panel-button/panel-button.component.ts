import {Component, EventEmitter, Input, Output} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {CommonModule} from "@angular/common";

@Component({
  selector: 'panel-button',
  standalone: true,
  imports: [
    CommonModule,
    MatButtonModule
  ],
  templateUrl: './panel-button.component.html',
  styleUrl: './panel-button.component.css'
})
export class PanelButtonComponent {

  @Input() activePanel: string | null = null;
  @Input() panels: string[] = [];
  @Output() panelSelected = new EventEmitter<string>();

  selectPanel(panel: string) {
    this.panelSelected.emit(panel);
  }
}
