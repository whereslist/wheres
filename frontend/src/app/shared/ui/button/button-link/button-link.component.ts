import {Component, Input} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {MatIconModule} from "@angular/material/icon";
import {RouterLink, RouterLinkActive} from "@angular/router";
import {MatBadgeModule} from "@angular/material/badge";
import {NgClass} from "@angular/common";

@Component({
    selector: 'button-link',
  imports: [MatButtonModule, MatBadgeModule, MatIconModule, RouterLink, NgClass, RouterLinkActive],
    templateUrl: './button-link.component.html',
    styleUrl: './button-link.component.css'
})
export class ButtonLinkComponent {
  @Input() link!: string;
  @Input() icon!: string;
  @Input() iconFontSet: string = 'material-icons-outlined';
  @Input() text!: string;
  @Input() exact = false;
  @Input() isCollapsed = false;
  @Input() isMobile = false;

  private _badge: string = '';

  @Input() set badge(value: string) {
    this._badge = value || '';
  }
  get badge(): string {
    return this._badge;
  }
}
