import {Component, EventEmitter, Input, Output} from '@angular/core';
import {MatChipsModule} from '@angular/material/chips';
import {MatIconModule} from '@angular/material/icon';
import {NgClass, NgStyle} from '@angular/common';
import {MatTooltipModule} from "@angular/material/tooltip";

export type ChipVariant = 'default' | 'status-open' | 'status-closed' | 'status-finished' | 'status-ongoing' | 'status-draft';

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
  @Input() variant: ChipVariant = 'default';

  @Output() clicked = new EventEmitter<void>();

  onClick() {
    if (this.clickable) this.clicked.emit();
  }
}
