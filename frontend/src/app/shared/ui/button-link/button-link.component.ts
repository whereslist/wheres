import {Component, Input} from '@angular/core';
import {MatButtonModule} from "@angular/material/button";
import {MatIconModule} from "@angular/material/icon";
import {RouterLink} from "@angular/router";
import {MatBadgeModule} from "@angular/material/badge";

@Component({
  selector: 'button-link',
  standalone: true,
  imports: [MatButtonModule, MatBadgeModule, MatIconModule, RouterLink],
  templateUrl: './button-link.component.html',
  styleUrl: './button-link.component.css'
})
export class ButtonLinkComponent {
  @Input() link!: string;
  @Input() icon!: string;
  @Input() iconFontSet: string = 'material-icons-outlined';
  @Input() text!: string;

  private _badge: string = '';

  @Input() set badge(value: string) {
    this._badge = value || '';
  }
  get badge(): string {
    return this._badge;
  }
}
