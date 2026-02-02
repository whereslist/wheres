import {Component, EventEmitter, Input, Output} from '@angular/core';
import {MatChipsModule} from '@angular/material/chips';
import {MatIconModule} from '@angular/material/icon';
import {NgClass, NgStyle} from '@angular/common';
import {MatTooltipModule} from "@angular/material/tooltip";

@Component({
  selector: 'app-chip',
  imports: [
    MatChipsModule,
    MatIconModule,
    NgStyle,
    NgClass,
    MatTooltipModule
  ],
  templateUrl: './chip.component.html',
  styleUrl: './chip.component.css'
})
export class ChipComponent {
  @Input() label!: string;
  @Input() color: string = 'transparent';
  @Input() textColor: string = '#555';
  @Input() icon?: string;
  @Input() clickable: boolean = false;
  @Input() tooltip?: string;
  @Input() pulsing: boolean = false;
  /* Indicador pulsante para status "acontecendo agora" */

  @Output() clicked = new EventEmitter<void>();

  onClick() {
    if (this.clickable) this.clicked.emit();
  }
}
