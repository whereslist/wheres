import {Component, HostBinding, Input} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {MatIconModule} from "@angular/material/icon";
import {RouterLink, RouterLinkActive} from "@angular/router";
import {MatBadgeModule} from "@angular/material/badge";
import {NgClass} from "@angular/common";
import {ButtonTheme} from "../../data-access/model/button-config";

@Component({
  selector: 'app-link-button',
  imports: [
    MatButtonModule,
    MatBadgeModule,
    MatIconModule,
    RouterLink,
    NgClass,
    RouterLinkActive
  ],
  templateUrl: './link-button.component.html',
  styleUrl: './link-button.component.css'
})
export class LinkButtonComponent {

  @Input() link!: string;
  @Input() text!: string;
  @Input() theme?: ButtonTheme;
  @Input() icon?: string;
  @Input() iconFontSet: string = 'material-icons-outlined';
  @Input() exact = false;
  @Input() isCollapsed = false;
  @Input() isMobile = false;

  private _badge: string = '';

  @Input() set badge(value: string) {
    this._badge = value || '';
  }

  @HostBinding('style')
  get cssVariables() {
    return this.theme;
  }

  get badge(): string {
    return this._badge;
  }
}
