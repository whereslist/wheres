import {Component, EventEmitter, HostBinding, Input, Output} from '@angular/core';

import {MatIconModule} from "@angular/material/icon";
import {MatButtonModule} from "@angular/material/button";
import {CommonModule} from "@angular/common";
import {RouterLink, RouterLinkActive} from "@angular/router";
import {MatBadgeModule} from "@angular/material/badge";
import {ButtonAppearanceType, ButtonStyleType, ButtonThemeType} from "../../data-access/model/button-config.model";

@Component({
  selector: 'app-button',
  imports: [
    CommonModule,
    MatIconModule,
    MatButtonModule,
    RouterLink,
    RouterLinkActive,
    MatBadgeModule
  ],
  templateUrl: './button.component.html',
  styleUrl: './button.component.css'
})
export class ButtonComponent {

  @Input() text: string = '';
  @Input() icon?: string;
  @Input() link?: string;
  @Input() theme?: ButtonThemeType = {};
  @Input() style: ButtonStyleType = 'basic';
  @Input() iconFontSet: string = 'material-icons-outlined';
  @Input() badge: string = '';
  @Input() color: string = '';
  @Input() disabled: boolean = false;
  @Input() tooltip: string = '';
  @Input() tooltipPosition: 'above' | 'below' | 'left' | 'right' = 'above';
  @Input() isCollapsed = false;
  @Input() isMobile = false;
  @Input() exactLink = false;
  @Input() linkUnderline: boolean = false;
  @Input() appearance: ButtonAppearanceType = 'default';
  @Output() action = new EventEmitter<void>();

  @HostBinding('style')
  get cssVariables() {
    return this.theme;
  }

  @HostBinding('class.link-underline')
  get linkUnderlineClass() {
    return this.linkUnderline;
  }

  @HostBinding('class.app-button-collapsed')
  get collapsedClass() {
    return this.isCollapsed && !this.isMobile;
  }

  @HostBinding('class.app-button-mobile')
  get mobileClass() {
    return this.isMobile;
  }

  onClick(): void {
    this.action.emit();
  }
}
