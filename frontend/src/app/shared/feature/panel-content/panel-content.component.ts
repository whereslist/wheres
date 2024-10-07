import {Component, Input, signal} from '@angular/core';
import {MatExpansionModule} from "@angular/material/expansion";
import {CommonModule} from "@angular/common";

@Component({
  selector: 'panel-content',
  standalone: true,
  imports: [
    CommonModule,
    MatExpansionModule
  ],
  templateUrl: './panel-content.component.html',
  styleUrl: './panel-content.component.css'
})
export class PanelContentComponent {

  @Input() activePanel: string | null = null;
  @Input() panels: string[] = [];

  readonly panelOpenState = signal(false);

}
