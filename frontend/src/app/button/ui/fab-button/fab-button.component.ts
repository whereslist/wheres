import {Component, EventEmitter, Input, Output} from '@angular/core';
import {FabButtonConfigModel} from "../../data-access/model/fab-button-config.model";
import {CommonModule} from "@angular/common";
import {MatIconModule} from "@angular/material/icon";

@Component({
  selector: 'app-fab-button',
  imports: [CommonModule, MatIconModule],
  templateUrl: './fab-button.component.html',
  styleUrls: ['./fab-button.component.css'],
})
export class FabButtonComponent {

  @Input() actions: FabButtonConfigModel[] = [];
  @Output() actionClick = new EventEmitter<string>();

  isMenuOpen = false;

  onFabClick(): void {
    if (this.actions.length === 1) {
      this.emitAction(this.actions[0].id);
    } else if (this.actions.length > 1) {
      this.isMenuOpen = !this.isMenuOpen;
    }
  }

  onActionClick(actionId: string): void {
    this.emitAction(actionId);
  }

  private emitAction(actionId: string): void {
    this.actionClick.emit(actionId);
    this.isMenuOpen = false;
  }
}
